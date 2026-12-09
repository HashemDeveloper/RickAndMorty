package com.hashemdeveloper.rickandmorty.core.navigation.routes

import androidx.navigation3.runtime.NavKey
import com.hashemdeveloper.rickandmorty.domain.models.Result
import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import kotlinx.serialization.Serializable

/**
 * Represents different routes or screens in the application.
 */
@Serializable
sealed interface AppRoutes: NavKey {
    /**
     * Represents the Character Search Screen.
     */
    @Serializable
    data object Characters: AppRoutes
    @Serializable
    data class CharacterDetails(
        val details: Result
    ): AppRoutes {


    }
}