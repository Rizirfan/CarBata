package com.carbata.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.ui.components.BookingCard
import com.carbata.app.ui.components.StatusBadge
import com.carbata.app.ui.navigation.Screen
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.BookingsViewModel
import com.carbata.app.ui.viewmodel.FleetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: Long,
    navController: NavController,
    fleetVm: FleetViewModel = hiltViewModel(),
    bookingsVm: BookingsViewModel = hiltViewModel()
) {
    LaunchedEffect(vehicleId) { fleetVm.loadVehicle(vehicleId) }
    val state by fleetVm.uiState.collectAsStateWithLifecycle()
    val vehicle = state.selectedVehicle

    val vehicleBookingsFlow = remember(vehicleId) { bookingsVm.uiState }
    // Filter by vehicleId from the full list
    val allBookings by bookingsVm.uiState.collectAsStateWithLifecycle()
    val vehicleBookings = remember(allBookings.bookings, vehicleId) {
        allBookings.bookings.filter { it.vehicleId == vehicleId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle?.registrationNumber ?: "Vehicle", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CarBataBlue),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    vehicle?.let {
                        IconButton(onClick = { navController.navigate(Screen.EditVehicle.createRoute(it.id)) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                        }
                        IconButton(onClick = { fleetVm.confirmDelete(it) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                        }
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->

        if (vehicle == null) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CarBataBlue)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Hero card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (vehicle.category) {
                                        "Bike" -> Icons.Default.TwoWheeler
                                        "Van" -> Icons.Default.AirportShuttle
                                        "Luxury" -> Icons.Default.StarBorder
                                        else -> Icons.Default.DirectionsCar
                                    },
                                    contentDescription = null,
                                    tint = CarBataBlue,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            StatusBadge(status = vehicle.status)
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = vehicle.registrationNumber,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${vehicle.make} ${vehicle.model} ${vehicle.year}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF64748B)
                        )

                        Spacer(Modifier.height(20.dp))

                        // Stats row
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            VehicleDetailStat("Daily Rate", "₹${vehicle.dailyRate.toInt()}")
                            VehicleDetailStat("Total Trips", "${vehicle.totalTrips}")
                            VehicleDetailStat("Revenue", "₹${String.format("%,.0f", vehicle.totalRevenue)}")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Vehicle Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        DetailRow("Category", vehicle.category)
                        DetailRow("Color", vehicle.color)
                        DetailRow("Fuel Type", vehicle.fuelType)
                        DetailRow("Transmission", vehicle.transmission)
                        DetailRow("Seating Capacity", "${vehicle.seatingCapacity} seats")
                        if (vehicle.vinNumber.isNotBlank()) DetailRow("VIN", vehicle.vinNumber)
                    }
                }
            }

            item {
                // Status change
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Update Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        val statuses = listOf("Available", "Maintenance", "Retired")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            statuses.forEach { s ->
                                OutlinedButton(
                                    onClick = { fleetVm.updateStatus(vehicle.id, s) },
                                    enabled = vehicle.status != s
                                ) {
                                    Text(s, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            if (vehicleBookings.isNotEmpty()) {
                item {
                    Text("Booking History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                }
                items(vehicleBookings.take(5)) { booking ->
                    BookingCard(
                        booking = booking,
                        onClick = { navController.navigate(Screen.BookingDetail.createRoute(booking.id)) }
                    )
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { fleetVm.dismissDelete() },
            title = { Text("Delete Vehicle") },
            text = { Text("Remove ${vehicle?.registrationNumber}? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { fleetVm.deleteVehicle(); navController.popBackStack() }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { fleetVm.dismissDelete() }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun VehicleDetailStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Color(0xFF1A202C))
    }
    Divider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)
}
