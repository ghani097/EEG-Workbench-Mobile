package com.eegworkbench.mobile.data.processing

import com.eegworkbench.mobile.domain.model.BandPowers
import com.eegworkbench.mobile.domain.model.CognitiveMetrics
import com.eegworkbench.mobile.domain.model.EEGValidationResult
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/**
 * Signal processing for EEG data.
 * Handles filtering, FFT analysis, band power computation, and metrics.
 */
@Singleton
class SignalProcessor @Inject constructor() {

    // Frequency band definitions (Hz)
    companion object {
        val DELTA_BAND = 0.5f to 4f
        val THETA_BAND = 4f to 8f
        val ALPHA_BAND = 8f to 13f
        val BETA_BAND = 13f to 30f
        val GAMMA_BAND = 30f to 50f
    }

    /**
     * Compute Power Spectral Density using FFT.
     */
    fun computePSD(signal: FloatArray, sampleRate: Double): Pair<FloatArray, FloatArray> {
        val n = signal.size
        if (n == 0) return Pair(floatArrayOf(), floatArrayOf())

        // Remove DC component
        val mean = signal.average().toFloat()
        val centered = FloatArray(n) { signal[it] - mean }

        // Apply Hamming window
        val windowed = FloatArray(n) { i ->
            val window = (0.54 - 0.46 * cos(2.0 * PI * i / (n - 1))).toFloat()
            centered[i] * window
        }

        // Compute FFT (simple DFT for mobile - optimize later with FFT library)
        val fftSize = n / 2 + 1
        val psd = FloatArray(fftSize)
        val freqs = FloatArray(fftSize) { it * sampleRate.toFloat() / n }

        for (k in 0 until fftSize) {
            var realSum = 0.0
            var imagSum = 0.0
            for (i in 0 until n) {
                val angle = 2.0 * PI * k * i / n
                realSum += windowed[i] * cos(angle)
                imagSum -= windowed[i] * sin(angle)
            }
            psd[k] = ((realSum * realSum + imagSum * imagSum) / n).toFloat()
        }

        // Correct for one-sided spectrum
        for (i in 1 until fftSize - 1) {
            psd[i] *= 2f
        }

        return Pair(freqs, psd)
    }

    /**
     * Compute band powers for a single channel.
     */
    fun computeBandPowers(signal: FloatArray, sampleRate: Double): BandPowers {
        val (freqs, psd) = computePSD(signal, sampleRate)
        if (freqs.isEmpty()) return BandPowers()

        fun bandPower(band: Pair<Float, Float>): Float {
            var sum = 0f
            var count = 0
            for (i in freqs.indices) {
                if (freqs[i] >= band.first && freqs[i] <= band.second) {
                    sum += psd[i]
                    count++
                }
            }
            return if (count > 0) sum / count else 0f
        }

        return BandPowers(
            delta = bandPower(DELTA_BAND),
            theta = bandPower(THETA_BAND),
            alpha = bandPower(ALPHA_BAND),
            beta = bandPower(BETA_BAND),
            gamma = bandPower(GAMMA_BAND)
        )
    }

    /**
     * Compute band powers averaged across all channels.
     */
    fun computeAverageBandPowers(data: Array<FloatArray>, sampleRate: Double): BandPowers {
        if (data.isEmpty()) return BandPowers()

        var totalDelta = 0f
        var totalTheta = 0f
        var totalAlpha = 0f
        var totalBeta = 0f
        var totalGamma = 0f

        for (channel in data) {
            val powers = computeBandPowers(channel, sampleRate)
            totalDelta += powers.delta
            totalTheta += powers.theta
            totalAlpha += powers.alpha
            totalBeta += powers.beta
            totalGamma += powers.gamma
        }

        val n = data.size.toFloat()
        return BandPowers(
            delta = totalDelta / n,
            theta = totalTheta / n,
            alpha = totalAlpha / n,
            beta = totalBeta / n,
            gamma = totalGamma / n
        )
    }

    /**
     * Compute per-channel band powers for topographic display.
     */
    fun computeChannelBandPowers(data: Array<FloatArray>, sampleRate: Double): Array<BandPowers> {
        return Array(data.size) { ch ->
            computeBandPowers(data[ch], sampleRate)
        }
    }

    /**
     * Compute cognitive metrics from band powers.
     */
    fun computeCognitiveMetrics(bandPowers: BandPowers): CognitiveMetrics {
        val totalPower = bandPowers.delta + bandPowers.theta + bandPowers.alpha +
                bandPowers.beta + bandPowers.gamma + 1e-10f

        // Engagement: Beta / (Alpha + Theta)
        val engagement = (bandPowers.beta / (bandPowers.alpha + bandPowers.theta + 1e-10f))
            .coerceIn(0f, 1f)

        // Focus: Beta / Theta
        val focus = (bandPowers.beta / (bandPowers.theta + 1e-10f) / 3f)
            .coerceIn(0f, 1f)

        // Relaxation: Alpha / (Beta + Gamma)
        val relaxation = (bandPowers.alpha / (bandPowers.beta + bandPowers.gamma + 1e-10f))
            .coerceIn(0f, 1f)

        // Stress: Beta + Gamma relative to total
        val stress = ((bandPowers.beta + bandPowers.gamma) / totalPower)
            .coerceIn(0f, 1f)

        return CognitiveMetrics(
            engagement = engagement,
            focus = focus,
            relaxation = relaxation,
            stress = stress
        )
    }

    /**
     * Apply bandpass filter to signal.
     */
    fun bandpassFilter(
        signal: FloatArray,
        sampleRate: Double,
        lowFreq: Float = 1f,
        highFreq: Float = 50f
    ): FloatArray {
        // Simple FIR bandpass filter
        val filterOrder = 65
        val coefficients = designBandpassFilter(filterOrder, sampleRate, lowFreq, highFreq)
        return convolve(signal, coefficients)
    }

    private fun designBandpassFilter(
        order: Int,
        sampleRate: Double,
        lowFreq: Float,
        highFreq: Float
    ): FloatArray {
        val coefficients = FloatArray(order)
        val nyquist = sampleRate / 2.0
        val low = lowFreq / nyquist
        val high = highFreq / nyquist
        val middle = order / 2

        for (i in 0 until order) {
            val n = i - middle
            if (n == 0) {
                coefficients[i] = (2 * (high - low)).toFloat()
            } else {
                val highpass = sin(PI * high * n) / (PI * n)
                val lowpass = sin(PI * low * n) / (PI * n)
                coefficients[i] = (2 * (highpass - lowpass)).toFloat()
            }
            // Apply Hamming window
            val window = 0.54 - 0.46 * cos(2.0 * PI * i / (order - 1))
            coefficients[i] *= window.toFloat()
        }

        return coefficients
    }

    private fun convolve(signal: FloatArray, kernel: FloatArray): FloatArray {
        val result = FloatArray(signal.size)
        val kHalf = kernel.size / 2

        for (i in signal.indices) {
            var sum = 0f
            for (j in kernel.indices) {
                val signalIdx = i - kHalf + j
                if (signalIdx in signal.indices) {
                    sum += signal[signalIdx] * kernel[j]
                }
            }
            result[i] = sum
        }

        return result
    }
}
