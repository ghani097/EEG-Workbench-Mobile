package com.eegworkbench.mobile.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eegworkbench.mobile.data.repository.EEGRepository
import com.eegworkbench.mobile.domain.model.EEGValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ValidationViewModel @Inject constructor(
    private val repository: EEGRepository
) : ViewModel() {

    private val _validationResult = MutableStateFlow<EEGValidationResult?>(null)
    val validationResult: StateFlow<EEGValidationResult?> = _validationResult.asStateFlow()

    private val _isValidating = MutableStateFlow(false)
    val isValidating: StateFlow<Boolean> = _isValidating.asStateFlow()

    fun validateEEG() {
        viewModelScope.launch {
            _isValidating.value = true
            _validationResult.value = null

            // Wait for data to accumulate
            delay(2000)

            val result = repository.validateEEG()
            _validationResult.value = result
            _isValidating.value = false
        }
    }
}
