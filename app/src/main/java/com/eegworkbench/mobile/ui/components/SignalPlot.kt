package com.eegworkbench.mobile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eegworkbench.mobile.domain.model.StandardChannels
import kotlin.math.min

/**
 * Real-time multi-channel EEG signal plot.
 */
@Composable
fun SignalPlot(
    data: Array<FloatArray>,
    sampleRate: Double,
    modifier: Modifier = Modifier,
    maxChannelsToShow: Int = 8,
    backgroundColor: Color = Color(0xFF1E1E1E)
) {
    val channelColors = listOf(
        Color(0xFFE57373),
        Color(0xFF81C784),
        Color(0xFF64B5F6),
        Color(0xFFFFB74D),
        Color(0xFFBA68C8),
        Color(0xFF4DD0E1),
        Color(0xFFAED581),
        Color(0xFFFF8A65)
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (data.isEmpty() || data[0].isEmpty()) {
            // Draw placeholder
            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = Offset(0f, size.height / 2),
                end = Offset(size.width, size.height / 2),
                strokeWidth = 1f
            )
            return@Canvas
        }

        val channelsToShow = min(data.size, maxChannelsToShow)
        val channelHeight = size.height / channelsToShow
        val samplesPerPixel = data[0].size / size.width

        // Draw each channel
        for (ch in 0 until channelsToShow) {
            val channelData = data[ch]
            val yCenter = channelHeight * (ch + 0.5f)
            val color = channelColors[ch % channelColors.size]

            // Draw center line
            drawLine(
                color = Color.Gray.copy(alpha = 0.2f),
                start = Offset(0f, yCenter),
                end = Offset(size.width, yCenter),
                strokeWidth = 0.5f
            )

            // Draw signal
            val path = Path()
            var started = false

            // Compute scale based on channel data range
            val maxAmp = channelData.maxOrNull()?.let { kotlin.math.abs(it) } ?: 1f
            val minAmp = channelData.minOrNull()?.let { kotlin.math.abs(it) } ?: 1f
            val scale = channelHeight * 0.4f / maxOf(maxAmp, minAmp, 1f)

            // Downsample for display
            val step = maxOf(1, (channelData.size / size.width).toInt())

            for (i in channelData.indices step step) {
                val x = (i.toFloat() / channelData.size) * size.width
                val y = yCenter - channelData[i] * scale

                if (!started) {
                    path.moveTo(x, y.coerceIn(yCenter - channelHeight/2, yCenter + channelHeight/2))
                    started = true
                } else {
                    path.lineTo(x, y.coerceIn(yCenter - channelHeight/2, yCenter + channelHeight/2))
                }
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 1.5f)
            )

            // Draw channel label
            // Note: In Compose Canvas, text drawing is more complex
            // For simplicity, we skip labels here - they could be added as Text composables
        }
    }
}
