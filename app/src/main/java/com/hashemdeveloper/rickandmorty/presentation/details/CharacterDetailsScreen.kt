package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareEvent
import com.hashemdeveloper.rickandmorty.ui.components.InfoRow
import com.hashemdeveloper.rickandmorty.ui.components.RickMortyImage
import com.hashemdeveloper.rickandmorty.utils.Constants.SHARE_IMAGE_MIME_TYPE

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
    val shareUiState = viewModel.shareUiState.collectAsStateWithLifecycle().value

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

    val isDead = character.status.equals("dead", ignoreCase = true)

    LaunchedEffect(viewModel, context) {
        viewModel.shareEventFlow.collect { event ->
            when (event) {
                is CharacterShareEvent.Ready -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = SHARE_IMAGE_MIME_TYPE
                        putExtra(Intent.EXTRA_STREAM, event.imageUri)
                        putExtra(Intent.EXTRA_TEXT, event.metadata)
                        clipData = ClipData.newUri(
                            context.contentResolver,
                            character.name,
                            event.imageUri
                        )
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(
                            Intent.createChooser(
                                sendIntent,
                                context.getString(R.string.share_chooser_title)
                            )
                        )
                    } catch (_: ActivityNotFoundException) {
                        viewModel.onShareLaunchFailed()
                    } catch (_: SecurityException) {
                        viewModel.onShareLaunchFailed()
                    }
                }
            }
        }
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

            RickMortyImage(
                imageUrl = character.image,
                isDead = isDead,
                contentDescription = stringResource(
                    R.string.character_image_description,
                    character.name
                ),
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

            Button(
                onClick = viewModel::onShareClicked,
                enabled = !shareUiState.isSharing,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (shareUiState.isSharing) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(stringResource(R.string.share_preparing))
                    }
                } else {
                    Text(stringResource(R.string.share_character))
                }
            }

            shareUiState.error?.let { error ->
                val message = when (error) {
                    CharacterShareError.IMAGE_UNAVAILABLE ->
                        stringResource(R.string.share_error_image_unavailable)
                    CharacterShareError.IMAGE_LOAD_FAILED ->
                        stringResource(R.string.share_error_image_load)
                    CharacterShareError.CACHE_UNAVAILABLE ->
                        stringResource(R.string.share_error_cache)
                    CharacterShareError.SHARE_UNAVAILABLE ->
                        stringResource(R.string.share_error_launch)
                }
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    }
}