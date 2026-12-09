package com.hashemdeveloper.rickandmorty.presentation.search

import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters

/**
 * UI state for rickMartyCharacters.
 *
 * @param rickMartyCharacters - a list of rickMartyCharacters returned from the API.
 * @param isLoading - a boolean indicating whether the data is loading.
 * @param errorMessage - an optional error message to display if the data fails to load.
 */
data class CharacterUIState(
    val rickMartyCharacters: RickMartyCharacters? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)