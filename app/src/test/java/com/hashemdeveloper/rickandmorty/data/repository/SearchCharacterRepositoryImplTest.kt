package com.hashemdeveloper.rickandmorty.data.repository

import com.hashemdeveloper.rickandmorty.data.dto.CharactersDto
import com.hashemdeveloper.rickandmorty.data.dto.Info as InfoDto
import com.hashemdeveloper.rickandmorty.data.dto.Location as LocationDto
import com.hashemdeveloper.rickandmorty.data.dto.Origin as OriginDto
import com.hashemdeveloper.rickandmorty.data.dto.Result as ResultDto
import com.hashemdeveloper.rickandmorty.data.remote.RickMortyApiService
import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import com.hashemdeveloper.rickandmorty.domain.models.Info
import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as CharacterResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class SearchCharacterRepositoryImplTest {

    private val api = mockk<RickMortyApiService>()
    private val repository = SearchCharacterRepositoryImpl(api)

    @Test
    fun fetchCharacters_successMapsAllFieldsAndForwardsFilters() = runBlocking {
        val dto = charactersDto()
        coEvery {
            api.fetchCharacters("Rick", "Alive", "Male", "Human", "Scientist")
        } returns Response.success(dto)

        val result = repository.fetchCharacters(
            name = "Rick",
            status = "Alive",
            gender = "Male",
            species = "Human",
            type = "Scientist"
        )

        assertEquals(Result.success(expectedCharacters()), result)
        coVerify(exactly = 1) {
            api.fetchCharacters("Rick", "Alive", "Male", "Human", "Scientist")
        }
    }

    @Test
    fun fetchCharacters_nullFiltersAreForwardedAsEmptyStrings() = runBlocking {
        coEvery {
            api.fetchCharacters("", "", "", "", "")
        } returns Response.success(CharactersDto(info = null, results = emptyList()))

        val result = repository.fetchCharacters()

        assertEquals(Result.success(RickMartyCharacters(info = null, results = emptyList())), result)
        coVerify(exactly = 1) { api.fetchCharacters("", "", "", "", "") }
    }

    @Test
    fun fetchCharacters_successWithNullBodyReturnsFailure() = runBlocking {
        coEvery {
            api.fetchCharacters(any(), any(), any(), any(), any())
        } returns Response.success<CharactersDto>(null)

        val result = repository.fetchCharacters()

        assertTrue(result.isFailure)
        assertEquals("Response body is null", result.exceptionOrNull()?.message)
    }

    @Test
    fun fetchCharacters_httpErrorIncludesStatusCode() = runBlocking {
        coEvery {
            api.fetchCharacters(any(), any(), any(), any(), any())
        } returns Response.error(
            404,
            "Not Found".toResponseBody("text/plain".toMediaType())
        )

        val result = repository.fetchCharacters(name = "missing")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("404"))
    }

    @Test
    fun fetchCharacters_apiExceptionReturnsFailure() = runBlocking {
        val exception = IllegalStateException("offline")
        coEvery {
            api.fetchCharacters(any(), any(), any(), any(), any())
        } throws exception

        val result = repository.fetchCharacters()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun fetchCharacters_cancellationExceptionIsRethrown() {
        val cancellation = CancellationException("cancelled")
        coEvery {
            api.fetchCharacters(any(), any(), any(), any(), any())
        } throws cancellation

        val thrown = assertThrows(CancellationException::class.java) {
            runBlocking { repository.fetchCharacters() }
        }

        assertSame(cancellation, thrown)
    }

    private fun charactersDto() = CharactersDto(
        info = InfoDto(count = 1, next = "next", pages = 2, prev = 1),
        results = listOf(
            ResultDto(
                created = "2020-01-01",
                episode = listOf("episode/1"),
                gender = "Male",
                id = 1,
                image = "rick.png",
                location = LocationDto("Earth", "location/1"),
                name = "Rick Sanchez",
                origin = OriginDto("Earth", "origin/1"),
                species = "Human",
                status = "Alive",
                type = "Scientist",
                url = "character/1"
            )
        )
    )

    private fun expectedCharacters() = RickMartyCharacters(
        info = Info(count = 1, next = "next", pages = 2, prev = 1),
        results = listOf(
            CharacterResult(
                created = "2020-01-01",
                episode = listOf("episode/1"),
                gender = "Male",
                id = 1,
                image = "rick.png",
                location = Location("Earth", "location/1"),
                name = "Rick Sanchez",
                origin = Origin("Earth", "origin/1"),
                species = "Human",
                status = "Alive",
                type = "Scientist",
                url = "character/1"
            )
        )
    )
}
