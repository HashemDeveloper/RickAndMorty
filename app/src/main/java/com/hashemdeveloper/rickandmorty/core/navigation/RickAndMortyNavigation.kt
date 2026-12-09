package com.hashemdeveloper.rickandmorty.core.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hashemdeveloper.rickandmorty.core.navigation.routes.AppRoutes
import com.hashemdeveloper.rickandmorty.domain.models.Result
import com.hashemdeveloper.rickandmorty.presentation.details.CharacterDetailsScreen
import com.hashemdeveloper.rickandmorty.presentation.details.CharacterDetailsViewModel
import com.hashemdeveloper.rickandmorty.presentation.search.SearchCharacterScreen
import com.hashemdeveloper.rickandmorty.presentation.search.SearchCharactersViewModel
import com.hashemdeveloper.rickandmorty.utils.ActionConstant.ACTION_VIEW_DETAILS

/**
 * Navigation for the app
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun RickAndMortyNavigation() {
    val backstack = rememberNavBackStack(
        AppRoutes.Characters,
    )

    SharedTransitionLayout {
        NavDisplay(
            backStack = backstack,
            sharedTransitionScope = this,
            onBack = {
                if (backstack.size > 1) backstack.removeLastOrNull()
            },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<AppRoutes.Characters> {
                    val viewModel: SearchCharactersViewModel = hiltViewModel()
                    SearchCharacterScreen(
                        viewModel = viewModel,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        action = mapOf(
                            ACTION_VIEW_DETAILS to { args ->
                                val character = args.firstOrNull() as? Result
                                character?.let {
                                    backstack.add(AppRoutes.CharacterDetails(it))
                                }
                            }
                        )
                    )
                }
                entry<AppRoutes.CharacterDetails> { route ->
                    val viewModel: CharacterDetailsViewModel =
                        hiltViewModel<
                            CharacterDetailsViewModel,
                            CharacterDetailsViewModel.Factory
                        >(
                            creationCallback = { factory ->
                                factory.create(route.details)
                            }
                        )
                    CharacterDetailsScreen(
                        viewModel = viewModel,
                        sharedTransitionScope = this@SharedTransitionLayout
                    )
                }
            }
        )
    }
}