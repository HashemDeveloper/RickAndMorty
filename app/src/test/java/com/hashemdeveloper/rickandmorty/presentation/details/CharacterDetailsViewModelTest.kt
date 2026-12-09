package com.hashemdeveloper.rickandmorty.presentation.details

import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as Character
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterDetailsViewModelTest {

    @Test
    fun formattedCreatedDate_supportsMilliseconds() = withUsUtc {
        val viewModel = CharacterDetailsViewModel(character("2017-11-04T18:48:46.250Z"))

        assertEquals("November 4, 2017", viewModel.formattedCreatedDate)
    }

    @Test
    fun formattedCreatedDate_supportsTimestampWithoutMilliseconds() = withUsUtc {
        val viewModel = CharacterDetailsViewModel(character("2017-11-04T18:48:46Z"))

        assertEquals("November 4, 2017", viewModel.formattedCreatedDate)
    }

    @Test
    fun formattedCreatedDate_preservesUnparseableValue() = withUsUtc {
        val invalidDate = "not-a-date"
        val viewModel = CharacterDetailsViewModel(character(invalidDate))

        assertEquals(invalidDate, viewModel.formattedCreatedDate)
    }

    private fun character(created: String) = Character(
        created = created,
        episode = emptyList(),
        gender = "Male",
        id = 1,
        image = "https://example.com/character.png",
        location = Location(name = "Earth", url = ""),
        name = "Rick Sanchez",
        origin = Origin(name = "Earth", url = ""),
        species = "Human",
        status = "Alive",
        type = "",
        url = ""
    )

    private inline fun withUsUtc(test: () -> Unit) {
        val originalLocale = Locale.getDefault()
        val originalTimeZone = TimeZone.getDefault()
        try {
            Locale.setDefault(Locale.US)
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            test()
        } finally {
            Locale.setDefault(originalLocale)
            TimeZone.setDefault(originalTimeZone)
        }
    }
}
