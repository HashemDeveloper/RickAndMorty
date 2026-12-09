package com.hashemdeveloper.rickandmorty.presentation.details

import androidx.lifecycle.ViewModel
import com.hashemdeveloper.rickandmorty.domain.models.Result
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = CharacterDetailsViewModel.Factory::class)
class CharacterDetailsViewModel @AssistedInject constructor(
    @Assisted val result: Result
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(result: Result): CharacterDetailsViewModel
    }
}