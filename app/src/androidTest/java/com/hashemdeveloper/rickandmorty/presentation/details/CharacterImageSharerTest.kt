package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hashemdeveloper.rickandmorty.domain.models.CharacterImageShareException
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterImageSharerTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun createShareImageUri_returnsReadableFileProviderUriAndPurgesExpiredImages() =
        runBlocking {
            val sourceImage = createTestImage()
            val cacheDirectory = File(context.cacheDir, SHARE_DIRECTORY)
            assertTrue(cacheDirectory.exists() || cacheDirectory.mkdirs())
            val expiredImage = File(cacheDirectory, "expired-test-image.png")
            expiredImage.writeText("expired")
            assertTrue(expiredImage.exists())
            assertTrue(
                expiredImage.setLastModified(
                    System.currentTimeMillis() - EXPIRED_IMAGE_AGE_MILLIS
                )
            )

            var sharedImage: File? = null
            var decodedBitmap: Bitmap? = null
            try {
                val uri = CharacterImageSharer(context).createShareImageUri(
                    imageUrl = Uri.fromFile(sourceImage).toString(),
                    characterId = 42
                )

                assertEquals("content", uri.scheme)
                assertEquals("${context.packageName}.fileprovider", uri.authority)
                sharedImage = File(cacheDirectory, requireNotNull(uri.lastPathSegment))
                assertTrue(sharedImage.exists())
                assertFalse(expiredImage.exists())

                decodedBitmap = context.contentResolver.openInputStream(uri).use { stream ->
                    requireNotNull(stream)
                    BitmapFactory.decodeStream(stream)
                }
                val decoded = requireNotNull(decodedBitmap)
                assertTrue(decoded.width in 1..MAX_IMAGE_DIMENSION)
                assertTrue(decoded.height in 1..MAX_IMAGE_DIMENSION)
                assertEquals(4f / 3f, decoded.width.toFloat() / decoded.height, 0.01f)
                assertEquals(Color.RED, decoded.getPixel(0, 0))
            } finally {
                decodedBitmap?.recycle()
                sourceImage.delete()
                sharedImage?.delete()
                expiredImage.delete()
            }
        }

    @Test
    fun createShareImageUri_blankUrlReportsImageUnavailable() {
        val error = assertThrows(CharacterImageShareException::class.java) {
            runBlocking {
                CharacterImageSharer(context).createShareImageUri(
                    imageUrl = "  ",
                    characterId = 1
                )
            }
        }

        assertEquals(CharacterShareError.IMAGE_UNAVAILABLE, error.reason)
    }

    @Test
    fun createShareImageUri_missingFileReportsImageLoadFailure() {
        val missingImage = File(
            context.cacheDir,
            "missing-character-image-${UUID.randomUUID()}.png"
        )
        val error = assertThrows(CharacterImageShareException::class.java) {
            runBlocking {
                CharacterImageSharer(context).createShareImageUri(
                    imageUrl = Uri.fromFile(missingImage).toString(),
                    characterId = 1
                )
            }
        }

        assertEquals(CharacterShareError.IMAGE_LOAD_FAILED, error.reason)
    }

    private fun createTestImage(): File {
        val imageFile = File.createTempFile("character-share-source-", ".png", context.cacheDir)
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        var saved = false
        try {
            bitmap.eraseColor(Color.RED)
            FileOutputStream(imageFile).use { output ->
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, output))
            }
            saved = true
        } finally {
            bitmap.recycle()
            if (!saved) imageFile.delete()
        }
        return imageFile
    }

    private companion object {
        const val SHARE_DIRECTORY = "character-shares"
        const val PNG_QUALITY = 100
        const val MAX_IMAGE_DIMENSION = 2048
        const val EXPIRED_IMAGE_AGE_MILLIS = 25 * 60 * 60 * 1000L
    }
}
