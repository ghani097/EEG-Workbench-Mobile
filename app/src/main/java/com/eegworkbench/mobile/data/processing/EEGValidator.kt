package com.eegworkbench.mobile.data.processing

import com.eegworkbench.mobile.domain.model.EEGValidationResult
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/**
 * Validates whether incoming data resembles real EEG signals.
 *
 * Checks multiple criteria:
 * - Amplitude range (typical EEG: -100 to +100 µV)
 * - Frequency content (dominant power in physiological bands)
 * - 1/f spectral slope (pink noise characteristic)
 * - Channel correlation (spatial patterns)
 * - Temporal dynamics (non-stationarity)
 */
@Singleton
class EEGValidator @Inject constructor(
    private val signalProcessor: SignalProcessor
) {

    /**
     * Validate if data resembles EEG.
     *
     * @param data Shape [channels][samples]
     * @param sampleRate Sample rate in Hz
     * @return ValidationResult with scores and details
     */
    fun validate(data: Array<FloatArray>, sampleRate: Double): EEGValidationResult {
        if (data.isEmpty() || data[0].isEmpty()) {
            return EEGValidationResult(
                overallScore = 0f,
                isLikelyEEG = false,
                amplitudeScore = 0f,
                frequencyScore = 0f,
                spectralSlopeScore = 0f,
                correlationScore = 0f,
                dynamicsScore = 0f,
                warnings = listOf("No data provided")
            )
        }

        val warnings = mutableListOf<String>()

        // 1. Amplitude check (25% weight)
        val (ampScore, ampWarning) = checkAmplitude(data)
        ampWarning?.let { warnings.add(it) }

        // 2. Frequency content check (25% weight)
        val (freqScore, freqWarning) = checkFrequencyContent(data, sampleRate)
        freqWarning?.let { warnings.add(it) }

        // 3. Spectral slope check (20% weight)
        val (slopeScore, slopeWarning) = checkSpectralSlope(data, sampleRate)
        slopeWarning?.let { warnings.add(it) }

        // 4. Channel correlation check (15% weight)
        val (corrScore, corrWarning) = checkChannelCorrelation(data)
        corrWarning?.let { warnings.add(it) }

        // 5. Temporal dynamics check (15% weight)
        val (dynScore, dynWarning) = checkTemporalDynamics(data)
        dynWarning?.let { warnings.add(it) }

        // Weighted average
        val overallScore = ampScore * 0.25f + freqScore * 0.25f +
                slopeScore * 0.20f + corrScore * 0.15f + dynScore * 0.15f

        return EEGValidationResult(
            overallScore = overallScore,
            isLikelyEEG = overallScore >= 70f,
            amplitudeScore = ampScore,
            frequencyScore = freqScore,
            spectralSlopeScore = slopeScore,
            correlationScore = corrScore,
            dynamicsScore = dynScore,
            warnings = warnings
        )
    }

    private fun checkAmplitude(data: Array<FloatArray>): Pair<Float, String?> {
        // Compute peak-to-peak amplitude per channel
        val amplitudes = data.map { channel ->
            val max = channel.maxOrNull() ?: 0f
            val min = channel.minOrNull() ?: 0f
            max - min
        }

        val meanAmp = amplitudes.average().toFloat()
        val maxVal = data.flatMap { it.toList() }.maxOrNull()?.let { abs(it) } ?: 0f

        var warning: String? = null
        val score: Float

        // Check if amplitude is in typical EEG range
        when {
            meanAmp > 500 -> {
                score = max(0f, 100f - meanAmp / 5f)
                warning = "Amplitude too large (${meanAmp.toInt()} µV) - may not be EEG"
            }
            meanAmp < 1 -> {
                score = max(0f, meanAmp * 50f)
                warning = "Amplitude very small - may be noise"
            }
            else -> {
                // Good range - score based on how typical (50 µV is ideal)
                score = 100f - abs(ln(meanAmp / 50f)) * 25f
            }
        }

        return Pair(score.coerceIn(0f, 100f), warning)
    }

    private fun checkFrequencyContent(data: Array<FloatArray>, sampleRate: Double): Pair<Float, String?> {
        // Use first channel or average
        val signal = if (data.size > 1) {
            FloatArray(data[0].size) { i ->
                data.sumOf { it[i].toDouble() }.toFloat() / data.size
            }
        } else {
            data[0]
        }

        val (freqs, psd) = signalProcessor.computePSD(signal, sampleRate)
        if (freqs.isEmpty()) return Pair(50f, "Could not compute frequency content")

        // Check power distribution
        var eegPower = 0f
        var eegCount = 0
        var highPower = 0f
        var highCount = 0

        for (i in freqs.indices) {
            when {
                freqs[i] in 0.5f..50f -> {
                    eegPower += psd[i]
                    eegCount++
                }
                freqs[i] > 50f -> {
                    highPower += psd[i]
                    highCount++
                }
            }
        }

        if (eegCount > 0) eegPower /= eegCount
        if (highCount > 0) highPower /= highCount

        var warning: String? = null
        val score: Float

        val ratio = if (highPower > 0) eegPower / highPower else 10f
        when {
            ratio > 10 -> {
                score = min(100f, 70f + ln(ratio).toFloat() * 10f)
            }
            ratio > 1 -> {
                score = 50f + ratio * 5f
            }
            else -> {
                score = max(0f, ratio * 50f)
                warning = "High frequency content dominates - may not be EEG"
            }
        }

        return Pair(score.coerceIn(0f, 100f), warning)
    }

    private fun checkSpectralSlope(data: Array<FloatArray>, sampleRate: Double): Pair<Float, String?> {
        // Use first channel or average
        val signal = if (data.size > 1) {
            FloatArray(data[0].size) { i ->
                data.sumOf { it[i].toDouble() }.toFloat() / data.size
            }
        } else {
            data[0]
        }

        val (freqs, psd) = signalProcessor.computePSD(signal, sampleRate)

        // Get frequencies between 1-40 Hz for slope fitting
        val logFreqs = mutableListOf<Float>()
        val logPsd = mutableListOf<Float>()

        for (i in freqs.indices) {
            if (freqs[i] >= 1f && freqs[i] <= 40f && psd[i] > 0) {
                logFreqs.add(ln(freqs[i]))
                logPsd.add(ln(psd[i]))
            }
        }

        if (logFreqs.size < 5) {
            return Pair(50f, "Insufficient data for spectral slope analysis")
        }

        // Linear regression to find slope
        val n = logFreqs.size
        val sumX = logFreqs.sum()
        val sumY = logPsd.sum()
        val sumXY = logFreqs.zip(logPsd).sumOf { (it.first * it.second).toDouble() }.toFloat()
        val sumX2 = logFreqs.sumOf { (it * it).toDouble() }.toFloat()

        val slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX)

        var warning: String? = null
        val score: Float

        // EEG typically has slope between -1 and -2
        when {
            slope in -2.5f..-0.5f -> {
                score = 100f - abs(slope + 1.5f) * 30f
            }
            slope > -0.5f && slope <= 0.5f -> {
                score = 30f + slope * 20f
                warning = "Spectral slope too flat - may be white noise"
            }
            slope < -2.5f -> {
                score = max(0f, 50f + (slope + 2.5f) * 20f)
                warning = "Spectral slope very steep - may be over-filtered"
            }
            else -> {
                score = max(0f, 30f - slope * 20f)
                warning = "Unusual spectral characteristics"
            }
        }

        return Pair(score.coerceIn(0f, 100f), warning)
    }

    private fun checkChannelCorrelation(data: Array<FloatArray>): Pair<Float, String?> {
        if (data.size < 2) {
            return Pair(70f, "Single channel - cannot assess spatial patterns")
        }

        // Compute correlation between all channel pairs
        val correlations = mutableListOf<Float>()

        for (i in data.indices) {
            for (j in i + 1 until data.size) {
                val corr = pearsonCorrelation(data[i], data[j])
                correlations.add(abs(corr))
            }
        }

        val meanCorr = correlations.average().toFloat()

        var warning: String? = null
        val score: Float

        when {
            meanCorr > 0.95f -> {
                score = max(0f, (1f - meanCorr) * 500f)
                warning = "Channels highly correlated - possible artifact"
            }
            meanCorr in 0.3f..0.8f -> {
                score = 100f - abs(meanCorr - 0.5f) * 50f
            }
            meanCorr < 0.1f -> {
                score = max(30f, meanCorr * 300f)
                warning = "Low channel correlation - unusual for scalp EEG"
            }
            else -> {
                score = 70f
            }
        }

        return Pair(score.coerceIn(0f, 100f), warning)
    }

    private fun checkTemporalDynamics(data: Array<FloatArray>): Pair<Float, String?> {
        // Use first channel or average
        val signal = if (data.size > 1) {
            FloatArray(data[0].size) { i ->
                data.sumOf { it[i].toDouble() }.toFloat() / data.size
            }
        } else {
            data[0]
        }

        // Split into segments and compare variance
        val nSegments = min(4, signal.size / 100)
        if (nSegments < 2) {
            return Pair(60f, "Insufficient data for stationarity analysis")
        }

        val segmentSize = signal.size / nSegments
        val segmentVars = (0 until nSegments).map { seg ->
            val start = seg * segmentSize
            val end = start + segmentSize
            val segment = signal.slice(start until end)
            val mean = segment.average()
            segment.sumOf { (it - mean).pow(2).toDouble() }.toFloat() / segment.size
        }

        val meanVar = segmentVars.average().toFloat()
        val varCoefficient = if (meanVar > 0) {
            sqrt(segmentVars.map { (it - meanVar).pow(2) }.average().toFloat()) / meanVar
        } else {
            0f
        }

        var warning: String? = null
        val score: Float

        when {
            varCoefficient < 0.01f -> {
                score = max(30f, varCoefficient * 3000f)
                warning = "Signal appears very stationary - may not be real EEG"
            }
            varCoefficient > 2f -> {
                score = max(50f, 100f - varCoefficient * 10f)
                warning = "High variability - may contain artifacts"
            }
            else -> {
                score = 80f + (varCoefficient - 0.1f) * 20f
            }
        }

        return Pair(score.coerceIn(0f, 100f), warning)
    }

    private fun pearsonCorrelation(x: FloatArray, y: FloatArray): Float {
        if (x.size != y.size || x.isEmpty()) return 0f

        val n = x.size
        val sumX = x.sum()
        val sumY = y.sum()
        val sumXY = x.zip(y.toTypedArray()).sumOf { (it.first * it.second).toDouble() }.toFloat()
        val sumX2 = x.sumOf { (it * it).toDouble() }.toFloat()
        val sumY2 = y.sumOf { (it * it).toDouble() }.toFloat()

        val numerator = n * sumXY - sumX * sumY
        val denominator = sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY))

        return if (denominator > 0) numerator / denominator else 0f
    }
}
