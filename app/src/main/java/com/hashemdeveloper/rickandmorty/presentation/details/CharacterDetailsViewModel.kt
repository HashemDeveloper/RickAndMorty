package com.hashemdeveloper.rickandmorty.presentation.details

import androidx.lifecycle.ViewModel
import com.hashemdeveloper.rickandmorty.domain.models.Result
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@HiltViewModel(assistedFactory = CharacterDetailsViewModel.Factory::class)
class CharacterDetailsViewModel @AssistedInject constructor(
    @Assisted val result: Result
) : ViewModel() {

    val formattedCreatedDate: String = formatCreatedDate(result.created)

    @AssistedFactory
    interface Factory {
        fun create(result: Result): CharacterDetailsViewModel
    }

    /**
     * Formats the created date string to a more readable format.
     *
     * @param value The original created date string.
     * @return A formatted date string in the format "MMMM d, yyyy" or the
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

    companion object {
        private const val ISO_8601_WITH_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSSX"
        private const val ISO_8601_WITHOUT_MILLIS = "yyyy-MM-dd'T'HH:mm:ssX"
        private const val OUTPUT_DATE_FORMAT = "MMMM d, yyyy"
    }
}