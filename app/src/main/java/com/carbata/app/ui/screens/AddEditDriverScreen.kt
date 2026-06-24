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
import com.carbata.app.data.local.entity.DriverEntity
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.DriversViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDriverScreen(
    driverId: Long?,
    navController: NavController,
    viewModel: DriversViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isEdit = driverId != null

    LaunchedEffect(driverId) { driverId?.let { viewModel.loadDriver(it) } }

    val initial = state.selectedDriver

    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var mobile by remember(initial) { mutableStateOf(initial?.mobileNumber ?: "") }
    var email by remember(initial) { mutableStateOf(initial?.email ?: "") }
    var address by remember(initial) { mutableStateOf(initial?.address ?: "") }
    var licenseNumber by remember(initial) { mutableStateOf(initial?.licenseNumber ?: "") }
    var licenseExpiry by remember(initial) { mutableStateOf(initial?.licenseExpiry ?: "") }
    var aadhaar by remember(initial) { mutableStateOf(initial?.aadhaarNumber ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Driver" else "Add Driver", fontWeight = FontWeight.Bold, color = Color.White) },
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
                FormSection("Personal Information") {
                    FormField("Full Name *", name, "Driver's full name") { name = it }
                    FormField("Mobile Number *", mobile, "10-digit mobile number") { mobile = it }
                    FormField("Email", email, "Email address") { email = it }
                    FormField("Address", address, "Home address") { address = it }
                }
            }

            item {
                FormSection("Documents") {
                    FormField("License Number *", licenseNumber, "e.g. TN0120210012345") { licenseNumber = it }
                    FormField("License Expiry Date", licenseExpiry, "YYYY-MM-DD") { licenseExpiry = it }
                    FormField("Aadhaar Number", aadhaar, "12-digit Aadhaar number") { aadhaar = it }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (name.isBlank() || mobile.isBlank() || licenseNumber.isBlank()) return@Button
                        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val driver = DriverEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            mobileNumber = mobile.trim(),
                            email = email.trim(),
                            address = address.trim(),
                            licenseNumber = licenseNumber.trim(),
                            licenseExpiry = licenseExpiry.trim(),
                            aadhaarNumber = aadhaar.trim(),
                            status = initial?.status ?: "Available",
                            rating = initial?.rating ?: 5.0f,
                            totalTrips = initial?.totalTrips ?: 0,
                            totalRevenue = initial?.totalRevenue ?: 0.0,
                            joinDate = initial?.joinDate ?: today
                        )
                        viewModel.saveDriver(driver)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = name.isNotBlank() && mobile.isNotBlank() && licenseNumber.isNotBlank()
                ) {
                    Icon(if (isEdit) Icons.Default.Check else Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEdit) "Save Changes" else "Add Driver", fontWeight = FontWeight.SemiBold)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
