package com.digrec.metalla.features.settings

import androidx.lifecycle.ViewModel
import com.digrec.metalla.BuildConfig
import com.digrec.metalla.core.domain.DispatcherProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Created by Dejan Igrec */
class SettingsViewModel(
    @Suppress("UnusedPrivateProperty") private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            SettingsUiState(
                appVersion = "v${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}",
            ),
        )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onAction(@Suppress("UnusedParameter") action: SettingsUiAction) = Unit
}
