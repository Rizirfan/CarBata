package com.carbata.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.carbata.app.ui.components.AppBottomBar
import com.carbata.app.ui.components.DriverCard
import com.carbata.app.ui.navigation.Screen
import com.carbata.app.ui.viewmodel.DriversViewModel

private val driverStatusFilters = listOf("All", "Available", "Assigned", "OnTrip", "OnLeave", "Suspended")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriversScreen(
    navController: NavController,
    viewModel: DriversViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Drivers", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.AddDriver.route) }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Driver", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { AppBottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search drivers...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(driverStatusFilters) { filter ->
                    FilterChip(
                        selected = state.statusFilter == filter,
                        onClick = { viewModel.setStatusFilter(filter) },
                        label = { Text(filter) }
                    )
                }
            }

            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@Column
            }

            if (state.drivers.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Person, null, Modifier.size(64.dp), tint = Color(0xFFCBD5E1))
                        Spacer(Modifier.height(16.dp))
                        Text("No drivers found", color = Color(0xFF94A3B8))
                        if (state.searchQuery.isBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { navController.navigate(Screen.AddDriver.route) }) {
                                Text("Add First Driver")
                            }
                        }
                    }
                }
                return@Column
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("${state.drivers.size} driver${if (state.drivers.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
                items(state.drivers, key = { it.id }) { driver ->
                    DriverCard(
                        driver = driver,
                        onClick = { navController.navigate(Screen.DriverDetail.createRoute(driver.id)) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}
