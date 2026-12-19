package com.varanasi.traffic.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.varanasi.traffic.data.TrafficRepository
import com.varanasi.traffic.model.AlertCategory
import com.varanasi.traffic.model.TrafficAlert
import com.varanasi.traffic.model.VerificationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class TrafficUiState(
    val alerts: List<TrafficAlert> = emptyList(),
    val selectedAlert: TrafficAlert? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val activeCategory: AlertCategory? = null
)

class TrafficViewModel(
    private val repository: TrafficRepository = TrafficRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(TrafficUiState())
    val state: StateFlow<TrafficUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observePublicAlerts()
                .catch { e ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to load traffic alerts."
                    )
                }
                .collect { alerts ->
                    _state.value = _state.value.copy(
                        alerts = alerts,
                        isLoading = false,
                        errorMessage = null
                    )
                }
        }
    }

    fun selectAlert(alert: TrafficAlert?) {
        _state.value = _state.value.copy(selectedAlert = alert)
    }

    fun setSearch(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun setCategoryFilter(category: AlertCategory?) {
        _state.value = _state.value.copy(activeCategory = category)
    }

    fun verifyAlert(alertId: String) {
        viewModelScope.launch {
            repository.updateVerification(alertId, VerificationStatus.VERIFIED)
        }
    }

    fun deleteAlert(alertId: String) {
        viewModelScope.launch {
            repository.deleteAlert(alertId)
        }
    }

    fun toggleTopic(category: AlertCategory, enabled: Boolean) {
        viewModelScope.launch {
            repository.setTopicSubscription(category, enabled)
        }
    }
}
