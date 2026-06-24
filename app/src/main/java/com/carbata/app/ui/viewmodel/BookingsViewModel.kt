package com.carbata.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carbata.app.data.local.entity.*
import com.carbata.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class BookingsUiState(
    val bookings: List<BookingEntity> = emptyList(),
    val selectedBooking: BookingEntity? = null,
    val availableVehicles: List<VehicleEntity> = emptyList(),
    val availableDrivers: List<DriverEntity> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "All",
    val isLoading: Boolean = true,
    val error: String? = null,
    val saveSuccess: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class BookingsViewModel @Inject constructor(
    private val bookingRepo: BookingRepository,
    private val vehicleRepo: VehicleRepository,
    private val driverRepo: DriverRepository,
    private val customerRepo: CustomerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingsUiState())
    val uiState: StateFlow<BookingsUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _statusFilter = MutableStateFlow("All")

    init {
        viewModelScope.launch {
            combine(_searchQuery, _statusFilter) { query, filter -> query to filter }
                .debounce(300)
                .flatMapLatest { (query, filter) ->
                    when {
                        query.isNotBlank() -> bookingRepo.searchBookings(query)
                        filter != "All" -> bookingRepo.getBookingsByStatus(filter)
                        else -> bookingRepo.getAllBookings()
                    }
                }
                .collect { bookings ->
                    _uiState.update { it.copy(bookings = bookings, isLoading = false) }
                }
        }
        loadAssignmentData()
    }

    private fun loadAssignmentData() {
        viewModelScope.launch {
            launch {
                vehicleRepo.getAvailableVehicles().collect { vehicles ->
                    _uiState.update { it.copy(availableVehicles = vehicles) }
                }
            }
            launch {
                driverRepo.getAvailableDrivers().collect { drivers ->
                    _uiState.update { it.copy(availableDrivers = drivers) }
                }
            }
            launch {
                customerRepo.getAllCustomers().collect { customers ->
                    _uiState.update { it.copy(customers = customers) }
                }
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

    fun loadBooking(id: Long) {
        viewModelScope.launch {
            val booking = bookingRepo.getBookingById(id)
            _uiState.update { it.copy(selectedBooking = booking) }
        }
    }

    fun createBooking(
        customer: CustomerEntity,
        vehicle: VehicleEntity,
        driver: DriverEntity?,
        bookingType: String,
        pickupLocation: String,
        startDate: String,
        endDate: String,
        rentalDays: Int,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val totalAmount = vehicle.dailyRate * rentalDays
            val bookingNumber = "BK-${LocalDate.now().year}-${System.currentTimeMillis() % 10000}"
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

            val booking = BookingEntity(
                bookingNumber = bookingNumber,
                customerId = customer.id,
                customerName = customer.name,
                vehicleId = vehicle.id,
                vehicleNumber = vehicle.registrationNumber,
                vehicleModel = "${vehicle.make} ${vehicle.model}",
                driverId = driver?.id,
                driverName = driver?.name ?: "",
                bookingType = bookingType,
                status = "Created",
                pickupLocation = pickupLocation,
                startDate = startDate,
                endDate = endDate,
                rentalDays = rentalDays,
                dailyRate = vehicle.dailyRate,
                totalAmount = totalAmount,
                notes = notes,
                createdAt = today
            )
            bookingRepo.insertBooking(booking)
            vehicleRepo.updateStatus(vehicle.id, "Booked")
            driver?.let { driverRepo.updateStatus(it.id, "Assigned") }
            _uiState.update { it.copy(saveSuccess = true) }
        }
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch { bookingRepo.updateStatus(id, status) }
    }

    fun resetSaveSuccess() = _uiState.update { it.copy(saveSuccess = false) }
}
