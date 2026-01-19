package com.eegworkbench.mobile.data.repository

import com.eegworkbench.mobile.data.lsl.LSLClient
import com.eegworkbench.mobile.data.processing.EEGValidator
import com.eegworkbench.mobile.data.processing.SignalProcessor
import com.eegworkbench.mobile.domain.model.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for EEG data operations.
 * Coordinates between LSL client, signal processing, and UI.
 */
@Singleton
class EEGRepository @Inject constructor(
    private val lslClient: LSLClient,
    private val signalProcessor: SignalProcessor,
    private val eegValidator: EEGValidator
) {
    // Connection state
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    // Processed data flows
    private val _bandPowers = MutableStateFlow(BandPowers())
    val bandPowers: StateFlow<BandPowers> = _bandPowers.asStateFlow()

    private val _channelBandPowers = MutableStateFlow<Array<BandPowers>>(emptyArray())
    val channelBandPowers: StateFlow<Array<BandPowers>> = _channelBandPowers.asStateFlow()

    private val _cognitiveMetrics = MutableStateFlow(CognitiveMetrics())
    val cognitiveMetrics: StateFlow<CognitiveMetrics> = _cognitiveMetrics.asStateFlow()

    private val _validationResult = MutableStateFlow<EEGValidationResult?>(null)
    val validationResult: StateFlow<EEGValidationResult?> = _validationResult.asStateFlow()

    // Raw data buffer for visualization
    private val _signalBuffer = MutableStateFlow<Array<FloatArray>>(emptyArray())
    val signalBuffer: StateFlow<Array<FloatArray>> = _signalBuffer.asStateFlow()

    // Stream info
    val discoveredStreams = lslClient.discoveredStreams
    val isConnected = lslClient.isConnected

    // Data flow from LSL
    val dataFlow = lslClient.dataFlow

    // Current stream info
    private var currentStreamInfo: LSLStreamInfo? = null
    private val dataBuffer = mutableListOf<EEGDataChunk>()
    private val maxBufferSeconds = 10.0

    /**
     * Discover available LSL streams.
     */
    suspend fun discoverStreams(): List<LSLStreamInfo> {
        _connectionState.value = ConnectionState.Searching
        val streams = lslClient.discoverStreams()
        _connectionState.value = ConnectionState.Disconnected
        return streams
    }

    /**
     * Connect to an LSL stream.
     */
    fun connect(streamInfo: LSLStreamInfo) {
        _connectionState.value = ConnectionState.Connecting
        currentStreamInfo = streamInfo
        dataBuffer.clear()

        lslClient.connect(streamInfo)

        _connectionState.value = ConnectionState.Connected(streamInfo)
    }

    /**
     * Disconnect from the current stream.
     */
    fun disconnect() {
        lslClient.disconnect()
        currentStreamInfo = null
        dataBuffer.clear()
        _connectionState.value = ConnectionState.Disconnected
        _validationResult.value = null
    }

    /**
     * Process incoming EEG data chunk.
     */
    fun processData(chunk: EEGDataChunk) {
        val streamInfo = currentStreamInfo ?: return

        // Add to buffer
        dataBuffer.add(chunk)

        // Trim buffer to max size
        val maxSamples = (maxBufferSeconds * streamInfo.sampleRate).toInt()
        while (getTotalSamples() > maxSamples && dataBuffer.isNotEmpty()) {
            dataBuffer.removeAt(0)
        }

        // Get last 4 seconds for processing
        val processingWindow = getLastNSeconds(4.0, streamInfo.sampleRate)
        if (processingWindow.isEmpty() || processingWindow[0].isEmpty()) return

        // Update signal buffer for visualization
        _signalBuffer.value = processingWindow

        // Compute band powers
        val avgBandPowers = signalProcessor.computeAverageBandPowers(processingWindow, streamInfo.sampleRate)
        _bandPowers.value = avgBandPowers

        // Compute per-channel band powers for topoplot
        val channelPowers = signalProcessor.computeChannelBandPowers(processingWindow, streamInfo.sampleRate)
        _channelBandPowers.value = channelPowers

        // Compute cognitive metrics
        val metrics = signalProcessor.computeCognitiveMetrics(avgBandPowers)
        _cognitiveMetrics.value = metrics
    }

    /**
     * Validate current EEG data.
     */
    fun validateEEG(): EEGValidationResult? {
        val streamInfo = currentStreamInfo ?: return null
        val data = getLastNSeconds(5.0, streamInfo.sampleRate)

        if (data.isEmpty() || data[0].isEmpty()) return null

        val result = eegValidator.validate(data, streamInfo.sampleRate)
        _validationResult.value = result
        return result
    }

    private fun getTotalSamples(): Int {
        return dataBuffer.sumOf { it.sampleCount }
    }

    private fun getLastNSeconds(seconds: Double, sampleRate: Double): Array<FloatArray> {
        if (dataBuffer.isEmpty()) return emptyArray()

        val samplesNeeded = (seconds * sampleRate).toInt()
        val channelCount = dataBuffer.first().channelCount

        // Collect samples from buffer (newest first)
        val samples = Array(channelCount) { mutableListOf<Float>() }

        for (chunk in dataBuffer.reversed()) {
            for (ch in 0 until channelCount) {
                for (s in chunk.data[ch].reversed()) {
                    if (samples[ch].size < samplesNeeded) {
                        samples[ch].add(0, s)
                    }
                }
            }
            if (samples[0].size >= samplesNeeded) break
        }

        return Array(channelCount) { ch ->
            samples[ch].toFloatArray()
        }
    }
}
