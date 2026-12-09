package com.hashemdeveloper.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hashemdeveloper.rickandmorty.core.navigation.RickAndMortyNavigation
import dagger.hilt.android.AndroidEntryPoint
import com.hashemdeveloper.rickandmorty.ui.theme.RickAndMortyTheme

/**
 * The main activity of the Rick and Morty app.
 */
@AndroidEntryPoint
class RickMartyMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RickAndMortyTheme {
                RickAndMortyNavigation()
            }
        }
    }
}
