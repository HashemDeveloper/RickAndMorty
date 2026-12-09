package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hashemdeveloper.rickandmorty.domain.models.CharacterFilterField
import com.hashemdeveloper.rickandmorty.domain.models.CharacterSearchFilters
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * ViewModel for searching rickMartyCharacters.
 *
 * @param searchCharacterRepository - the repository for searching rickMartyCharacters.
 */
@HiltViewModel
class SearchCharactersViewModel @Inject constructor(
    private val searchCharacterRepository: SearchCharacterRepository
): ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filters = MutableStateFlow(CharacterSearchFilters())
    val filters = _filters.asStateFlow()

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
            combine(_searchQuery, _filters) { query, selectedFilters ->
                SearchCriteria(query.trim(), selectedFilters)
            }
                .distinctUntilChanged()
                .debounce { criteria ->
                    if (criteria.query.isBlank() && criteria.filters.isEmpty()) {
                        0.milliseconds
                    } else {
                        300.milliseconds
                    }
                }
                .collectLatest { criteria ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = true,
                            errorMessage = null
                        )
                    }

                    searchCharacterRepository.fetchCharacters(
                        name = criteria.query.ifBlank { null },
                        status = criteria.filters.status,
                        species = criteria.filters.species,
                        type = criteria.filters.type
                    ).fold(
                        onSuccess = { characters ->
                            _uiState.update { currentState ->
                                currentState.copy(
                                    rickMartyCharacters = characters,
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
                                ?: "Unable to load rickMartyCharacters"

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

    fun onFilterChanged(field: CharacterFilterField, value: String?) {
        val selectedValue = value?.trim()?.takeIf(String::isNotEmpty)
        _filters.update { current ->
            when (field) {
                CharacterFilterField.STATUS -> current.copy(status = selectedValue)
                CharacterFilterField.SPECIES -> current.copy(species = selectedValue)
                CharacterFilterField.TYPE -> current.copy(type = selectedValue)
            }
        }
    }

    companion object {
        val FILTER_OPTIONS = listOf(
            CharacterFilterField.STATUS,
            CharacterFilterField.SPECIES,
            CharacterFilterField.TYPE
        )
    }

    private data class SearchCriteria(
        val query: String,
        val filters: CharacterSearchFilters
    )
}