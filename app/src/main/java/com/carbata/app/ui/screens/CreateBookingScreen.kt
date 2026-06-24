package com.carbata.app.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.data.local.entity.*
import com.carbata.app.ui.components.StatusBadge
import com.carbata.app.ui.navigation.Screen
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.BookingsViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBookingScreen(
    navController: NavController,
    viewModel: BookingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    var step by remember { mutableStateOf(0) }  // 0=Customer, 1=Vehicle, 2=Driver, 3=Details

    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var selectedVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var selectedDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var bookingType by remember { mutableStateOf("DriverIncluded") }
    var pickupLocation by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(today) }
    var endDate by remember { mutableStateOf(today) }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            viewModel.resetSaveSuccess()
            navController.navigate(Screen.Bookings.route) {
                popUpTo(Screen.CreateBooking.route) { inclusive = true }
            }
        }
    }

    val rentalDays = remember(startDate, endDate) {
        runCatching {
            val s = LocalDate.parse(startDate)
            val e = LocalDate.parse(endDate)
            maxOf(1, java.time.temporal.ChronoUnit.DAYS.between(s, e).toInt() + 1)
        }.getOrDefault(1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Booking", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CarBataBlue),
                navigationIcon = {
                    IconButton(onClick = {
                        if (step > 0) step-- else navController.popBackStack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->

        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Step indicator
            StepIndicator(currentStep = step, totalSteps = 4)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (step) {
                    0 -> {
                        item { Text("Select Customer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                        if (state.customers.isEmpty()) {
                            item {
                                Text("No customers available. Add a customer first.", color = Color(0xFF94A3B8))
                            }
                        } else {
                            items(state.customers) { customer ->
                                SelectableCustomerCard(
                                    customer = customer,
                                    isSelected = selectedCustomer?.id == customer.id,
                                    onSelect = { selectedCustomer = customer }
                                )
                            }
                        }
                    }

                    1 -> {
                        item { Text("Select Vehicle", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                        if (state.availableVehicles.isEmpty()) {
                            item { Text("No available vehicles.", color = Color(0xFF94A3B8)) }
                        } else {
                            items(state.availableVehicles) { vehicle ->
                                SelectableVehicleCard(
                                    vehicle = vehicle,
                                    isSelected = selectedVehicle?.id == vehicle.id,
                                    onSelect = { selectedVehicle = vehicle }
                                )
                            }
                        }
                    }

                    2 -> {
                        item {
                            Column {
                                Text("Select Driver", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                ChipSelector(
                                    label = "Booking Type",
                                    options = listOf("SelfDrive", "DriverIncluded", "Corporate", "LongTerm"),
                                    selected = bookingType,
                                    onSelect = { bookingType = it }
                                )
                            }
                        }
                        if (bookingType == "SelfDrive") {
                            item {
                                Card(Modifier.fillMaxWidth(), RoundedCornerShape(12.dp), CardDefaults.cardColors(Color.White)) {
                                    Box(Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                                        Text("No driver required for self-drive", color = Color(0xFF64748B))
                                    }
                                }
                            }
                        } else {
                            if (state.availableDrivers.isEmpty()) {
                                item { Text("No available drivers.", color = Color(0xFF94A3B8)) }
                            } else {
                                items(state.availableDrivers) { driver ->
                                    SelectableDriverCard(
                                        driver = driver,
                                        isSelected = selectedDriver?.id == driver.id,
                                        onSelect = { selectedDriver = driver }
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            FormSection("Trip Details") {
                                FormField("Pickup Location *", pickupLocation, "Where to pick up the vehicle") { pickupLocation = it }
                                FormField("Start Date", startDate, "YYYY-MM-DD") { startDate = it }
                                FormField("End Date", endDate, "YYYY-MM-DD") { endDate = it }
                                FormField("Notes", notes, "Any special instructions") { notes = it }
                            }
                        }
                        item {
                            selectedVehicle?.let { v ->
                                Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(Color.White)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text("Booking Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(12.dp))
                                        SummaryRow("Customer", selectedCustomer?.name ?: "-")
                                        SummaryRow("Vehicle", "${v.registrationNumber} · ${v.make} ${v.model}")
                                        SummaryRow("Driver", selectedDriver?.name ?: "Self-drive")
                                        SummaryRow("Duration", "$rentalDays day${if (rentalDays > 1) "s" else ""}")
                                        SummaryRow("Daily Rate", "₹${v.dailyRate.toInt()}")
                                        Divider(color = Color(0xFFF1F5F9))
                                        Spacer(Modifier.height(8.dp))
                                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                            Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "₹${String.format("%,.0f", v.dailyRate * rentalDays)}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CarBataBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom action button
            Box(modifier = Modifier.padding(16.dp)) {
                val isNextEnabled = when (step) {
                    0 -> selectedCustomer != null
                    1 -> selectedVehicle != null
                    2 -> bookingType == "SelfDrive" || selectedDriver != null
                    3 -> pickupLocation.isNotBlank()
                    else -> false
                }

                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            viewModel.createBooking(
                                customer = selectedCustomer!!,
                                vehicle = selectedVehicle!!,
                                driver = selectedDriver,
                                bookingType = bookingType,
                                pickupLocation = pickupLocation,
                                startDate = startDate,
                                endDate = endDate,
                                rentalDays = rentalDays,
                                notes = notes
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = isNextEnabled
                ) {
                    Text(
                        text = if (step < 3) "Next →" else "Confirm Booking",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(currentStep: Int, totalSteps: Int) {
    val stepLabels = listOf("Customer", "Vehicle", "Driver", "Details")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        stepLabels.forEachIndexed { index, label ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (index <= currentStep) CarBataBlue else Color(0xFFE2E8F0)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (index <= currentStep) Color.White else Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = if (index <= currentStep) CarBataBlue else Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun SelectableCustomerCard(customer: CustomerEntity, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect)
            .then(if (isSelected) Modifier.border(2.dp, CarBataBlue, RoundedCornerShape(16.dp)) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFEFF6FF) else Color.White)
    ) {
        Row(Modifier.padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(customer.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
                Text(customer.mobileNumber, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
            }
            if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = CarBataBlue)
        }
    }
}

@Composable
private fun SelectableVehicleCard(vehicle: VehicleEntity, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect)
            .then(if (isSelected) Modifier.border(2.dp, CarBataBlue, RoundedCornerShape(16.dp)) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFEFF6FF) else Color.White)
    ) {
        Row(Modifier.padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(vehicle.registrationNumber, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                Text("${vehicle.make} ${vehicle.model} (${vehicle.year})", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text("₹${vehicle.dailyRate.toInt()}/day · ${vehicle.category}", style = MaterialTheme.typography.bodySmall, color = CarBataBlue)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(status = vehicle.status)
                if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = CarBataBlue)
            }
        }
    }
}

@Composable
private fun SelectableDriverCard(driver: DriverEntity, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect)
            .then(if (isSelected) Modifier.border(2.dp, CarBataBlue, RoundedCornerShape(16.dp)) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFEFF6FF) else Color.White)
    ) {
        Row(Modifier.padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Text(driver.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
                Text(driver.mobileNumber, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text("${driver.totalTrips} trips · ★ ${String.format("%.1f", driver.rating)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(status = driver.status)
                if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = CarBataBlue)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
