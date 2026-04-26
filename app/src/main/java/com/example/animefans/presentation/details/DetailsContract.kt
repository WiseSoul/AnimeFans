package com.example.animefans.presentation.details

import com.example.animefans.domain.model.AnimeDetails

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data class Success(val anime: AnimeDetails) : DetailsUiState
    data class Error(val message: String) : DetailsUiState
}

sealed interface DetailsEvent {
    data object NavigateBack : DetailsEvent
    data class ShowSnackbar(val message: String) : DetailsEvent
}
