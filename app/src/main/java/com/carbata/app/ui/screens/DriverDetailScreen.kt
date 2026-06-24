package com.carbata.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import com.carbata.app.ui.components.StatusBadge
import com.carbata.app.ui.theme.CarBataBlue
import com.carbata.app.ui.viewmodel.DriversViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverDetailScreen(
    driverId: Long,
    navController: NavController,
    viewModel: DriversViewModel = hiltViewModel()
) {
    LaunchedEffect(driverId) { viewModel.loadDriver(driverId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val driver = state.selectedDriver

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(driver?.name ?: "Driver", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CarBataBlue),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    driver?.let {
                        IconButton(onClick = { /* TODO: Edit driver screen */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                        }
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->

        if (driver == null) {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFEFF6FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        driver.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = CarBataBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(driver.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(driver.mobileNumber, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
                                    if (driver.email.isNotBlank()) {
                                        Text(driver.email, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                    }
                                }
                            }
                            StatusBadge(status = driver.status)
                        }

                        Spacer(Modifier.height(20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            DriverDetailStat("Total Trips", "${driver.totalTrips}")
                            DriverDetailStat("Revenue", "₹${String.format("%,.0f", driver.totalRevenue)}")
                            DriverDetailStat("Rating", String.format("%.1f", driver.rating) + " ★")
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
                        Text("License & Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        DetailRow2("License No.", driver.licenseNumber)
                        if (driver.licenseExpiry.isNotBlank()) DetailRow2("License Expiry", driver.licenseExpiry)
                        if (driver.aadhaarNumber.isNotBlank()) DetailRow2("Aadhaar", driver.aadhaarNumber)
                        if (driver.address.isNotBlank()) DetailRow2("Address", driver.address)
                        if (driver.joinDate.isNotBlank()) DetailRow2("Joined", driver.joinDate)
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
                        Text("Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        DetailRow2("Accidents", "${driver.accidentCount}")
                        DetailRow2("Complaints", "${driver.complaintCount}")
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
                        Text("Update Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Available", "OnLeave", "Suspended").forEach { s ->
                                OutlinedButton(
                                    onClick = { viewModel.updateStatus(driver.id, s) },
                                    enabled = driver.status != s
                                ) {
                                    Text(s, style = MaterialTheme.typography.bodySmall)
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
private fun DriverDetailStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
    }
}

@Composable
private fun DetailRow2(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
    Divider(color = Color(0xFFF1F5F9), thickness = 0.5.dp)
}
