package com.hashemdeveloper.rickandmorty.presentation.details

import android.content.Context
import android.net.Uri
import com.hashemdeveloper.rickandmorty.R
import com.hashemdeveloper.rickandmorty.domain.models.CharacterImageShareException
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareError
import com.hashemdeveloper.rickandmorty.domain.models.CharacterShareEvent
import com.hashemdeveloper.rickandmorty.domain.models.Location
import com.hashemdeveloper.rickandmorty.domain.models.Origin
import com.hashemdeveloper.rickandmorty.domain.models.Result as Character
import com.hashemdeveloper.rickandmorty.presentation.search.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun formattedCreatedDate_supportsMilliseconds() = withUsUtc {
        val viewModel = viewModel(character("2017-11-04T18:48:46.250Z"))

        assertEquals("November 4, 2017", viewModel.formattedCreatedDate)
    }

    @Test
    fun formattedCreatedDate_supportsTimestampWithoutMilliseconds() = withUsUtc {
        val viewModel = viewModel(character("2017-11-04T18:48:46Z"))

        assertEquals("November 4, 2017", viewModel.formattedCreatedDate)
    }

    @Test
    fun formattedCreatedDate_preservesUnparseableValue() = withUsUtc {
        val invalidDate = "not-a-date"
        val viewModel = viewModel(character(invalidDate))

        assertEquals(invalidDate, viewModel.formattedCreatedDate)
    }

    @Test
    fun shareCharacter_publishesImageAndAllAvailableMetadata() = withUsUtc {
        runTest {
            val shareUri = mockk<Uri>()
            val imageSharer = mockk<CharacterImageSharer>()
            coEvery {
                imageSharer.createShareImageUri("https://example.com/character.png", 1)
            } returns shareUri
            val viewModel = viewModel(character("2017-11-04T18:48:46Z"), imageSharer)
            val shareEvent = async { viewModel.shareEventFlow.first() }

            viewModel.onShareClicked()
            runCurrent()

            assertEquals(
                CharacterShareEvent.Ready(
                    imageUri = shareUri,
                    metadata = """
                        Name: Rick Sanchez
                        Species: Human
                        Status: Alive
                        Origin: Earth
                        Type: Genius
                        Created: November 4, 2017
                    """.trimIndent()
                ),
                shareEvent.await()
            )
            assertFalse(viewModel.shareUiState.value.isSharing)
            assertNull(viewModel.shareUiState.value.error)
        }
    }

    @Test
    fun shareCharacter_omitsBlankType() = runTest {
        val imageSharer = mockk<CharacterImageSharer>()
        coEvery { imageSharer.createShareImageUri(any(), any()) } returns mockk()
        val viewModel = viewModel(character(type = " "), imageSharer)
        val shareEvent = async { viewModel.shareEventFlow.first() }

        viewModel.onShareClicked()
        runCurrent()

        assertTrue((shareEvent.await() as CharacterShareEvent.Ready).metadata
            .lines()
            .none { it.startsWith("Type:") })
    }

    @Test
    fun shareCharacter_imageFailureResetsLoadingAndReportsError() = runTest {
        val imageSharer = mockk<CharacterImageSharer>()
        coEvery {
            imageSharer.createShareImageUri(any(), any())
        } throws CharacterImageShareException(CharacterShareError.IMAGE_LOAD_FAILED)
        val viewModel = viewModel(character(), imageSharer)

        viewModel.onShareClicked()
        runCurrent()

        assertFalse(viewModel.shareUiState.value.isSharing)
        assertEquals(
            CharacterShareError.IMAGE_LOAD_FAILED,
            viewModel.shareUiState.value.error
        )
    }

    @Test
    fun shareLaunchFailure_isReportedInUiState() {
        val viewModel = viewModel(character())

        viewModel.onShareLaunchFailed()

        assertEquals(
            CharacterShareError.SHARE_UNAVAILABLE,
            viewModel.shareUiState.value.error
        )
    }

    private fun viewModel(
        character: Character,
        imageSharer: CharacterImageSharer = mockk(relaxed = true)
    ): CharacterDetailsViewModel {
        val context = mockk<Context>()
        every { context.getString(R.string.character_name) } returns "Name"
        every { context.getString(R.string.species) } returns "Species"
        every { context.getString(R.string.status) } returns "Status"
        every { context.getString(R.string.origin) } returns "Origin"
        every { context.getString(R.string.type) } returns "Type"
        every { context.getString(R.string.created) } returns "Created"
        return CharacterDetailsViewModel(character, context, imageSharer)
    }

    private fun character(
        created: String = "2017-11-04T18:48:46.250Z",
        type: String = "Genius"
    ) = Character(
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
        type = type,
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
