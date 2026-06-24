package com.carbata.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.ui.components.StatusBadge
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.BookingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Long,
    navController: NavController,
    viewModel: BookingsViewModel = hiltViewModel()
) {
    LaunchedEffect(bookingId) { viewModel.loadBooking(bookingId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking = state.selectedBooking

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(booking?.bookingNumber ?: "Booking", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CarBataBlue),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->

        if (booking == null) {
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Column {
                                Text(booking.bookingNumber, style = MaterialTheme.typography.labelMedium, color = CarBataBlue, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text(booking.customerName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Text(booking.bookingType, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
                            }
                            StatusBadge(status = booking.status)
                        }

                        Spacer(Modifier.height(16.dp))
                        Divider(color = Color(0xFFF1F5F9))
                        Spacer(Modifier.height(16.dp))

                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceAround) {
                            BookingStat("Amount", "₹${String.format("%,.0f", booking.totalAmount)}")
                            BookingStat("Paid", "₹${String.format("%,.0f", booking.paidAmount)}")
                            BookingStat("Balance", "₹${String.format("%,.0f", booking.totalAmount - booking.paidAmount)}")
                        }
                    }
                }
            }

            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(Color.White)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Trip Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        BookingDetailRow("Vehicle", "${booking.vehicleNumber} · ${booking.vehicleModel}")
                        BookingDetailRow("Pickup", booking.pickupLocation)
                        if (booking.dropLocation.isNotBlank()) BookingDetailRow("Drop", booking.dropLocation)
                        BookingDetailRow("Start Date", booking.startDate)
                        BookingDetailRow("End Date", booking.endDate)
                        BookingDetailRow("Duration", "${booking.rentalDays} day${if (booking.rentalDays != 1) "s" else ""}")
                        BookingDetailRow("Daily Rate", "₹${String.format("%,.0f", booking.dailyRate)}")
                        if (booking.driverName.isNotBlank()) BookingDetailRow("Driver", booking.driverName)
                        if (booking.notes.isNotBlank()) BookingDetailRow("Notes", booking.notes)
                    }
                }
            }

            // Status Actions
            if (booking.status !in listOf("Completed", "Cancelled")) {
                item {
                    Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(Color.White)) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Update Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))

                            val actions = when (booking.status) {
                                "Created" -> listOf("Assigned" to "Assign", "Cancelled" to "Cancel")
                                "Assigned" -> listOf("Active" to "Start Trip", "Cancelled" to "Cancel")
                                "Active" -> listOf("Completed" to "Complete Trip")
                                else -> emptyList()
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                actions.forEach { (status, label) ->
                                    if (status == "Completed" || status == "Active") {
                                        Button(onClick = { viewModel.updateStatus(booking.id, status) }) {
                                            Text(label)
                                        }
                                    } else {
                                        OutlinedButton(onClick = { viewModel.updateStatus(booking.id, status) }) {
                                            Text(label, color = if (status == "Cancelled") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun BookingStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
    }
}

@Composable
private fun BookingDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B), modifier = Modifier.weight(0.4f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.6f))
    }
    Divider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)
}
