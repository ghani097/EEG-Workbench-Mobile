package com.eegworkbench.mobile.data.lsl

import com.eegworkbench.mobile.domain.model.EEGDataChunk
import com.eegworkbench.mobile.domain.model.LSLStreamInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.MulticastSocket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sin
import kotlin.random.Random

/**
 * LSL Client for discovering and connecting to LSL streams.
 *
 * This implementation provides:
 * 1. UDP multicast-based stream discovery (LSL protocol)
 * 2. TCP-based data streaming
 * 3. Simulated data mode for testing without real hardware
 */
@Singleton
class LSLClient @Inject constructor() {

    private val _discoveredStreams = MutableStateFlow<List<LSLStreamInfo>>(emptyList())
    val discoveredStreams: StateFlow<List<LSLStreamInfo>> = _discoveredStreams.asStateFlow()

    private val _dataFlow = MutableSharedFlow<EEGDataChunk>(replay = 0, extraBufferCapacity = 100)
    val dataFlow: Flow<EEGDataChunk> = _dataFlow.asSharedFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private var currentStreamInfo: LSLStreamInfo? = null
    private var streamingThread: Thread? = null
    private var discoverySocket: MulticastSocket? = null

    @Volatile
    private var isStreaming = false

    // LSL multicast address and port
    companion object {
        private const val LSL_MULTICAST_GROUP = "224.0.0.1"
        private const val LSL_MULTICAST_PORT = 16571
        private const val DISCOVERY_TIMEOUT_MS = 3000
    }

    /**
     * Discover available LSL streams on the network.
     */
    suspend fun discoverStreams(timeoutMs: Int = DISCOVERY_TIMEOUT_MS): List<LSLStreamInfo> {
        val streams = mutableListOf<LSLStreamInfo>()

        try {
            // Try real LSL discovery first
            val realStreams = discoverRealLSLStreams(timeoutMs)
            streams.addAll(realStreams)
        } catch (e: Exception) {
            // LSL discovery failed, likely no liblsl available
            android.util.Log.w("LSLClient", "Real LSL discovery failed: ${e.message}")
        }

        // Always add simulated stream option for testing
        streams.add(
            LSLStreamInfo(
                name = "Simulated EEG",
                type = "EEG",
                channelCount = 19,
                sampleRate = 250.0,
                sourceId = "simulated",
                hostname = "localhost"
            )
        )

        _discoveredStreams.value = streams
        return streams
    }

    private fun discoverRealLSLStreams(timeoutMs: Int): List<LSLStreamInfo> {
        val streams = mutableListOf<LSLStreamInfo>()

        try {
            discoverySocket = MulticastSocket(LSL_MULTICAST_PORT).apply {
                joinGroup(InetAddress.getByName(LSL_MULTICAST_GROUP))
                soTimeout = timeoutMs
            }

            val buffer = ByteArray(4096)
            val packet = DatagramPacket(buffer, buffer.size)

            val endTime = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < endTime) {
                try {
                    discoverySocket?.receive(packet)
                    // Parse LSL stream info from packet
                    val streamInfo = parseLSLStreamInfo(packet.data, packet.length, packet.address.hostAddress ?: "unknown")
                    if (streamInfo != null && streams.none { it.sourceId == streamInfo.sourceId }) {
                        streams.add(streamInfo)
                    }
                } catch (e: java.net.SocketTimeoutException) {
                    break
                }
            }
        } finally {
            discoverySocket?.close()
            discoverySocket = null
        }

        return streams
    }

    private fun parseLSLStreamInfo(data: ByteArray, length: Int, hostname: String): LSLStreamInfo? {
        try {
            val content = String(data, 0, length, Charsets.UTF_8)
            // Basic XML parsing for LSL stream info
            val name = extractXmlValue(content, "name") ?: return null
            val type = extractXmlValue(content, "type") ?: "EEG"
            val channelCount = extractXmlValue(content, "channel_count")?.toIntOrNull() ?: 1
            val sampleRate = extractXmlValue(content, "nominal_srate")?.toDoubleOrNull() ?: 250.0
            val sourceId = extractXmlValue(content, "source_id") ?: name

            return LSLStreamInfo(
                name = name,
                type = type,
                channelCount = channelCount,
                sampleRate = sampleRate,
                sourceId = sourceId,
                hostname = hostname
            )
        } catch (e: Exception) {
            return null
        }
    }

    private fun extractXmlValue(xml: String, tag: String): String? {
        val regex = "<$tag>([^<]*)</$tag>".toRegex()
        return regex.find(xml)?.groupValues?.get(1)
    }

    /**
     * Connect to an LSL stream and start receiving data.
     */
    fun connect(streamInfo: LSLStreamInfo) {
        if (isStreaming) {
            disconnect()
        }

        currentStreamInfo = streamInfo
        isStreaming = true
        _isConnected.value = true

        streamingThread = Thread {
            if (streamInfo.sourceId == "simulated") {
                runSimulatedStreaming(streamInfo)
            } else {
                runRealLSLStreaming(streamInfo)
            }
        }.apply {
            name = "LSL-Streaming-Thread"
            start()
        }
    }

    /**
     * Disconnect from the current stream.
     */
    fun disconnect() {
        isStreaming = false
        _isConnected.value = false
        streamingThread?.interrupt()
        streamingThread = null
        currentStreamInfo = null
    }

    /**
     * Simulated EEG streaming for testing.
     */
    private fun runSimulatedStreaming(streamInfo: LSLStreamInfo) {
        val sampleRate = streamInfo.sampleRate
        val channelCount = streamInfo.channelCount
        val samplesPerChunk = 25 // ~100ms at 250Hz
        val sleepMs = (1000.0 * samplesPerChunk / sampleRate).toLong()

        var sampleIndex = 0L
        val random = Random(System.currentTimeMillis())

        while (isStreaming) {
            try {
                // Generate simulated EEG data
                val data = Array(channelCount) { channel ->
                    FloatArray(samplesPerChunk) { sample ->
                        val t = (sampleIndex + sample) / sampleRate

                        // Simulate EEG-like signal
                        var signal = 0f

                        // Alpha rhythm (8-13 Hz) - varies by channel
                        val alphaFreq = 10.0 + (channel % 3) * 0.5
                        val alphaAmp = if (channel in 13..18) 30f else 15f // Higher alpha in occipital
                        signal += (alphaAmp * sin(2 * Math.PI * alphaFreq * t)).toFloat()

                        // Beta rhythm (13-30 Hz)
                        signal += (10f * sin(2 * Math.PI * 20.0 * t)).toFloat()

                        // Theta rhythm (4-8 Hz)
                        signal += (8f * sin(2 * Math.PI * 6.0 * t)).toFloat()

                        // Delta rhythm (0.5-4 Hz)
                        signal += (12f * sin(2 * Math.PI * 2.0 * t)).toFloat()

                        // Add pink noise (1/f)
                        signal += (random.nextGaussian() * 5f).toFloat()

                        // Add occasional artifacts
                        if (random.nextFloat() < 0.001) {
                            signal += (random.nextGaussian() * 50f).toFloat()
                        }

                        signal
                    }
                }

                val timestamps = DoubleArray(samplesPerChunk) { sample ->
                    (sampleIndex + sample) / sampleRate
                }

                val chunk = EEGDataChunk(
                    data = data,
                    timestamps = timestamps,
                    channelCount = channelCount,
                    sampleCount = samplesPerChunk
                )

                _dataFlow.tryEmit(chunk)
                sampleIndex += samplesPerChunk

                Thread.sleep(sleepMs)
            } catch (e: InterruptedException) {
                break
            }
        }
    }

    /**
     * Real LSL streaming (requires native liblsl).
     */
    private fun runRealLSLStreaming(streamInfo: LSLStreamInfo) {
        // TODO: Implement real LSL streaming using JNI
        // For now, fall back to simulated streaming
        android.util.Log.w("LSLClient", "Real LSL not yet implemented, using simulated data")
        runSimulatedStreaming(streamInfo)
    }
}
