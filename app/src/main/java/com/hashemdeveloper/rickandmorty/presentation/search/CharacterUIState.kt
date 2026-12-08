package com.hashemdeveloper.rickandmorty.presentation.search

import com.hashemdeveloper.rickandmorty.domain.models.Characters

/**
 * UI state for characters.
 */
sealed interface CharacterUIState {
    /**
     * Initial state.
     */
    data object Initial : CharacterUIState


    data object Loading : CharacterUIState

    /**
     * Success State
     *
     * @param data - the character data
     */
    data class Success(val data: Characters) : CharacterUIState

    /**
     * Error State
     *
     * @param message - the error message
     */
    data class Error(val message: String): CharacterUIState
}