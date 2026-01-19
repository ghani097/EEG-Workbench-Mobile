package com.eegworkbench.mobile.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eegworkbench.mobile.data.repository.EEGRepository
import com.eegworkbench.mobile.domain.model.BandPowers
import com.eegworkbench.mobile.domain.model.CognitiveMetrics
import com.eegworkbench.mobile.domain.model.ConnectionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MonitorViewModel @Inject constructor(
    private val repository: EEGRepository
) : ViewModel() {

    val connectionState = repository.connectionState
    val bandPowers = repository.bandPowers
    val cognitiveMetrics = repository.cognitiveMetrics
    val signalBuffer = repository.signalBuffer

    private val _sampleRate = MutableStateFlow(250.0)
    val sampleRate: StateFlow<Double> = _sampleRate.asStateFlow()

    fun startDataCollection() {
        viewModelScope.launch {
            repository.dataFlow.collect { chunk ->
                repository.processData(chunk)

                // Update sample rate from connected stream
                val state = connectionState.value
                if (state is ConnectionState.Connected) {
                    _sampleRate.value = state.streamInfo.sampleRate
                }
            }
        }
    }

    fun disconnect() {
        repository.disconnect()
    }
}
