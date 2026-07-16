package com.sleeppet.domain.overlay

sealed interface OverlayUiState {
    data object Hidden : OverlayUiState
    data object Expanded : OverlayUiState
    data object Minimized : OverlayUiState
}
