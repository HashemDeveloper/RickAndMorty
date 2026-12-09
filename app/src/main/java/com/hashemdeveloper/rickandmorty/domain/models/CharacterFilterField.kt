package com.hashemdeveloper.rickandmorty.domain.models

/**
 * Represents a field for filtering characters.
 */
enum class CharacterFilterField {
    STATUS,
    SPECIES,
    TYPE
}

/**
 * Represents the search filters for characters.
 *
 * @param status The status of the characters.
 * @param species The species of the characters.
 * @param type The type of the characters.
 */
data class CharacterSearchFilters(
    val status: String? = null,
    val species: String? = null,
    val type: String? = null
) {
    /**
     * Get the value for a specific filter field.
     *
     * @param field The filter field to get the value for.
     * @return The value for the specified filter field, or null if not set.
     */
    fun valueFor(field: CharacterFilterField): String? = when (field) {
        CharacterFilterField.STATUS -> status
        CharacterFilterField.SPECIES -> species
        CharacterFilterField.TYPE -> type
    }

    /**
     * Check if the search filters are empty.
     */
    fun isEmpty(): Boolean = status == null && species == null && type == null
}