package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for searching characters.
 *
 * @param searchCharacterRepository - the repository for searching characters.
 */
@HiltViewModel
class SearchCharactersViewModel @Inject constructor(
    private val searchCharacterRepository: SearchCharacterRepository
): ViewModel() {

    private val _uiState = MutableStateFlow<CharacterUIState>(CharacterUIState.Initial)
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialCharacters()
    }

    private fun loadInitialCharacters() {
        viewModelScope.launch {
            _uiState.value = CharacterUIState.Loading
            val result = searchCharacterRepository.fetchCharacters()
            result.fold(
                onSuccess = { characters ->
                    _uiState.value = CharacterUIState.Success(characters)
                },
                onFailure = { error ->
                    _uiState.value = CharacterUIState.Error(error.message ?: "Unknown error")
                }
            )
        }
    }
}