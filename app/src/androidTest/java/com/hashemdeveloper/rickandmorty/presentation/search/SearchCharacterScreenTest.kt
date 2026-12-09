package com.hashemdeveloper.rickandmorty.presentation.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelStore
import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as Character
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import com.hashemdeveloper.rickandmorty.ui.theme.RickAndMortyTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchCharacterScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val viewModelStores = mutableListOf<ViewModelStore>()

    @After
    fun clearViewModels() {
        viewModelStores.forEach(ViewModelStore::clear)
        viewModelStores.clear()
    }

    @Test
    fun initialLoading_showsSearchAndInitialProgressIndicators() {
        val response = CompletableDeferred<kotlin.Result<RickMartyCharacters>>()
        val viewModel = createViewModel { response.await() }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.isLoading }

        composeRule.onNode(hasSetTextAction()).assertExists()
        assertEquals(2, composeRule.onAllNodes(
            androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(
                SemanticsProperties.ProgressBarRangeInfo
            )
        ).fetchSemanticsNodes().size)
    }

    @Test
    fun searchLoading_keepsListAndShowsInlineProgressInsteadOfClearButton() {
        val pendingSearch = CompletableDeferred<kotlin.Result<RickMartyCharacters>>()
        val viewModel = createViewModel { query ->
            if (query == null) {
                kotlin.Result.success(characters(character()))
            } else {
                pendingSearch.await()
            }
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }
        composeRule.onNodeWithText("Rick Sanchez").assertExists()
        composeRule.onNode(hasSetTextAction()).performTextInput("Morty")
        waitUntil(viewModel) { it.isLoading && viewModel.searchQuery.value == "Morty" }

        composeRule.onNodeWithText("Rick Sanchez").assertExists()
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        assertEquals(1, composeRule.onAllNodes(
            androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(
                SemanticsProperties.ProgressBarRangeInfo
            )
        ).fetchSemanticsNodes().size)
    }

    @Test
    fun firstSearchLoading_doesNotShowFullscreenProgress() {
        val pendingSearch = CompletableDeferred<kotlin.Result<RickMartyCharacters>>()
        val viewModel = createViewModel { query ->
            if (query == null) {
                kotlin.Result.failure(IllegalStateException("Offline"))
            } else {
                pendingSearch.await()
            }
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.errorMessage == "Offline" }
        composeRule.onNode(hasSetTextAction()).performTextInput("Nobody")
        waitUntil(viewModel) { it.isLoading && viewModel.searchQuery.value == "Nobody" }

        composeRule.onNodeWithContentDescription("Offline").assertDoesNotExist()
        assertEquals(1, composeRule.onAllNodes(
            androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(
                SemanticsProperties.ProgressBarRangeInfo
            )
        ).fetchSemanticsNodes().size)
    }

    @Test
    fun notFoundError_isInlineAndKeepsExistingCharacters() {
        val viewModel = createViewModel { query ->
            if (query == null) {
                kotlin.Result.success(characters(character()))
            } else {
                kotlin.Result.failure(IllegalStateException("404 Not Found"))
            }
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }
        composeRule.onNode(hasSetTextAction()).performTextInput("Nobody")
        waitUntil(viewModel) { it.errorMessage == "Not found" }

        composeRule.onNodeWithContentDescription("Not found").assertExists()
        composeRule.onNodeWithText("Rick Sanchez").assertExists()
    }

    @Test
    fun errorWithoutPriorCharacters_isStillShownBelowSearch() {
        val viewModel = createViewModel {
            kotlin.Result.failure(IllegalStateException("Offline"))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.errorMessage == "Offline" }

        composeRule.onNodeWithContentDescription("Offline").assertExists()
        composeRule.onNode(hasSetTextAction()).assertExists()
        composeRule.onNodeWithText("Rick Sanchez").assertDoesNotExist()
    }

    @Test
    fun typingSearchTextUpdatesViewModelQuery() {
        val viewModel = createViewModel {
            kotlin.Result.success(characters(character()))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }
        composeRule.onNode(hasSetTextAction()).performTextInput("Morty")
        composeRule.waitUntil(5_000) { viewModel.searchQuery.value == "Morty" }

        composeRule.onNode(hasSetTextAction()).assertExists()
    }

    @Test
    fun clearButton_isVisibleWhenIdleAndClearsQuery() {
        val viewModel = createViewModel { query ->
            kotlin.Result.success(
                characters(if (query == null) character() else character(name = "Morty Smith"))
            )
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }
        composeRule.onNode(hasSetTextAction()).performTextInput("Morty")
        waitUntil(viewModel) {
            viewModel.searchQuery.value == "Morty" &&
                it.rickMartyCharacters?.results?.firstOrNull()?.name == "Morty Smith" &&
                !it.isLoading
        }
        composeRule.onNodeWithContentDescription("Clear").performClick()
        composeRule.waitUntil(5_000) { viewModel.searchQuery.value.isEmpty() }

        composeRule.onNode(hasSetTextAction()).assertExists()
    }

    @Test
    fun populatedCharacter_displaysNameAndImageOnly() {
        val viewModel = createViewModel {
            kotlin.Result.success(characters(character()))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }

        composeRule.onNodeWithText("Rick Sanchez").assertExists()
        composeRule.onNodeWithContentDescription("Rick Sanchez character").assertExists()
        composeRule.onNodeWithContentDescription("Species: Human").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Gender: Male").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Status: Alive").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("View origin details for Rick Sanchez, Earth")
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription(
            "View location details for Rick Sanchez, Citadel of Ricks"
        ).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("View 2 episodes featuring Rick Sanchez")
            .assertDoesNotExist()
    }

    @Test
    fun characterWithOptionalFieldsEmpty_hidesTheirRowsAndActions() {
        val sparseCharacter = character(
            name = "Unknown",
            species = "",
            gender = "",
            status = "",
            type = "",
            origin = Origin(name = "", url = ""),
            location = Location(name = "", url = ""),
            episodes = emptyList()
        )
        val viewModel = createViewModel {
            kotlin.Result.success(characters(sparseCharacter))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }

        composeRule.onNodeWithText("Unknown").assertExists()
        composeRule.onNodeWithContentDescription("Species:").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Gender:").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Status:").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("View origin details for Unknown,")
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription("View location details for Unknown,")
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription("View 0 episodes featuring Unknown")
            .assertDoesNotExist()
    }

    @Test
    fun deadCharacter_rendersWithItsNameAndImageWithoutStatus() {
        val viewModel = createViewModel {
            kotlin.Result.success(characters(character(status = "Dead")))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }

        composeRule.onNodeWithText("Rick Sanchez").assertExists()
        composeRule.onNodeWithContentDescription("Rick Sanchez character").assertExists()
        composeRule.onNodeWithContentDescription("Status: Dead").assertDoesNotExist()
    }

    @Test
    fun emptySuccessfulResponse_rendersSearchWithoutCharacterCards() {
        val viewModel = createViewModel {
            kotlin.Result.success(characters())
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }

        composeRule.onNode(hasSetTextAction()).assertExists()
        composeRule.onNodeWithText("Rick Sanchez").assertDoesNotExist()
    }

    @Test
    fun statusFilterDialog_appliesSelectedValue() {
        val viewModel = createViewModel {
            kotlin.Result.success(characters(character()))
        }

        composeRule.setContent { ThemedScreen(viewModel) }
        waitUntil(viewModel) { it.rickMartyCharacters != null && !it.isLoading }

        composeRule.onNodeWithText("Status").performClick()
        composeRule.onNodeWithText("Dead").performClick()
        composeRule.onNodeWithText("Apply").performClick()
        composeRule.waitUntil(5_000) { viewModel.filters.value.status == "Dead" }
        composeRule.onNodeWithText("Status: Dead").assertExists()
    }

    private fun createViewModel(
        fetch: suspend (String?) -> kotlin.Result<RickMartyCharacters>
    ): SearchCharactersViewModel {
        val repository = object : SearchCharacterRepository {
            override suspend fun fetchCharacters(
                name: String?,
                status: String?,
                gender: String?,
                species: String?,
                type: String?
            ): kotlin.Result<RickMartyCharacters> = fetch(name)
        }
        val viewModel = SearchCharactersViewModel(repository)
        val store = ViewModelStore().apply {
            put("SearchCharactersViewModel", viewModel)
        }
        viewModelStores.add(store)
        return viewModel
    }

    @Composable
    private fun ThemedScreen(viewModel: SearchCharactersViewModel) {
        RickAndMortyTheme {
            SearchCharacterScreen(action = mapOf(), viewModel = viewModel)
        }
    }

    private fun waitUntil(
        viewModel: SearchCharactersViewModel,
        condition: (CharacterUIState) -> Boolean
    ) {
        composeRule.waitUntil(5_000) { condition(viewModel.uiState.value) }
    }

    private fun characters(vararg characters: Character) =
        RickMartyCharacters(results = characters.toList())

    private fun character(
        name: String = "Rick Sanchez",
        species: String = "Human",
        gender: String = "Male",
        status: String = "Alive",
        type: String = "",
        origin: Origin = Origin("Earth", "https://example.com/origin"),
        location: Location = Location("Citadel of Ricks", "https://example.com/location"),
        episodes: List<String> = listOf("https://example.com/episode/1", "https://example.com/episode/2")
    ) = Character(
        created = "2017-11-04T18:48:46.250Z",
        episode = episodes,
        gender = gender,
        id = 1,
        image = "https://example.com/rick.png",
        location = location,
        name = name,
        origin = origin,
        species = species,
        status = status,
        type = type,
        url = "https://example.com/character/1"
    )
}
