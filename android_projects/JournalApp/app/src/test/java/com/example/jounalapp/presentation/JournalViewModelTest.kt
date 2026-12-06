package com.example.jounalapp.presentation

import com.example.jounalapp.domain.usecase.AddJournalUseCase
import com.example.jounalapp.domain.usecase.DeleteJournalUseCase
import com.example.jounalapp.domain.usecase.GetJournalsUseCase
import com.example.jounalapp.fake.FakeJournalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

    // Test dispatcher that executes coroutines eagerly without thread-switching delays
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var fakeRepository: FakeJournalRepository
    private lateinit var viewModel: JournalViewModel

    @BeforeEach
    fun setUp() {
        // 1. Replace Android's Main thread dispatcher with our JVM test dispatcher
        Dispatchers.setMain(testDispatcher)

        // 2. Wire up Clean Architecture layers using the fake repository
        fakeRepository = FakeJournalRepository()
        val getJournals = GetJournalsUseCase(fakeRepository)
        val addJournal = AddJournalUseCase(fakeRepository)
        val deleteJournal = DeleteJournalUseCase(fakeRepository)

        viewModel = JournalViewModel(getJournals, addJournal, deleteJournal)
    }

    @AfterEach
    fun tearDown() {
        // Restore the original Main dispatcher to prevent leaking state across tests
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("Initial state of entries StateFlow should be an empty list")
    fun initialEntries_isEmpty() = runTest {
        assertTrue(viewModel.entries.value.isEmpty())
    }

    @Test
    @DisplayName("Adding a valid journal entry updates StateFlow with trimmed text")
    fun addEntry_withValidInputs_updatesEntriesState() = runTest {
        // Activate the WhileSubscribed StateFlow using backgroundScope (auto-cancelled after test)
        backgroundScope.launch(testDispatcher) {
            viewModel.entries.collect {}
        }

        // Act
        viewModel.addEntry(title = "  Morning Reflection  ", content = "  Learned JUnit 5 today.  ")

        // Assert
        val currentEntries = viewModel.entries.value
        assertEquals(1, currentEntries.size)
        assertEquals("Morning Reflection", currentEntries[0].title)
        assertEquals("Learned JUnit 5 today.", currentEntries[0].content)
    }

    @Test
    @DisplayName("Adding an entry with blank title or content is ignored by UseCase validation")
    fun addEntry_withBlankInputs_doesNotAddEntry() = runTest {
        backgroundScope.launch(testDispatcher) {
            viewModel.entries.collect {}
        }

        // Act: Attempt invalid submissions
        viewModel.addEntry(title = "   ", content = "Valid content")
        viewModel.addEntry(title = "Valid title", content = "")

        // Assert: Repository remains empty
        assertTrue(viewModel.entries.value.isEmpty())
    }

    @Test
    @DisplayName("Deleting an existing entry removes it from the StateFlow")
    fun deleteEntry_removesEntryFromState() = runTest {
        backgroundScope.launch(testDispatcher) {
            viewModel.entries.collect {}
        }

        // Arrange: Add two entries
        viewModel.addEntry("First Entry", "Body 1")
        viewModel.addEntry("Second Entry", "Body 2")
        assertEquals(2, viewModel.entries.value.size)

        // Act: Delete the top entry ("Second Entry")
        val entryToDelete = viewModel.entries.value.first()
        viewModel.deleteEntry(entryToDelete)

        // Assert: Only "First Entry" remains
        assertEquals(1, viewModel.entries.value.size)
        assertEquals("First Entry", viewModel.entries.value[0].title)
    }
}