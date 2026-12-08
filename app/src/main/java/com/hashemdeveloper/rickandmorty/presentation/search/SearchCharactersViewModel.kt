package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.lifecycle.ViewModel
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
}