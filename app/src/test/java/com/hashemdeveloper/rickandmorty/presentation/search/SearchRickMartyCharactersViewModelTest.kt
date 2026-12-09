package com.hashemdeveloper.rickandmorty.presentation.search

import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import com.hashemdeveloper.rickandmorty.domain.models.CharacterFilterField
import com.hashemdeveloper.rickandmorty.domain.models.CharacterSearchFilters
import com.hashemdeveloper.rickandmorty.domain.models.Info
import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as CharacterResult
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchRickMartyCharactersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialRequest_successPublishesCharacters() = runTest {
        val characters = characters("Rick Sanchez", 1)
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } returns Result.success(characters)

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()

        assertEquals(characters, viewModel.uiState.value.rickMartyCharacters)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        coVerify(exactly = 1) {
            repository.fetchCharacters(null, null, null, null, null)
        }
    }

    @Test
    fun searchLoadingRetainsCharactersAndSuccessReplacesThem() = runTest {
        val original = characters("Rick Sanchez", 1)
        val filtered = characters("Rick", 2)
        val pendingResult = CompletableDeferred<Result<RickMartyCharacters>>()
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } coAnswers {
            when (firstArg<String?>()) {
                null -> Result.success(original)
                "Rick" -> pendingResult.await()
                else -> Result.success(filtered)
            }
        }

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged(" Rick ")
        advanceTimeBy(300)
        runCurrent()

        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals(original, viewModel.uiState.value.rickMartyCharacters)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(" Rick ", viewModel.searchQuery.value)

        pendingResult.complete(Result.success(filtered))
        runCurrent()

        assertEquals(filtered, viewModel.uiState.value.rickMartyCharacters)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        coVerify(exactly = 1) {
            repository.fetchCharacters("Rick", null, null, null, null)
        }
    }

    @Test
    fun notFoundFailureRetainsCharactersAndShowsFriendlyMessage() = runTest {
        val original = characters("Rick Sanchez", 1)
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } coAnswers {
            if (firstArg<String?>() == null) {
                Result.success(original)
            } else {
                Result.failure(IllegalStateException("Error fetching rickMartyCharacters: 404 Not Found"))
            }
        }

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged("missing")
        advanceTimeBy(300)
        runCurrent()

        assertEquals(original, viewModel.uiState.value.rickMartyCharacters)
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Not found", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun otherFailureRetainsCharactersAndUsesExceptionMessage() = runTest {
        val original = characters("Rick Sanchez", 1)
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } coAnswers {
            if (firstArg<String?>() == null) {
                Result.success(original)
            } else {
                Result.failure(IllegalStateException("offline"))
            }
        }

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged("Rick")
        advanceTimeBy(300)
        runCurrent()

        assertEquals(original, viewModel.uiState.value.rickMartyCharacters)
        assertEquals("offline", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun failureWithoutMessageUsesFallback() = runTest {
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } returns Result.failure(Throwable())

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()

        assertNull(viewModel.uiState.value.rickMartyCharacters)
        assertEquals("Unable to load rickMartyCharacters", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun newerQueryCancelsOldRequestAndPublishesLatestResults() = runTest {
        val original = characters("Rick Sanchez", 1)
        val latest = characters("Morty Smith", 2)
        var oldRequestCancelled = false
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } coAnswers {
            when (firstArg<String?>()) {
                null -> Result.success(original)
                "Rick" -> try {
                    awaitCancellation()
                } finally {
                    oldRequestCancelled = true
                }
                else -> Result.success(latest)
            }
        }

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged("Rick")
        advanceTimeBy(300)
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.onSearchQueryChanged("Morty")
        advanceTimeBy(300)
        runCurrent()

        assertTrue(oldRequestCancelled)
        assertEquals(latest, viewModel.uiState.value.rickMartyCharacters)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun whitespaceQueryIsTrimmedAndDoesNotRepeatBlankRequest() = runTest {
        val characters = characters("Rick Sanchez", 1)
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } returns Result.success(characters)

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged("   ")
        runCurrent()

        coVerify(exactly = 1) {
            repository.fetchCharacters(null, null, null, null, null)
        }
        assertEquals(characters, viewModel.uiState.value.rickMartyCharacters)
    }

    @Test
    fun selectedFiltersAreCombinedAndPassedToRepository() = runTest {
        val characters = characters("Rick Sanchez", 1)
        val repository = mockk<SearchCharacterRepository>()
        coEvery {
            repository.fetchCharacters(any(), any(), any(), any(), any())
        } returns Result.success(characters)

        val viewModel = SearchCharactersViewModel(repository)
        runCurrent()
        viewModel.onSearchQueryChanged("Rick")
        viewModel.onFilterChanged(CharacterFilterField.STATUS, "Alive")
        viewModel.onFilterChanged(CharacterFilterField.SPECIES, "Human")
        viewModel.onFilterChanged(CharacterFilterField.TYPE, "Scientist")
        advanceTimeBy(300)
        runCurrent()

        assertEquals(
            CharacterSearchFilters(
                status = "Alive",
                species = "Human",
                type = "Scientist"
            ),
            viewModel.filters.value
        )
        coVerify(exactly = 1) {
            repository.fetchCharacters("Rick", "Alive", null, "Human", "Scientist")
        }
    }

    private fun characters(name: String, id: Int) = RickMartyCharacters(
        info = Info(count = 1, pages = 1),
        results = listOf(
            CharacterResult(
                created = "2020-01-01",
                episode = emptyList(),
                gender = "Male",
                id = id,
                image = "",
                location = Location("Earth", "location/1"),
                name = name,
                origin = Origin("Earth", "origin/1"),
                species = "Human",
                status = "Alive",
                type = "",
                url = "character/$id"
            )
        )
    )
}
