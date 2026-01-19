package com.eegworkbench.mobile.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eegworkbench.mobile.domain.model.EEGValidationResult
import com.eegworkbench.mobile.ui.theme.*
import kotlin.math.min

/**
 * EEG Validation screen showing resemblance score.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidationScreen(
    onNavigateBack: () -> Unit,
    viewModel: ValidationViewModel = hiltViewModel()
) {
    val validationResult by viewModel.validationResult.collectAsState()
    val isValidating by viewModel.isValidating.collectAsState()

    // Start validation when screen opens
    LaunchedEffect(Unit) {
        viewModel.validateEEG()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EEG Validation") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isValidating) {
                Spacer(modifier = Modifier.height(48.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(80.dp),
                    strokeWidth = 6.dp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Analyzing EEG data...",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Collecting 5 seconds of data for validation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            } else if (validationResult != null) {
                val result = validationResult!!

                // Score circle
                ValidationScoreCircle(
                    score = result.overallScore,
                    isLikelyEEG = result.isLikelyEEG
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Verdict
                Text(
                    text = if (result.isLikelyEEG)
                        "Data appears to be real EEG"
                    else
                        "Data may not be real EEG",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (result.isLikelyEEG) EEGSuccess else EEGWarning
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Criteria breakdown
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Validation Criteria",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        CriterionBar("Amplitude Range", result.amplitudeScore)
                        Spacer(modifier = Modifier.height(8.dp))
                        CriterionBar("Frequency Content", result.frequencyScore)
                        Spacer(modifier = Modifier.height(8.dp))
                        CriterionBar("Spectral Slope (1/f)", result.spectralSlopeScore)
                        Spacer(modifier = Modifier.height(8.dp))
                        CriterionBar("Channel Correlation", result.correlationScore)
                        Spacer(modifier = Modifier.height(8.dp))
                        CriterionBar("Temporal Dynamics", result.dynamicsScore)
                    }
                }

                // Warnings
                if (result.warnings.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = EEGWarning.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = EEGWarning
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Warnings",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EEGWarning
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            result.warnings.forEach { warning ->
                                Text(
                                    text = "• $warning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.validateEEG() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Re-validate")
                    }

                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (result.isLikelyEEG) "Continue" else "Proceed Anyway")
                    }
                }
            } else {
                // No data
                Spacer(modifier = Modifier.height(48.dp))
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Not enough data for validation",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Please wait for more data to accumulate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = { viewModel.validateEEG() }) {
                    Text("Try Again")
                }
            }
        }
    }
}

@Composable
fun ValidationScoreCircle(
    score: Float,
    isLikelyEEG: Boolean
) {
    val color = when {
        score >= 70 -> EEGSuccess
        score >= 50 -> EEGWarning
        else -> EEGError
    }

    Box(
        modifier = Modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12f
            val radius = (min(size.width, size.height) - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)

            // Background circle
            drawCircle(
                color = color.copy(alpha = 0.2f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * (score / 100f),
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${score.toInt()}%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = "EEG Resemblance",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CriterionBar(
    name: String,
    score: Float
) {
    val color = when {
        score >= 70 -> EEGSuccess
        score >= 50 -> EEGWarning
        else -> EEGError
    }

    val status = when {
        score >= 70 -> "OK"
        score >= 50 -> "!"
        else -> "X"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(120.dp)
        )

        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f),
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${score.toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.width(36.dp)
        )

        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.width(24.dp)
        )
    }
}
