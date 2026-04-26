package com.example.animefans.presentation.details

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
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class DetailsViewModel(
    @InjectedParam private val animeId: Int,
    private val repository: AnimeCatalogRepository,
    private val stringResolver: AppStringResolver
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<DetailsEvent>()
    val events: SharedFlow<DetailsEvent> = _events.asSharedFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            _uiState.value = DetailsUiState.Loading
            when (val result = repository.getAnimeDetails(animeId)) {
                is Resource.Success -> _uiState.value = DetailsUiState.Success(result.data)
                is Resource.Error -> _uiState.value = DetailsUiState.Error(result.message)
                Resource.Loading -> _uiState.value = DetailsUiState.Loading
            }
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _events.emit(DetailsEvent.NavigateBack)
        }
    }

    fun onActionClicked(actionLabelResId: Int) {
        viewModelScope.launch {
            _events.emit(DetailsEvent.ShowSnackbar(stringResolver.actionNotImplemented(actionLabelResId)))
        }
    }
}
