package com.hashemdeveloper.rickandmorty.domain.models

import kotlinx.serialization.Serializable


/**
 * data class for the response from the API.
 *
 * @param info - contains information about the response, such as the number of results and pages.
 * @param results - a list of rickMartyCharacters returned from the API.
 */
@Serializable
data class RickMartyCharacters(
    val info: Info ?= null,
    val results: List<Result>
)

/**
 * data class for the information about the response.
 *
 * @param count - the number of results returned.
 * @param next - the URL for the next page of results.
 * @param pages - the total number of pages available.
 * @param prev - the URL for the previous page of results.
 */
@Serializable
data class Info(
    val count: Int,
    val next: String ?= null,
    val pages: Int ?= null,
    val prev: Int ?= null
)

/**
 * data class for the location of a character.
 *
 * @param name - the name of the location.
 * @param url - the URL of the location.
 */
@Serializable
data class Location(
    val name: String,
    val url: String
)

/**
 * data class for the origin of a character.
 *
 * @param name - the name of the origin.
 * @param url - the URL of the origin.
 */
@Serializable
data class Origin(
    val name: String,
    val url: String
)

/**
 * data class for the result of a character.
 *
 * @param created - the creation date of the character.
 * @param episode - a list of episodes the character appeared in.
 * @param gender - the gender of the character.
 * @param id - the unique identifier of the character.
 * @param image - the URL of the character's image.
 * @param location - the location of the character.
 * @param name - the name of the character.
 * @param origin - the origin of the character.
 * @param species - the species of the character.
 * @param status - the status of the character.
 * @param type - the type of the character.
 * @param url - the URL of the character.
 */
@Serializable
data class Result(
    val created: String,
    val episode: List<String>,
    val gender: String,
    val id: Int,
    val image: String,
    val location: Location,
    val name: String,
    val origin: Origin,
    val species: String,
    val status: String,
    val type: String,
    val url: String
)