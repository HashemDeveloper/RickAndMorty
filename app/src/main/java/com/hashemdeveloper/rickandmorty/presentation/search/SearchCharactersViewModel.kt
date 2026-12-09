package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * ViewModel for searching characters.
 *
 * @param searchCharacterRepository - the repository for searching characters.
 */
@HiltViewModel
class SearchCharactersViewModel @Inject constructor(
    private val searchCharacterRepository: SearchCharacterRepository
): ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow(CharacterUIState())
    val uiState = _uiState.asStateFlow()

    init {
        observeSearchQuery()
    }

    /**
     * Observe the search query and update the UI state accordingly.
     */
    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        viewModelScope.launch {
            _searchQuery
                .map { it.trim() }
                .distinctUntilChanged()
                .debounce { query ->
                    if (query.isBlank()) 0.milliseconds else 300.milliseconds
                }
                .collectLatest { query ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = true,
                            errorMessage = null
                        )
                    }

                    searchCharacterRepository.fetchCharacters(
                        name = query.ifBlank { null }
                    ).fold(
                        onSuccess = { characters ->
                            _uiState.update { currentState ->
                                currentState.copy(
                                    characters = characters,
                                    isLoading = false,
                                    errorMessage = null
                                )
                            }
                        },
                        onFailure = { error ->
                            val message = error.message
                                ?.takeIf { it.contains("404") }
                                ?.let { "Not found" }
                                ?: error.message
                                ?: "Unable to load characters"

                            _uiState.update { currentState ->
                                currentState.copy(
                                    isLoading = false,
                                    errorMessage = message
                                )
                            }
                        }
                    )
                }
        }
    }

    /**
     * Update the search query.
     *
     * @param query - the new search query string.
     */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}