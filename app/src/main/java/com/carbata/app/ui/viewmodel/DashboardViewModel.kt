package com.carbata.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carbata.app.data.local.entity.BookingEntity
import com.carbata.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DashboardStats(
    val totalVehicles: Int = 0,
    val availableVehicles: Int = 0,
    val activeTrips: Int = 0,
    val totalDrivers: Int = 0,
    val availableDrivers: Int = 0,
    val totalCustomers: Int = 0,
    val monthlyRevenue: Double = 0.0,
    val totalRevenue: Double = 0.0,
    val recentBookings: List<BookingEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val vehicleRepo: VehicleRepository,
    private val driverRepo: DriverRepository,
    private val bookingRepo: BookingRepository,
    private val customerRepo: CustomerRepository
) : ViewModel() {

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats.asStateFlow()

    init {
        loadStats()
        observeRecentBookings()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
            _stats.update {
                it.copy(
                    totalVehicles = vehicleRepo.getTotalCount(),
                    availableVehicles = vehicleRepo.getCountByStatus("Available"),
                    activeTrips = bookingRepo.getActiveCount(),
                    totalDrivers = driverRepo.getTotalCount(),
                    totalCustomers = customerRepo.getTotalCount(),
                    monthlyRevenue = bookingRepo.getMonthlyRevenue(currentMonth),
                    totalRevenue = bookingRepo.getTotalRevenue(),
                    isLoading = false
                )
            }
        }
    }

    private fun observeRecentBookings() {
        viewModelScope.launch {
            bookingRepo.getRecentBookings(8).collect { bookings ->
                _stats.update { it.copy(recentBookings = bookings) }
            }
        }
    }

    fun refresh() {
        _stats.update { it.copy(isLoading = true) }
        loadStats()
    }
}
