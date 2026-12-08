package com.hashemdeveloper.rickandmorty.domain.repository

import com.hashemdeveloper.rickandmorty.domain.models.Characters

/**
 * Repository interface for searching characters.
 */
interface SearchCharacterRepository {

    /**
     * Fetches characters based on the provided query.
     * @param query The search query to filter characters.
     */
    suspend fun fetchCharacters(query: String? = ""): Result<Characters>
}