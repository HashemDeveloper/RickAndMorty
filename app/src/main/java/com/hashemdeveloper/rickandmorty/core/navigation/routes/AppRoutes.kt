package com.hashemdeveloper.rickandmorty.core.navigation.routes

import androidx.navigation3.runtime.NavKey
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
}