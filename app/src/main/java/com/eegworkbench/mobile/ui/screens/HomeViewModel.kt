package com.eegworkbench.mobile.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eegworkbench.mobile.data.repository.EEGRepository
import com.eegworkbench.mobile.domain.model.ConnectionState
import com.eegworkbench.mobile.domain.model.LSLStreamInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: EEGRepository
) : ViewModel() {

    val connectionState = repository.connectionState
    val discoveredStreams = repository.discoveredStreams

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    fun discoverStreams() {
        viewModelScope.launch {
            _isSearching.value = true
            try {
                repository.discoverStreams()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun connect(stream: LSLStreamInfo) {
        repository.connect(stream)
    }
}
