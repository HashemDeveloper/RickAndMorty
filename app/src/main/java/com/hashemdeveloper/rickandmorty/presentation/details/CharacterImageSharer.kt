package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import coil.imageLoader
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.hashemdeveloper.rickandmorty.domain.models.CharacterImageShareException
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import androidx.core.graphics.createBitmap

/**
 * Image sharing utility for characters.
 */
class CharacterImageSharer @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    /**
     * Creates a URI for sharing a character image.
     *
     * @param imageUrl The URL of the character image to share.
     * @param characterId The ID of the character.
     * @return A URI pointing to the shared image.
     * @throws CharacterImageShareException If the image cannot be loaded or shared.
     */
    suspend fun createShareImageUri(imageUrl: String, characterId: Int): Uri =
        withContext(Dispatchers.IO) {
            if (imageUrl.isBlank()) {
                throw CharacterImageShareException(CharacterShareError.IMAGE_UNAVAILABLE)
            }

            val drawable = try {
                when (
                    val imageResult = context.imageLoader.execute(
                        ImageRequest.Builder(context)
                            .data(imageUrl)
                            .allowHardware(false)
                            .size(MAX_IMAGE_DIMENSION, MAX_IMAGE_DIMENSION)
                            .build()
                    )
                ) {
                    is SuccessResult -> imageResult.drawable
                    is ErrorResult -> throw CharacterImageShareException(
                        CharacterShareError.IMAGE_LOAD_FAILED,
                        imageResult.throwable
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: CharacterImageShareException) {
                throw error
            } catch (error: IOException) {
                throw CharacterImageShareException(
                    CharacterShareError.IMAGE_LOAD_FAILED,
                    error
                )
            } catch (error: SecurityException) {
                throw CharacterImageShareException(
                    CharacterShareError.IMAGE_LOAD_FAILED,
                    error
                )
            } catch (error: IllegalArgumentException) {
                throw CharacterImageShareException(
                    CharacterShareError.IMAGE_LOAD_FAILED,
                    error
                )
            }

            val bitmap = try {
                drawable.toShareBitmap()
            } catch (error: IllegalArgumentException) {
                throw CharacterImageShareException(
                    CharacterShareError.IMAGE_LOAD_FAILED,
                    error
                )
            } catch (error: IOException) {
                throw CharacterImageShareException(
                    CharacterShareError.IMAGE_LOAD_FAILED,
                    error
                )
            }
            val isSourceBitmap = drawable is BitmapDrawable && drawable.bitmap === bitmap

            try {
                writeShareImage(bitmap, characterId)
            } finally {
                if (!isSourceBitmap && !bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        }

    /**
     * Writes a share image to the cache directory.
     *
     * @param bitmap The bitmap image to write.
     * @param characterId The ID of the character for naming the file.
     */
    private fun writeShareImage(bitmap: Bitmap, characterId: Int): Uri {
        var imageFile: File? = null
        try {
            val directory = File(context.cacheDir, SHARE_DIRECTORY)
            if (directory.exists().not() && directory.mkdirs().not()) {
                throw IOException("Unable to create image cache directory")
            }
            if (directory.isDirectory.not()) {
                throw IOException("Image cache path is not a directory")
            }
            removeExpiredImages(directory)

            imageFile = File.createTempFile("character_${characterId}_", ".png", directory)
            val saved = FileOutputStream(imageFile).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, output)
            }
            if (saved.not()) throw IOException("Unable to encode character image")

            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
        } catch (error: CancellationException) {
            discardPartialImage(imageFile, error)
            throw error
        } catch (error: SecurityException) {
            discardPartialImage(imageFile, error)
            throw CharacterImageShareException(CharacterShareError.CACHE_UNAVAILABLE, error)
        } catch (error: IOException) {
            discardPartialImage(imageFile, error)
            throw CharacterImageShareException(CharacterShareError.CACHE_UNAVAILABLE, error)
        } catch (error: IllegalArgumentException) {
            discardPartialImage(imageFile, error)
            throw CharacterImageShareException(CharacterShareError.CACHE_UNAVAILABLE, error)
        }
    }

    /**
     * Discards a partial image file.
     *
     * @param imageFile The image file to discard.
     * @param cause The cause of the discard operation.
     */
    private fun discardPartialImage(imageFile: File?, cause: Throwable) {
        if (imageFile != null && imageFile.exists() && imageFile.delete().not()) {
            cause.addSuppressed(IOException("Unable to remove incomplete shared image"))
        }
    }

    /**
     * Removes expired image files from the cache directory.
     *
     * @param directory The cache directory to clean up.
     */
    private fun removeExpiredImages(directory: File) {
        val files = directory.listFiles()
            ?: throw IOException("Unable to inspect image cache directory")
        val expiresBefore = System.currentTimeMillis() - SHARE_CACHE_MAX_AGE_MILLIS
        files
            .filter { it.isFile && it.lastModified() < expiresBefore }
            .forEach { file ->
                if (file.delete().not() && file.exists()) {
                    throw IOException("Unable to remove expired shared image")
                }
            }
    }

    /**
     * Converts a drawable to a bitmap.
     */
    private fun Drawable.toShareBitmap(): Bitmap {
        if (this is BitmapDrawable) {
            val sourceBitmap = bitmap
            if (
                Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
                sourceBitmap.config != Bitmap.Config.HARDWARE
            ) {
                return sourceBitmap
            }
            return sourceBitmap.copy(Bitmap.Config.ARGB_8888, false)
                ?: throw IOException("Unable to copy character image")
        }
        val width = intrinsicWidth
        val height = intrinsicHeight
        if (width <= 0 || height <= 0) {
            throw IOException("Invalid character image dimensions")
        }

        return createBitmap(width, height).also { bitmap ->
            setBounds(0, 0, width, height)
            draw(Canvas(bitmap))
        }
    }

    private companion object {
        const val MAX_IMAGE_DIMENSION = 2048
        const val PNG_QUALITY = 100
        const val SHARE_DIRECTORY = "character-shares"
        const val SHARE_CACHE_MAX_AGE_MILLIS = 24 * 60 * 60 * 1000L
    }
}
