package com.example.animefans.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animefans.domain.Resource
import com.example.animefans.domain.repository.AnimeCatalogRepository
import com.example.animefans.presentation.common.AppStringResolver
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val repository: AnimeCatalogRepository,
    private val stringResolver: AppStringResolver
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            when (val result = repository.getHomeSections()) {
                is Resource.Success -> {
                    _uiState.value = if (result.data.isEmpty()) {
                        HomeUiState.Empty
                    } else {
                        HomeUiState.Success(result.data)
                    }
                }

                is Resource.Error -> _uiState.value = HomeUiState.Error(result.message)
                Resource.Loading -> _uiState.value = HomeUiState.Loading
            }
        }
    }

    fun onAnimeClicked(id: Int) {
        viewModelScope.launch {
            _events.emit(HomeEvent.NavigateToDetails(id))
        }
    }

    fun onUnavailableFeatureClicked() {
        viewModelScope.launch {
            _events.emit(HomeEvent.ShowSnackbar(stringResolver.featureNotImplemented()))
        }
    }
}
