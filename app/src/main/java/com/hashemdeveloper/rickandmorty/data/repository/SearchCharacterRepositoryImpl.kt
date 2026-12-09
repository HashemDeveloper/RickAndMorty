package com.hashemdeveloper.rickandmorty.data.repository

import com.hashemdeveloper.rickandmorty.data.dto.toDomain
import com.hashemdeveloper.rickandmorty.data.remote.RickMortyApiService
import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import com.hashemdeveloper.rickandmorty.domain.repository.SearchCharacterRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

/**
 * Repository implementation for fetching rickMartyCharacters based on a search query.
 */
class SearchCharacterRepositoryImpl @Inject constructor(
    private val api: RickMortyApiService
): SearchCharacterRepository {


    override suspend fun fetchCharacters(
        name: String?,
        status: String?,
        gender: String?,
        species: String?,
        type: String?
    ): Result<RickMartyCharacters> {
        try {
            val response = api.fetchCharacters(
                name = name.orEmpty(),
                status = status.orEmpty(),
                gender = gender.orEmpty(),
                species = species.orEmpty(),
                type = type.orEmpty()
            )
            return if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.success(data.toDomain())
                } else {
                    Result.failure(Throwable("Response body is null"))
                }
            } else {
                Result.failure(Throwable("Error fetching rickMartyCharacters: ${response.code()} ${response.message()}"))
            }
        } catch (ex: Exception) {
            if (ex is CancellationException) {
                throw ex
            } else {
                return Result.failure(ex)
            }
        }
    }
}