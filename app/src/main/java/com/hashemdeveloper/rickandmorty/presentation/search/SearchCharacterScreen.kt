package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.domain.models.CharacterFilterField
import com.hashemdeveloper.rickandmorty.domain.models.Result
import com.hashemdeveloper.rickandmorty.presentation.search.SearchCharactersViewModel.Companion.FILTER_OPTIONS
import com.hashemdeveloper.rickandmorty.ui.components.RickMortyImage
import com.hashemdeveloper.rickandmorty.ui.components.SearchInput
import com.hashemdeveloper.rickandmorty.utils.ActionConstant.ACTION_VIEW_DETAILS

/**
 * Screen for searching rickMartyCharacters.
 *
 * @param action The action to perform when an item is clicked.
 * @param viewModel The ViewModel for the search character screen.
 * @param sharedTransitionScope The shared transition scope for animations.
 */
@Composable
fun SearchCharacterScreen(
    action: Map<String, (Array<Any?>) -> Any?>,
    viewModel: SearchCharactersViewModel,
    sharedTransitionScope: SharedTransitionScope? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val animatedContentScope =
        if (sharedTransitionScope != null) LocalNavAnimatedContentScope.current else null
    var filterDialogField by remember { mutableStateOf<CharacterFilterField?>(null) }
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

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(FILTER_OPTIONS, key = { it.name }) { field ->
                        val fieldLabel = when (field) {
                            CharacterFilterField.STATUS -> stringResource(R.string.status)
                            CharacterFilterField.SPECIES -> stringResource(R.string.species)
                            CharacterFilterField.TYPE -> stringResource(R.string.type)
                        }
                        val selectedValue = filters.valueFor(field)
                        FilterChip(
                            selected = selectedValue != null,
                            onClick = { filterDialogField = field },
                            label = {
                                Text(
                                    text = selectedValue?.let { "$fieldLabel: $it" }
                                        ?: fieldLabel
                                )
                            }
                        )
                    }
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
                    DisplayRickAndMartyData(
                        data = characters.results,
                        action = action,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedContentScope = animatedContentScope
                    )
                } else if (showInitialLoading) {
                    DisplayLoading()
            }
        }
    }

    filterDialogField?.let { field ->
        CharacterFilterDialog(
            field = field,
            initialValue = filters.valueFor(field),
            onDismiss = { filterDialogField = null },
            onApply = { value ->
                viewModel.onFilterChanged(field, value)
                filterDialogField = null
            }
        )
    }
}

@Composable
private fun CharacterFilterDialog(
    field: CharacterFilterField,
    initialValue: String?,
    onDismiss: () -> Unit,
    onApply: (String?) -> Unit
) {
    val fieldLabel = when (field) {
        CharacterFilterField.STATUS -> stringResource(R.string.status)
        CharacterFilterField.SPECIES -> stringResource(R.string.species)
        CharacterFilterField.TYPE -> stringResource(R.string.type)
    }
    var value by remember(field, initialValue) {
        mutableStateOf(initialValue.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(fieldLabel) },
        text = {
            if (field == CharacterFilterField.STATUS) {
                Column {
                    listOf(null, "Alive", "Dead", "Unknown").forEach { option ->
                        val optionValue = option.orEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { value = optionValue }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = value == optionValue,
                                onClick = { value = optionValue }
                            )
                            Text(text = option ?: stringResource(R.string.filter_all))
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(fieldLabel) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onApply(value.takeIf(String::isNotBlank)) }
            ) {
                Text(stringResource(R.string.filter_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.filter_cancel))
            }
        }
    )
}

/**
 * Display the Rick and Morty data.
 *
 * @param data The data to display.
 */
@Composable
private fun DisplayRickAndMartyData(
    data: List<Result>,
    action: Map<String, (Array<Any?>) -> Any?>,
    sharedTransitionScope: SharedTransitionScope?,
    animatedContentScope: AnimatedContentScope?
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = {
            items(data, key = {it.id}) { item ->
                CharacterCard(
                    character = item,
                    action = action,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedContentScope = animatedContentScope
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
    action: Map<String, (Array<Any?>) -> Any?>,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedContentScope: AnimatedContentScope? = null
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
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )

            val baseImageModifier = Modifier.fillMaxWidth()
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

            RickMortyImage(
                imageUrl = character.image,
                isDead = isDead,
                imageAspectRatio = 5f / 3f,
                contentDescription = stringResource(
                    R.string.character_image_description,
                    character.name
                ),
                modifier = imageModifier
            )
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
