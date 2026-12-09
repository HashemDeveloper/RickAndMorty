package com.hashemdeveloper.rickandmorty.presentation.details

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.ui.components.InfoRow

/**
 * A composable that displays the details of a character.
 *
 * @param viewModel The [CharacterDetailsViewModel] that provides the character data.
 * @param sharedTransitionScope An optional [SharedTransitionScope] for shared element transitions.
 */
@Composable
fun CharacterDetailsScreen(
    viewModel: CharacterDetailsViewModel,
    sharedTransitionScope: SharedTransitionScope? = null
) {
    val character = viewModel.result
    val context = LocalContext.current
    val imageRequest = remember(context, character.image) {
        ImageRequest.Builder(context)
            .data(character.image)
            .crossfade(true)
            .build()
    }
    val animatedContentScope: AnimatedContentScope? =
        if (sharedTransitionScope != null) LocalNavAnimatedContentScope.current else null
    val baseImageModifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
    val imageModifier =
        if (sharedTransitionScope != null && animatedContentScope != null) {
            with(sharedTransitionScope) {
                baseImageModifier.sharedElement(
                    rememberSharedContentState(key = character.id),
                    animatedVisibilityScope = animatedContentScope
                )
            }
        } else {
            baseImageModifier
        }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { heading() }
            )

            AsyncImage(
                model = imageRequest,
                contentDescription = stringResource(
                    R.string.character_image_description,
                    character.name
                ),
                contentScale = ContentScale.Fit,
                modifier = imageModifier
            )

            if (character.species.isNotEmpty()) {
                InfoRow(
                    label = stringResource(R.string.species),
                    value = character.species,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            if (character.status.isNotEmpty()) {
                InfoRow(
                    label = stringResource(R.string.status),
                    value = character.status,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    valueColor = if (character.status.equals("dead", ignoreCase = true)) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
            if (character.origin.name.isNotEmpty()) {
                InfoRow(
                    label = stringResource(R.string.origin),
                    value = character.origin.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            if (character.type.isNotBlank()) {
                InfoRow(
                    label = stringResource(R.string.type),
                    value = character.type,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            InfoRow(
                label = stringResource(R.string.created),
                value = viewModel.formattedCreatedDate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
    }
}