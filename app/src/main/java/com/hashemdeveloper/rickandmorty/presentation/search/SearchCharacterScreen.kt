package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.domain.models.Result
import com.hashemdeveloper.rickandmorty.ui.components.ActionButton
import com.hashemdeveloper.rickandmorty.ui.components.InfoRow
import com.hashemdeveloper.rickandmorty.ui.components.RickMortyImage
import com.hashemdeveloper.rickandmorty.ui.components.SearchInput

/**
 * Screen for searching characters.
 * @param viewModel The ViewModel for the search character screen.
 */
@Composable
fun SearchCharacterScreen(viewModel: SearchCharactersViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SearchInput(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                query = searchQuery,
                onQueryChanged = {
                    viewModel.onSearchQueryChanged(it)
                }
            )
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            when (val state = uiState) {
                CharacterUIState.Initial,
                CharacterUIState.Loading -> {
                    DisplayLoading()
                }
                is CharacterUIState.Success -> {
                    DisplayRickAndMartyData(data = state.data.results)
                }

                is CharacterUIState.Error -> {
                    DisplayError(message = state.message)
                }
            }
        }
    }
}

/**
 * Display the Rick and Morty data.
 *
 * @param data The data to display.
 */
@Composable
private fun DisplayRickAndMartyData(data: List<Result>) {
    LazyColumn(modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = {
            items(data, key = {it.id}) { item ->
                CharacterCard(character = item,
                    onOriginClick = { url ->
                        //TODO
                    },
                    onLocationClick = { url ->
                        //TODO
                    },
                    onEpisodesClick = { url ->
                        //TODO
                    }
                )
            }
        }
    )
}

/**
 * Display a character card.
 *
 * @param modifier The modifier to be applied to the card.
 * @param character The character to display.
 * @param onOriginClick Callback for when the origin is clicked.
 * @param onLocationClick Callback for when the location is clicked.
 * @param onEpisodesClick Callback for when the episodes are clicked.
 */
@Composable
fun CharacterCard(
    modifier: Modifier = Modifier,
    character: Result,
    onOriginClick: (String) -> Unit,
    onLocationClick: (String) -> Unit,
    onEpisodesClick: (List<String>) -> Unit
) {
    val isDead = character.status.equals("dead", ignoreCase = true)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics {
                            heading()
                        }
                    )

                    if (character.species.isNotEmpty()) {
                        InfoRow(
                            label = stringResource(R.string.species),
                            value = character.species
                        )
                    }

                    if (character.gender.isNotEmpty()) {
                        InfoRow(
                            label = stringResource(R.string.gender),
                            value = character.gender
                        )
                    }

                    if (character.status.isNotEmpty()) {
                        InfoRow(
                            label = stringResource(R.string.status),
                            value = character.status,
                            valueColor = if (isDead) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    if (character.type.isNotBlank()) {
                        InfoRow(
                            label = "Type",
                            value = character.type
                        )
                    }
                }

                RickMortyImage(
                    imageUrl = character.image,
                    isDead = isDead,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider()


            if (character.origin.url.isNotEmpty() && character.origin.name.isNotEmpty()) {
                ActionButton(
                    text = "Origin: ${character.origin.name}",
                    accessibilityLabel =
                        "View origin details for ${character.name}, " +
                                character.origin.name,
                    enabled = character.origin.url.isNotBlank(),
                    onClick = {
                        onOriginClick(character.origin.url)
                    }
                )
            }

            if (character.location.url.isNotEmpty() && character.location.name.isNotEmpty()) {
                ActionButton(
                    text = "Location: ${character.location.name}",
                    accessibilityLabel =
                        "View location details for ${character.name}, " +
                                character.location.name,
                    enabled = character.location.url.isNotBlank(),
                    onClick = {
                        onLocationClick(character.location.url)
                    }
                )
            }

            if (character.episode.isNotEmpty()) {
                ActionButton(
                    text = "Episodes (${character.episode.size})",
                    accessibilityLabel =
                        "View ${character.episode.size} episodes " +
                                "featuring ${character.name}",
                    enabled = true,
                    onClick = {
                        onEpisodesClick(character.episode)
                    }
                )
            }
        }
    }
}

/**
 * Display a loading indicator.
 */
@Composable
private fun DisplayLoading() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = {
            CircularProgressIndicator()
        }
    )
}


/**
 * Display an error message.
 */
@Composable
private fun DisplayError(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = {
            Text(
                modifier = Modifier.semantics{
                    contentDescription = message
                },
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.error,
                text = message
            )
        }
    )
}