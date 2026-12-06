package com.example.jounalapp.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.jounalapp.domain.model.Journal
import com.example.jounalapp.domain.repository.JournalRepository
import com.example.jounalapp.domain.usecase.AddJournalUseCase
import com.example.jounalapp.domain.usecase.DeleteJournalUseCase
import com.example.jounalapp.domain.usecase.GetJournalsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class JournalScreenTest {

    // 1. Register the Compose Test Rule
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: JournalViewModel

    @Before
    fun setUp() {
        val fakeRepo = AndroidTestFakeRepository()
        viewModel = JournalViewModel(
            getJournalsUseCase = GetJournalsUseCase(fakeRepo),
            addJournalUseCase = AddJournalUseCase(fakeRepo),
            deleteJournalUseCase = DeleteJournalUseCase(fakeRepo)
        )

        // 2. Mount the JournalScreen Composable inside the test host
        composeTestRule.setContent {
            MaterialTheme {
                JournalScreen(viewModel = viewModel)
            }
        }
    }

    @Test
    fun initialScreen_displaysFormInputsAndAddButton() {
        // Semantics Matchers find OutlinedTextFields by their Label text
        composeTestRule.onNodeWithText("Entry Title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Content").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add Journal Entry").assertIsDisplayed()
    }

    @Test
    fun addingJournalEntry_displaysCardInLazyColumn_andClearsInputs() {
        // 1. Type text into Title and Content fields
        composeTestRule
            .onNodeWithText("Entry Title")
            .performTextInput("Compose UI Testing")

        composeTestRule
            .onNodeWithText("Content")
            .performTextInput("Semantics matching makes testing declarative UI clean.")

        // 2. Click the Submit Button
        composeTestRule
            .onNodeWithText("Add Journal Entry")
            .performClick()

        // 3. Assert the new card items are rendered on screen
        composeTestRule
            .onNodeWithText("Compose UI Testing")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Semantics matching makes testing declarative UI clean.")
            .assertIsDisplayed()

        // 4. Assert the Delete button inside the newly rendered card is visible
        composeTestRule
            .onNodeWithText("Delete")
            .assertIsDisplayed()
    }

    @Test
    fun clickingDeleteButton_removesJournalCardFromScreen() {
        // Arrange: Create an entry via UI interactions
        composeTestRule.onNodeWithText("Entry Title").performTextInput("Temporary Note")
        composeTestRule.onNodeWithText("Content").performTextInput("This will be deleted.")
        composeTestRule.onNodeWithText("Add Journal Entry").performClick()

        // Verify it exists before deletion
        composeTestRule.onNodeWithText("Temporary Note").assertIsDisplayed()

        // Act: Click the "Delete" button
        composeTestRule.onNodeWithText("Delete").performClick()

        // Assert: Verify the node no longer exists in the Semantics Tree
        composeTestRule.onNodeWithText("Temporary Note").assertDoesNotExist()
        composeTestRule.onNodeWithText("This will be deleted.").assertDoesNotExist()
    }
}

// Lightweight in-memory repository for Instrumented UI tests
private class AndroidTestFakeRepository : JournalRepository {
    private val _entries = MutableStateFlow<List<Journal>>(emptyList())
    private var nextId = 1

    override fun getAllEntries(): Flow<List<Journal>> = _entries.asStateFlow()

    override suspend fun addEntry(journal: Journal) {
        val newEntry = journal.copy(id = nextId++)
        _entries.update { listOf(newEntry) + it }
    }

    override suspend fun deleteEntry(journal: Journal) {
        _entries.update { list -> list.filterNot { it.id == journal.id } }
    }
}