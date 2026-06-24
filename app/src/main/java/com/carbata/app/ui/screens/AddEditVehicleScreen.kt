package com.carbata.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.data.local.entity.VehicleEntity
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.FleetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVehicleScreen(
    vehicleId: Long?,
    navController: NavController,
    viewModel: FleetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = vehicleId != null

    LaunchedEffect(vehicleId) {
        vehicleId?.let { viewModel.loadVehicle(it) }
    }

    val initial = state.selectedVehicle

    var regNumber by remember(initial) { mutableStateOf(initial?.registrationNumber ?: "") }
    var make by remember(initial) { mutableStateOf(initial?.make ?: "") }
    var model by remember(initial) { mutableStateOf(initial?.model ?: "") }
    var year by remember(initial) { mutableStateOf(initial?.year?.toString() ?: "2024") }
    var color by remember(initial) { mutableStateOf(initial?.color ?: "") }
    var selectedFuel by remember(initial) { mutableStateOf(initial?.fuelType ?: "Petrol") }
    var selectedTransmission by remember(initial) { mutableStateOf(initial?.transmission ?: "Manual") }
    var seats by remember(initial) { mutableStateOf(initial?.seatingCapacity?.toString() ?: "5") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "Car") }
    var dailyRate by remember(initial) { mutableStateOf(initial?.dailyRate?.toString() ?: "") }
    var vinNumber by remember(initial) { mutableStateOf(initial?.vinNumber ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Vehicle" else "Add Vehicle", fontWeight = FontWeight.Bold, color = Color.White) },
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

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FormSection(title = "Basic Information") {
                    FormField("Registration Number *", regNumber, "e.g. TN01AB1234") { regNumber = it }
                    FormField("Make / Brand *", make, "e.g. Toyota") { make = it }
                    FormField("Model *", model, "e.g. Innova Crysta") { model = it }
                    FormField("Year", year, "e.g. 2023") { year = it }
                    FormField("Color", color, "e.g. White") { color = it }
                    FormField("VIN Number", vinNumber, "Vehicle Identification Number") { vinNumber = it }
                }
            }

            item {
                FormSection(title = "Specifications") {
                    ChipSelector(
                        label = "Fuel Type",
                        options = listOf("Petrol", "Diesel", "Electric", "CNG", "Hybrid"),
                        selected = selectedFuel,
                        onSelect = { selectedFuel = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipSelector(
                        label = "Transmission",
                        options = listOf("Manual", "Automatic"),
                        selected = selectedTransmission,
                        onSelect = { selectedTransmission = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipSelector(
                        label = "Category",
                        options = listOf("Car", "Bike", "Van", "Luxury"),
                        selected = category,
                        onSelect = { category = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    FormField("Seating Capacity", seats, "Number of seats") { seats = it }
                }
            }

            item {
                FormSection(title = "Pricing") {
                    FormField("Daily Rate (₹) *", dailyRate, "Rate per day") { dailyRate = it }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (regNumber.isBlank() || make.isBlank() || model.isBlank()) return@Button
                        val vehicle = VehicleEntity(
                            id = initial?.id ?: 0L,
                            registrationNumber = regNumber.trim(),
                            make = make.trim(),
                            model = model.trim(),
                            year = year.toIntOrNull() ?: 2024,
                            color = color.trim(),
                            fuelType = selectedFuel,
                            transmission = selectedTransmission,
                            seatingCapacity = seats.toIntOrNull() ?: 5,
                            status = initial?.status ?: "Available",
                            category = category,
                            dailyRate = dailyRate.toDoubleOrNull() ?: 0.0,
                            vinNumber = vinNumber.trim(),
                            totalTrips = initial?.totalTrips ?: 0,
                            totalRevenue = initial?.totalRevenue ?: 0.0
                        )
                        viewModel.saveVehicle(vehicle)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = regNumber.isNotBlank() && make.isNotBlank() && model.isNotBlank()
                ) {
                    Icon(if (isEdit) Icons.Default.Check else Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEdit) "Save Changes" else "Add Vehicle", fontWeight = FontWeight.SemiBold)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A202C))
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun FormField(label: String, value: String, placeholder: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = Color(0xFFCBD5E1)) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(10.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipSelector(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(option, style = MaterialTheme.typography.bodySmall) }
                )
            }
        }
    }
}
