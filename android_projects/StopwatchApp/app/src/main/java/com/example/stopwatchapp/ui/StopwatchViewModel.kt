package com.example.stopwatchapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {
    private val _timeState = MutableStateFlow(0)
    val timeState = _timeState.asStateFlow()

    private var job: Job? = null

    private val tickerFlow = flow {
        var count = 0
        while (true) {
            delay(1000)
            count++
            emit(count)
        }
    }

    fun startTimer() {
        if (job != null) return // Already running
        job = viewModelScope.launch {
            tickerFlow.collect { time ->
                _timeState.value = time
            }
        }
    }

    fun stopTimer() {
        job?.cancel()
        job = null
    }

    fun resetTimer() {
        stopTimer()
        _timeState.value = 0
    }
}
