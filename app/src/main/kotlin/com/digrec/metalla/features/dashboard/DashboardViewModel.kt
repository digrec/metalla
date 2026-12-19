package com.digrec.metalla.features.dashboard

import androidx.lifecycle.ViewModel
import com.digrec.metalla.core.domain.DispatcherProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Created by Dejan Igrec */
class DashboardViewModel(
    @Suppress("UnusedPrivateProperty") private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun onAction(@Suppress("UnusedParameter") action: DashboardUiAction) = Unit
}
