package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CharacterUIState> = _searchQuery
        .map { it.trim() }
        .distinctUntilChanged()
        .debounce { query ->
            if (query.isBlank()) 0.milliseconds else 300.milliseconds
        }
        .flatMapLatest { query ->
            loadInitialCharacters(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CharacterUIState.Initial
        )


    /**
     * Update the search query.
     *
     * @param query - the new search query string.
     */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
    /**
     * Search for characters with the given query.
     * @param query - the search query string.
     */
    private fun loadInitialCharacters(query: String): Flow<CharacterUIState> = flow {
        emit(CharacterUIState.Loading)

        val result = searchCharacterRepository.fetchCharacters(
            name = query.trim().ifBlank { null },
        )
        result.fold(
            onSuccess = { characters ->
                emit(CharacterUIState.Success(characters))
            },
            onFailure = { error ->
                emit(CharacterUIState.Error(error.message ?: "Unknown error"))
            }
        )
    }
}