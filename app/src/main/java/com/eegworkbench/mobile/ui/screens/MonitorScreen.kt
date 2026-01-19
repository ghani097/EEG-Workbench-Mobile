package com.eegworkbench.mobile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eegworkbench.mobile.domain.model.BandPowers
import com.eegworkbench.mobile.domain.model.CognitiveMetrics
import com.eegworkbench.mobile.domain.model.ConnectionState
import com.eegworkbench.mobile.ui.components.BandPowerChart
import com.eegworkbench.mobile.ui.components.MetricGauge
import com.eegworkbench.mobile.ui.components.SignalPlot
import com.eegworkbench.mobile.ui.theme.*

/**
 * Main monitoring screen with real-time EEG visualization.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorScreen(
    onNavigateBack: () -> Unit,
    onNavigateToValidation: () -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val bandPowers by viewModel.bandPowers.collectAsState()
    val cognitiveMetrics by viewModel.cognitiveMetrics.collectAsState()
    val signalBuffer by viewModel.signalBuffer.collectAsState()
    val sampleRate by viewModel.sampleRate.collectAsState()

    // Start data collection when screen is shown
    LaunchedEffect(Unit) {
        viewModel.startDataCollection()
    }

    // Stop when leaving
    DisposableEffect(Unit) {
        onDispose {
            // Data collection continues in background
        }
    }

    // Navigate back if disconnected
    LaunchedEffect(connectionState) {
        if (connectionState is ConnectionState.Disconnected) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("EEG Monitor")
                        if (connectionState is ConnectionState.Connected) {
                            Text(
                                text = (connectionState as ConnectionState.Connected).streamInfo.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.disconnect()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToValidation) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = "Validate EEG")
                    }
                    IconButton(onClick = { viewModel.disconnect() }) {
                        Icon(Icons.Default.LinkOff, contentDescription = "Disconnect")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Connection status
            ConnectionStatusCard(connectionState)

            // Signal plot
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    Text(
                        text = "EEG Signal",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SignalPlot(
                        data = signalBuffer,
                        sampleRate = sampleRate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }

            // Cognitive metrics
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Cognitive Metrics",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetricGauge(
                            label = "Engagement",
                            value = cognitiveMetrics.engagement,
                            color = EEGPrimary
                        )
                        MetricGauge(
                            label = "Focus",
                            value = cognitiveMetrics.focus,
                            color = EEGSuccess
                        )
                        MetricGauge(
                            label = "Relaxation",
                            value = cognitiveMetrics.relaxation,
                            color = EEGSecondary
                        )
                    }
                }
            }

            // Band powers
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Band Powers",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BandPowerChart(
                        bandPowers = bandPowers,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                }
            }

            // Validate button
            Button(
                onClick = onNavigateToValidation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Validate EEG Data")
            }
        }
    }
}

@Composable
fun ConnectionStatusCard(connectionState: ConnectionState) {
    val (icon, text, color) = when (connectionState) {
        is ConnectionState.Connected -> Triple(
            Icons.Default.CheckCircle,
            "Connected to ${connectionState.streamInfo.name}",
            EEGSuccess
        )
        is ConnectionState.Connecting -> Triple(
            Icons.Default.Sync,
            "Connecting...",
            EEGWarning
        )
        is ConnectionState.Searching -> Triple(
            Icons.Default.Search,
            "Searching for streams...",
            EEGPrimary
        )
        is ConnectionState.Disconnected -> Triple(
            Icons.Default.LinkOff,
            "Disconnected",
            EEGError
        )
        is ConnectionState.Error -> Triple(
            Icons.Default.Error,
            connectionState.message,
            EEGError
        )
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = color,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
