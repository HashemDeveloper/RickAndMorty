package com.hashemdeveloper.rickandmorty.data.remote

import com.hashemdeveloper.rickandmorty.data.dto.CharactersDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Repository interface for fetching rickMartyCharacters from the API.
 */
interface RickMortyApiService {

    /**
     * Function to fetch rickMartyCharacters from the API.
     *
     * @param name The name of the character to search for.
     * @return A [Response] containing a [CharactersDto] object with the search results
     */
    @GET("character/")
    suspend fun fetchCharacters(
        @Query("name") name: String ?= null,
        @Query("status") status: String ?= null,
        @Query("gender") gender: String ?= null,
        @Query("species") species: String ?= null,
        @Query("type") type: String ?= null,
    ): Response<CharactersDto>
}