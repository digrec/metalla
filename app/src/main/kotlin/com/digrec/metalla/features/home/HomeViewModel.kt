package com.digrec.metalla.features.home

import androidx.lifecycle.ViewModel
import com.digrec.metalla.core.domain.DispatcherProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Created by Dejan Igrec */
class HomeViewModel(
    @Suppress("UnusedPrivateProperty") private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onAction(@Suppress("UnusedParameter") action: HomeUiAction) = Unit
}
