package com.carbata.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carbata.app.data.local.entity.VehicleEntity
import com.carbata.app.data.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FleetUiState(
    val vehicles: List<VehicleEntity> = emptyList(),
    val selectedVehicle: VehicleEntity? = null,
    val searchQuery: String = "",
    val statusFilter: String = "All",
    val isLoading: Boolean = true,
    val error: String? = null,
    val showDeleteDialog: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class FleetViewModel @Inject constructor(
    private val repository: VehicleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FleetUiState())
    val uiState: StateFlow<FleetUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow("All")

    init {
        viewModelScope.launch {
            combine(_searchQuery, _statusFilter) { query, filter -> query to filter }
                .debounce(300)
                .flatMapLatest { (query, filter) ->
                    when {
                        query.isNotBlank() -> repository.searchVehicles(query)
                        filter != "All" -> repository.getVehiclesByStatus(filter)
                        else -> repository.getAllVehicles()
                    }
                }
                .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
                .collect { vehicles ->
                    _uiState.update { it.copy(vehicles = vehicles, isLoading = false) }
                }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setStatusFilter(status: String) {
        _statusFilter.value = status
        _uiState.update { it.copy(statusFilter = status) }
    }

    fun loadVehicle(id: Long) {
        viewModelScope.launch {
            val vehicle = repository.getVehicleById(id)
            _uiState.update { it.copy(selectedVehicle = vehicle) }
        }
    }

    fun saveVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            if (vehicle.id == 0L) repository.insertVehicle(vehicle)
            else repository.updateVehicle(vehicle)
        }
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch { repository.updateStatus(id, status) }
    }

    fun confirmDelete(vehicle: VehicleEntity) {
        _uiState.update { it.copy(selectedVehicle = vehicle, showDeleteDialog = true) }
    }

    fun deleteVehicle() {
        viewModelScope.launch {
            _uiState.value.selectedVehicle?.let { repository.deleteVehicle(it) }
            _uiState.update { it.copy(showDeleteDialog = false, selectedVehicle = null) }
        }
    }

    fun dismissDelete() = _uiState.update { it.copy(showDeleteDialog = false, selectedVehicle = null) }
}
