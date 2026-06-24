package com.carbata.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.ui.components.*
import com.carbata.app.ui.navigation.Screen
import com.carbata.app.ui.theme.*
import com.carbata.app.ui.viewmodel.DashboardViewModel
import com.carbata.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    dashboardVm: DashboardViewModel = hiltViewModel(),
    authVm: AuthViewModel = hiltViewModel()
) {
    val stats by dashboardVm.stats.collectAsStateWithLifecycle()
    val authState by authVm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "CarBata",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Welcome, ${authState.userName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = { dashboardVm.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                    IconButton(onClick = {
                        authVm.logout()
                        navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { AppBottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        if (stats.isLoading) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Grid
            item {
                Text(
                    "Overview",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatsCard(
                            title = "TOTAL FLEET",
                            value = "${stats.totalVehicles}",
                            subtitle = "${stats.availableVehicles} available",
                            icon = Icons.Default.DirectionsCar,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconBackground = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        StatsCard(
                            title = "ACTIVE TRIPS",
                            value = "${stats.activeTrips}",
                            subtitle = "In progress",
                            icon = Icons.Default.Navigation,
                            iconTint = StatusAvailable,
                            iconBackground = StatusAvailableLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatsCard(
                            title = "DRIVERS",
                            value = "${stats.totalDrivers}",
                            subtitle = "Team members",
                            icon = Icons.Default.Person,
                            iconTint = StatusBooked,
                            iconBackground = StatusBookedLight,
                            modifier = Modifier.weight(1f)
                        )
                        StatsCard(
                            title = "CUSTOMERS",
                            value = "${stats.totalCustomers}",
                            subtitle = "Registered",
                            icon = Icons.Default.Group,
                            iconTint = Color(0xFF7C3AED),
                            iconBackground = Color(0xFFEDE9FE),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    StatsCard(
                        title = "MONTHLY REVENUE",
                        value = "₹${String.format("%,.0f", stats.monthlyRevenue)}",
                        subtitle = "Total: ₹${String.format("%,.0f", stats.totalRevenue)}",
                        icon = Icons.Default.CurrencyRupee,
                        iconTint = StatusCompleted,
                        iconBackground = StatusCompletedLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Quick Actions
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        label = "New Booking",
                        icon = Icons.Default.Add,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { navController.navigate(Screen.CreateBooking.route) }
                    )
                    QuickActionCard(
                        label = "Add Vehicle",
                        icon = Icons.Default.DirectionsCar,
                        iconTint = StatusAvailable,
                        iconBg = StatusAvailableLight,
                        onClick = { navController.navigate(Screen.AddVehicle.route) }
                    )
                    QuickActionCard(
                        label = "Add Driver",
                        icon = Icons.Default.PersonAdd,
                        iconTint = StatusBooked,
                        iconBg = StatusBookedLight,
                        onClick = { navController.navigate(Screen.AddDriver.route) }
                    )
                    QuickActionCard(
                        label = "Customers",
                        icon = Icons.Default.Group,
                        iconTint = Color(0xFF7C3AED),
                        iconBg = Color(0xFFEDE9FE),
                        onClick = { navController.navigate(Screen.Customers.route) }
                    )
                }
            }

            // Recent Bookings
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Bookings",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { navController.navigate(Screen.Bookings.route) }) {
                        Text(
                            "See All",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (stats.recentBookings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.BookOnline,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.outlineVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("No bookings yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else {
                items(stats.recentBookings) { booking ->
                    BookingCard(
                        booking = booking,
                        onClick = { navController.navigate(Screen.BookingDetail.createRoute(booking.id)) }
                    )
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(96.dp).defaultMinSize(minHeight = 108.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
