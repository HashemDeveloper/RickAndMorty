package com.hashemdeveloper.rickandmorty.presentation.search

import com.hashemdeveloper.rickandmorty.domain.models.Characters

/**
 * UI state for characters.
 *
 * @param characters - a list of characters returned from the API.
 * @param isLoading - a boolean indicating whether the data is loading.
 * @param errorMessage - an optional error message to display if the data fails to load.
 */
data class CharacterUIState(
    val characters: Characters? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)