package com.example.animefans.presentation.home

import com.example.animefans.domain.model.HomeSection

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val sections: List<HomeSection>) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message: String) : HomeUiState
}

sealed interface HomeEvent {
    data class NavigateToDetails(val animeId: Int) : HomeEvent
    data class ShowSnackbar(val message: String) : HomeEvent
}
