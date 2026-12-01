package com.example.stopwatchapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.stopwatchapp.ui.theme.StopwatchAppTheme

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stopwatchapp.ui.StopwatchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StopwatchAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    StopwatchScreen()
                }
            }
        }
    }
}

@Composable
fun StopwatchScreen(viewModel: StopwatchViewModel = viewModel()) {
    val time by viewModel.timeState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Stopwatch", fontSize = 28.sp)
        Text("$time", fontSize = 64.sp, modifier = Modifier.padding(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.startTimer() }) { Text("Start") }
            Button(onClick = { viewModel.stopTimer() }) { Text("Stop") }
            Button(onClick = { viewModel.resetTimer() }) { Text("Reset") }
        }
    }
}