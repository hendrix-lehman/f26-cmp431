package com.example.jounalapp.fake

import com.example.jounalapp.domain.model.Journal
import com.example.jounalapp.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeJournalRepository : JournalRepository {

    // Simulates a reactive Room database table in memory
    private val _entries = MutableStateFlow<List<Journal>>(emptyList())
    private var nextId = 1

    override fun getAllEntries(): Flow<List<Journal>> = _entries.asStateFlow()

    override suspend fun addEntry(journal: Journal) {
        val newEntry = journal.copy(id = nextId++)
        // Prepend to match "ORDER BY dateAdded DESC"
        _entries.update { currentList -> listOf(newEntry) + currentList }
    }

    override suspend fun deleteEntry(journal: Journal) {
        _entries.update { currentList -> currentList.filterNot { it.id == journal.id } }
    }
}