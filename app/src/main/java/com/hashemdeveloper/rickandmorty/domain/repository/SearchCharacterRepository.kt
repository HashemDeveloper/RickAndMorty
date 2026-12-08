package com.hashemdeveloper.rickandmorty.domain.repository

import com.hashemdeveloper.rickandmorty.domain.models.Characters

/**
 * Repository interface for searching characters.
 */
interface SearchCharacterRepository {

    /**
     * Fetches characters based on the provided name.
     *
     * @param name The name of the character to filter characters.
     * @param status The status of the character to filter characters (optional).
     * @param gender The gender of the character to filter characters (optional).
     * @param species The species of the character to filter characters (optional).
     * @return A [Result] containing the [Characters] data or an error.
     */
    suspend fun fetchCharacters(name: String? = null, status: String ?= null, gender: String ?= null,
                                species: String ?= null): Result<Characters>
}