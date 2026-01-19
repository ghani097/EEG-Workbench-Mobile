package com.eegworkbench.mobile.domain.model

/**
 * Represents an LSL stream available on the network.
 */
data class LSLStreamInfo(
    val name: String,
    val type: String,
    val channelCount: Int,
    val sampleRate: Double,
    val sourceId: String,
    val hostname: String
)

/**
 * Represents a chunk of EEG data.
 */
data class EEGDataChunk(
    val data: Array<FloatArray>,  // [channels][samples]
    val timestamps: DoubleArray,
    val channelCount: Int,
    val sampleCount: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as EEGDataChunk
        return data.contentDeepEquals(other.data) && timestamps.contentEquals(other.timestamps)
    }

    override fun hashCode(): Int {
        var result = data.contentDeepHashCode()
        result = 31 * result + timestamps.contentHashCode()
        return result
    }
}

/**
 * Represents frequency band power values.
 */
data class BandPowers(
    val delta: Float = 0f,   // 0.5-4 Hz
    val theta: Float = 0f,   // 4-8 Hz
    val alpha: Float = 0f,   // 8-13 Hz
    val beta: Float = 0f,    // 13-30 Hz
    val gamma: Float = 0f    // 30-50 Hz
)

/**
 * Represents cognitive metrics computed from EEG.
 */
data class CognitiveMetrics(
    val engagement: Float = 0f,
    val focus: Float = 0f,
    val relaxation: Float = 0f,
    val stress: Float = 0f
)

/**
 * EEG validation result.
 */
data class EEGValidationResult(
    val overallScore: Float,
    val isLikelyEEG: Boolean,
    val amplitudeScore: Float,
    val frequencyScore: Float,
    val spectralSlopeScore: Float,
    val correlationScore: Float,
    val dynamicsScore: Float,
    val warnings: List<String>
)

/**
 * Connection state for LSL streams.
 */
sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Searching : ConnectionState()
    object Connecting : ConnectionState()
    data class Connected(val streamInfo: LSLStreamInfo) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

/**
 * Standard 10-20 electrode names.
 */
object StandardChannels {
    val STANDARD_10_20 = listOf(
        "Fp1", "Fp2", "F7", "F3", "Fz", "F4", "F8",
        "T7", "C3", "Cz", "C4", "T8",
        "P7", "P3", "Pz", "P4", "P8",
        "O1", "O2"
    )

    val CHANNEL_COLORS = mapOf(
        "Fp1" to 0xFFE57373.toInt(),
        "Fp2" to 0xFFE57373.toInt(),
        "F7" to 0xFFFFB74D.toInt(),
        "F3" to 0xFFFFB74D.toInt(),
        "Fz" to 0xFFFFB74D.toInt(),
        "F4" to 0xFFFFB74D.toInt(),
        "F8" to 0xFFFFB74D.toInt(),
        "T7" to 0xFF81C784.toInt(),
        "C3" to 0xFF81C784.toInt(),
        "Cz" to 0xFF81C784.toInt(),
        "C4" to 0xFF81C784.toInt(),
        "T8" to 0xFF81C784.toInt(),
        "P7" to 0xFF64B5F6.toInt(),
        "P3" to 0xFF64B5F6.toInt(),
        "Pz" to 0xFF64B5F6.toInt(),
        "P4" to 0xFF64B5F6.toInt(),
        "P8" to 0xFF64B5F6.toInt(),
        "O1" to 0xFFBA68C8.toInt(),
        "O2" to 0xFFBA68C8.toInt()
    )
}
