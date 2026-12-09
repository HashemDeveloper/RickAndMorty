package com.hashemdeveloper.rickandmorty.domain.repository

import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters

/**
 * Repository interface for searching rickMartyCharacters.
 */
interface SearchCharacterRepository {

    /**
     * Fetches rickMartyCharacters based on the provided name.
     *
     * @param name The name of the character to filter rickMartyCharacters.
     * @param status The status of the character to filter rickMartyCharacters (optional).
     * @param gender The gender of the character to filter rickMartyCharacters (optional).
     * @param species The species of the character to filter rickMartyCharacters (optional).
     * @param type The character type to filter rickMartyCharacters (optional).
     * @return A [Result] containing the [RickMartyCharacters] data or an error.
     */
    suspend fun fetchCharacters(
        name: String? = null,
        status: String? = null,
        gender: String? = null,
        species: String? = null,
        type: String? = null
    ): Result<RickMartyCharacters>
}