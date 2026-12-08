package com.hashemdeveloper.rickandmorty.core.navigation.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoutes: NavKey {
    @Serializable
    data object Characters: AppRoutes
}