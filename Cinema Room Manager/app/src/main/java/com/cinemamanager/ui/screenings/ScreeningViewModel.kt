package com.cinemamanager.ui.screenings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinemamanager.data.repository.ScreeningRepository
import com.cinemamanager.domain.model.Screening
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScreeningViewModel @Inject constructor(
    private val repository: ScreeningRepository
) : ViewModel() {

    private val _screenings = MutableStateFlow<List<Screening>>(emptyList())
    val screenings: StateFlow<List<Screening>> = _screenings.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllScreenings().catch { e ->
                _error.value = e.message ?: "Failed to load screenings"
            }.collect { _screenings.value = it }
        }
    }

    fun deleteScreening(screening: Screening) {
        viewModelScope.launch {
            try {
                repository.deleteScreening(screening)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete screening"
            }
        }
    }

    fun clearError() { _error.value = null }
}
