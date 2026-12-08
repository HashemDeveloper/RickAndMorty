package com.hashemdeveloper.rickandmorty.data.remote

import com.hashemdeveloper.rickandmorty.data.dto.CharactersDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Repository interface for fetching characters from the API.
 */
interface RickMortyApiService {

    /**
     * Function to fetch characters from the API.
     *
     * @param name The name of the character to search for.
     * @return A [Response] containing a [CharactersDto] object with the search results
     */
    @GET("/character/")
    fun fetchCharacters(
        @Query("name") name: String
    ): Response<CharactersDto>
}