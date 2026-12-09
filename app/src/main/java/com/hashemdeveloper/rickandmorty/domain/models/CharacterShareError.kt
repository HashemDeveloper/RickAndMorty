package com.hashemdeveloper.rickandmorty.domain.models

import android.net.Uri

/**
 * Represents the different errors that can occur during character image sharing.
 */
enum class CharacterShareError {
    IMAGE_UNAVAILABLE,
    IMAGE_LOAD_FAILED,
    CACHE_UNAVAILABLE,
    SHARE_UNAVAILABLE
}

/**
 * Represents the UI state for character image sharing.
 *
 * @param isSharing Indicates whether the sharing process is currently in progress.
 * @param error Represents any error that occurred during the sharing process.
 */
data class CharacterShareUiState(
    val isSharing: Boolean = false,
    val error: CharacterShareError? = null
)

/**
 * Represents the events that can occur during character image sharing.
 */
sealed interface CharacterShareEvent {
    /**
     * Represents the event when the sharing process is ready to start.
     *
     * @param imageUri The URI of the image to be shared.
     * @param metadata The metadata associated with the image.
     */
    data class Ready(
        val imageUri: Uri,
        val metadata: String
    ) : CharacterShareEvent
}

/**
 * Represents an exception that occurs during character image sharing.
 *
 * @param reason The reason for the exception.
 * @param cause The underlying cause of the exception.
 */
class CharacterImageShareException(
    val reason: CharacterShareError,
    cause: Throwable? = null
) : Exception(cause)
