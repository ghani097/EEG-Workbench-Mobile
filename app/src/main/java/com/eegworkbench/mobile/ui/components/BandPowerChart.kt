package com.eegworkbench.mobile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eegworkbench.mobile.domain.model.BandPowers
import com.eegworkbench.mobile.ui.theme.*

/**
 * Bar chart showing EEG frequency band powers.
 */
@Composable
fun BandPowerChart(
    bandPowers: BandPowers,
    modifier: Modifier = Modifier
) {
    val bands = listOf(
        Triple("Delta", bandPowers.delta, DeltaColor),
        Triple("Theta", bandPowers.theta, ThetaColor),
        Triple("Alpha", bandPowers.alpha, AlphaColor),
        Triple("Beta", bandPowers.beta, BetaColor),
        Triple("Gamma", bandPowers.gamma, GammaColor)
    )

    // Normalize values
    val maxPower = bands.maxOfOrNull { it.second }?.coerceAtLeast(1f) ?: 1f

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            bands.forEach { (name, power, color) ->
                BandBar(
                    name = name,
                    value = power,
                    maxValue = maxPower,
                    color = color,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun BandBar(
    name: String,
    value: Float,
    maxValue: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val normalizedHeight = if (maxValue > 0) (value / maxValue).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Value label
        Text(
            text = String.format("%.1f", value),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background
                drawRoundRect(
                    color = color.copy(alpha = 0.2f),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(8f, 8f)
                )

                // Value bar
                val barHeight = size.height * normalizedHeight
                drawRoundRect(
                    color = color,
                    topLeft = Offset(0f, size.height - barHeight),
                    size = Size(size.width, barHeight),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Band name
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
