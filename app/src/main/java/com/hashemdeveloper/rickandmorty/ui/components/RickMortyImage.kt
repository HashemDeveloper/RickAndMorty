package com.hashemdeveloper.rickandmorty.ui.components

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * A composable function that displays a Rick and Morty character image.
 * If the character is dead, the image is displayed in grayscale.
 *
 * @param imageUrl The URL of the character image to display.
 * @param isDead A boolean indicating whether the character is dead. If true, the image is displayed in grayscale.
 * @param imageAspectRatio The width-to-height ratio used to size the image.
 * @param contentDescription An optional accessibility description for the image.
 */
@Composable
fun RickMortyImage(
    modifier: Modifier = Modifier,
    imageUrl: String,
    isDead: Boolean,
    imageAspectRatio: Float = 1f,
    contentDescription: String? = null
) {
    val context = LocalContext.current
    val imageRequest = remember(context, imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build()
    }
    val colorFilter = remember(isDead) {
        if (isDead) {
            ColorFilter.colorMatrix(
                ColorMatrix().apply {
                    setToSaturation(0f)
                }
            )
        } else {
            null
        }
    }

    AsyncImage(
        model = imageRequest,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
        modifier = modifier
            .aspectRatio(imageAspectRatio)
            .clip(RoundedCornerShape(16.dp))
    )
}