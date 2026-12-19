package com.aistra.hail.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    var isAuthenticated by mutableStateOf(false)
    var isPromptShowing by mutableStateOf(false)
    var biometricUnavailableVisible by mutableStateOf(false)
    var ownerRemoveDialogVisible by mutableStateOf(false)

    fun ownerRemoveDialog() {
        ownerRemoveDialogVisible = true
    }
}
