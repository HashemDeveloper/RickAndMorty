package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as Character
import com.hashemdeveloper.rickandmorty.ui.theme.RickAndMortyTheme
import org.junit.Rule
import org.junit.Test

class CharacterDetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun characterDetails_displaysRequestedFieldsAndImage() {
        val viewModel = createViewModel(character(type = "Genius"))

        composeRule.setContent {
            RickAndMortyTheme {
                CharacterDetailsScreen(viewModel)
            }
        }

        composeRule.onNodeWithText("Rick Sanchez").assertExists()
        composeRule.onNodeWithContentDescription("Rick Sanchez character").assertExists()
        composeRule.onNodeWithContentDescription("Species: Human").assertExists()
        composeRule.onNodeWithContentDescription("Status: Alive").assertExists()
        composeRule.onNodeWithContentDescription("Origin: Earth").assertExists()
        composeRule.onNodeWithContentDescription("Type: Genius").assertExists()
        composeRule.onNodeWithContentDescription(
            "Created: ${viewModel.formattedCreatedDate}"
        ).assertExists()
    }

    @Test
    fun characterDetails_omitsTypeWhenBlank() {
        val viewModel = createViewModel(character(type = " "))

        composeRule.setContent {
            RickAndMortyTheme {
                CharacterDetailsScreen(viewModel)
            }
        }

        composeRule.onNodeWithContentDescription("Type:  ").assertDoesNotExist()
        composeRule.onNodeWithText("Rick Sanchez").assertExists()
    }

    @Test
    fun shareButton_reportsMissingImageAndAllowsRetry() {
        val viewModel = createViewModel(character(type = "Genius").copy(image = ""))

        composeRule.setContent {
            RickAndMortyTheme {
                CharacterDetailsScreen(viewModel)
            }
        }

        composeRule.onNodeWithText("Share character").performClick()
        composeRule.waitUntil(5_000) {
            viewModel.shareUiState.value.error == CharacterShareError.IMAGE_UNAVAILABLE
        }

        composeRule.onNodeWithText("This character has no image to share.").assertExists()
        composeRule.onNodeWithText("Share character").assertExists()
    }

    private fun createViewModel(character: Character): CharacterDetailsViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return CharacterDetailsViewModel(
            result = character,
            applicationContext = context,
            characterImageSharer = CharacterImageSharer(context)
        )
    }

    private fun character(type: String) = Character(
        created = "2017-11-04T18:48:46.250Z",
        episode = emptyList(),
        gender = "Male",
        id = 1,
        image = "https://example.com/character.png",
        location = Location(name = "Earth", url = ""),
        name = "Rick Sanchez",
        origin = Origin(name = "Earth", url = ""),
        species = "Human",
        status = "Alive",
        type = type,
        url = ""
    )
}
