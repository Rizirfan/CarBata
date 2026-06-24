package com.carbata.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carbata.app.data.local.entity.DriverEntity
import com.carbata.app.data.repository.DriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriversUiState(
    val drivers: List<DriverEntity> = emptyList(),
    val selectedDriver: DriverEntity? = null,
    val searchQuery: String = "",
    val statusFilter: String = "All",
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class DriversViewModel @Inject constructor(
    private val repository: DriverRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriversUiState())
    val uiState: StateFlow<DriversUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow("All")

    init {
        viewModelScope.launch {
            combine(_searchQuery, _statusFilter) { query, filter -> query to filter }
                .debounce(300)
                .flatMapLatest { (query, filter) ->
                    when {
                        query.isNotBlank() -> repository.searchDrivers(query)
                        filter != "All" -> repository.getDriversByStatus(filter)
                        else -> repository.getAllDrivers()
                    }
                }
                .catch { e -> _uiState.update { it.copy(error = e.message, isLoading = false) } }
                .collect { drivers ->
                    _uiState.update { it.copy(drivers = drivers, isLoading = false) }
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

    fun loadDriver(id: Long) {
        viewModelScope.launch {
            val driver = repository.getDriverById(id)
            _uiState.update { it.copy(selectedDriver = driver) }
        }
    }

    fun saveDriver(driver: DriverEntity) {
        viewModelScope.launch {
            if (driver.id == 0L) repository.insertDriver(driver)
            else repository.updateDriver(driver)
        }
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch { repository.updateStatus(id, status) }
    }

    fun deleteDriver(driver: DriverEntity) {
        viewModelScope.launch { repository.deleteDriver(driver) }
    }
}
