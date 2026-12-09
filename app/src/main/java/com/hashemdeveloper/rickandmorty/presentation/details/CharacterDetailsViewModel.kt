package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.domain.models.CharacterImageShareException
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareEvent
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareUiState
import com.hashemdeveloper.rickandmorty.domain.models.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * ViewModel to handle the details of a character.
 *
 * @param result The character result data.
 * @param applicationContext The application context for accessing resources.
 * @param characterImageSharer The utility for sharing character images.
 */
@HiltViewModel(assistedFactory = CharacterDetailsViewModel.Factory::class)
class CharacterDetailsViewModel @AssistedInject constructor(
    @Assisted val result: Result,
    @param:ApplicationContext private val applicationContext: Context,
    private val characterImageSharer: CharacterImageSharer
) : ViewModel() {

    val formattedCreatedDate: String = formatCreatedDate(result.created)

    private val _shareUiState = MutableStateFlow(CharacterShareUiState())
    val shareUiState = _shareUiState.asStateFlow()

    private val _shareEvents = Channel<CharacterShareEvent>(Channel.BUFFERED)
    val shareEventFlow = _shareEvents.receiveAsFlow()

    @AssistedFactory
    interface Factory {
        fun create(result: Result): CharacterDetailsViewModel
    }

    fun onShareClicked() {
        if (_shareUiState.value.isSharing) return

        viewModelScope.launch {
            _shareUiState.update { it.copy(isSharing = true, error = null) }
            try {
                val imageUri = characterImageSharer.createShareImageUri(
                    imageUrl = result.image,
                    characterId = result.id
                )
                _shareEvents.send(
                    CharacterShareEvent.Ready(
                        imageUri = imageUri,
                        metadata = createShareMetadata()
                    )
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: CharacterImageShareException) {
                _shareUiState.update { it.copy(error = error.reason) }
            } finally {
                _shareUiState.update { it.copy(isSharing = false) }
            }
        }
    }

    fun onShareLaunchFailed() {
        _shareUiState.update { it.copy(error = CharacterShareError.SHARE_UNAVAILABLE) }
    }

    /**
     * Creates the share metadata string.
     */
    private fun createShareMetadata(): String = buildList {
        add("${applicationContext.getString(R.string.character_name)}: ${result.name}")
        add("${applicationContext.getString(R.string.species)}: ${result.species}")
        add("${applicationContext.getString(R.string.status)}: ${result.status}")
        add("${applicationContext.getString(R.string.origin)}: ${result.origin.name}")
        if (result.type.isNotBlank()) {
            add("${applicationContext.getString(R.string.type)}: ${result.type}")
        }
        add("${applicationContext.getString(R.string.created)}: $formattedCreatedDate")
    }.joinToString(separator = "\n")

    /**
     * Formats the created date string to a more readable format.
     *
     * @param value The original created date string.
     * @return A formatted date string in the format "MMMM d, yyyy" or the original string if parsing fails.
     */
    private fun formatCreatedDate(value: String): String {
        val patterns = listOf(
            ISO_8601_WITH_MILLIS,
            ISO_8601_WITHOUT_MILLIS
        )
        val date = patterns.firstNotNullOfOrNull { pattern ->
            val parser = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val position = ParsePosition(0)
            parser.parse(value, position)?.takeIf { position.index == value.length }
        } ?: return value

        return SimpleDateFormat(OUTPUT_DATE_FORMAT, Locale.getDefault()).format(date)
    }

    override fun onCleared() {
        _shareEvents.close()
        super.onCleared()
    }

    companion object {
        private const val ISO_8601_WITH_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSSX"
        private const val ISO_8601_WITHOUT_MILLIS = "yyyy-MM-dd'T'HH:mm:ssX"
        private const val OUTPUT_DATE_FORMAT = "MMMM d, yyyy"
    }
}