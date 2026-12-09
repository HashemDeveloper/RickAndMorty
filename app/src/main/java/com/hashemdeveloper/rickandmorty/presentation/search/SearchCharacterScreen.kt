package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.compose.foundation.clickable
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
import com.hashemdeveloper.rickandmorty.ui.components.InfoRow
import com.hashemdeveloper.rickandmorty.ui.components.RickMortyImage
import com.hashemdeveloper.rickandmorty.ui.components.SearchInput
import com.hashemdeveloper.rickandmorty.utils.ActionConstant.ACTION_VIEW_DETAILS

/**
 * Screen for searching rickMartyCharacters.
 * @param viewModel The ViewModel for the search character screen.
 */
@Composable
fun SearchCharacterScreen(
    action: Map<String, (Array<Any?>) -> Any?>,
    viewModel: SearchCharactersViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val characters = uiState.rickMartyCharacters
    val showInitialLoading = uiState.isLoading &&
        searchQuery.isBlank() &&
        characters == null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                SearchInput(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    query = searchQuery,
                    isLoading = uiState.isLoading,
                    onQueryChanged = viewModel::onSearchQueryChanged
                )
                uiState.errorMessage?.let { message ->
                    DisplayError(message = message)
                }
            }
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            if (characters != null) {
                DisplayRickAndMartyData(data = characters.results, action = action)
            } else if (showInitialLoading) {
                DisplayLoading()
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
private fun DisplayRickAndMartyData(
    data: List<Result>,
    action: Map<String, (Array<Any?>) -> Any?>
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = {
            items(data, key = {it.id}) { item ->
                CharacterCard(
                    character = item,
                    action = action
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
 */
@Composable
fun CharacterCard(
    modifier: Modifier = Modifier,
    character: Result,
    action: Map<String, (Array<Any?>) -> Any?>
) {
    val isDead = character.status.equals("dead", ignoreCase = true)

    Card(
        modifier = modifier.fillMaxWidth()
            .clickable {
                action[ACTION_VIEW_DETAILS]!!.invoke(arrayOf(character))
        },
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
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
    }
}

/**
 * Display an inline error message.
 */
@Composable
private fun DisplayError(message: String) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .semantics { contentDescription = message },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        text = message
    )
}
