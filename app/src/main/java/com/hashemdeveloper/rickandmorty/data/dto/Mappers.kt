package com.hashemdeveloper.rickandmorty.data.dto

import com.hashemdeveloper.rickandmorty.domain.models.RickMartyCharacters
import com.hashemdeveloper.rickandmorty.domain.models.Info as DomainInfo
import com.hashemdeveloper.rickandmorty.domain.models.Location as DomainLocation
import com.hashemdeveloper.rickandmorty.domain.models.Origin as DomainOrigin
import com.hashemdeveloper.rickandmorty.domain.models.Result as DomainResult

/**
 * Mappers to
 */
fun CharactersDto.toDomain(): RickMartyCharacters = RickMartyCharacters(
    info = info?.toDomain(),
    results = results.map { it.toDomain() },
)

private fun Info.toDomain() = DomainInfo(
    count = count,
    next = next,
    pages = pages,
    prev = prev,
)

private fun Result.toDomain() = DomainResult(
    created = created,
    episode = episode,
    gender = gender,
    id = id,
    image = image,
    location = location.toDomain(),
    name = name,
    origin = origin.toDomain(),
    species = species,
    status = status,
    type = type,
    url = url,
)

private fun Location.toDomain() = DomainLocation(
    name = name,
    url = url,
)

private fun Origin.toDomain() = DomainOrigin(
    name = name,
    url = url,
)