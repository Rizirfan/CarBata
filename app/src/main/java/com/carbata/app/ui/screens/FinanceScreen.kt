package com.carbata.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.carbata.app.ui.components.AppBottomBar
import com.carbata.app.ui.components.StatsCard
import com.carbata.app.ui.theme.*
import com.carbata.app.ui.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()

    // Mock monthly data for the chart
    val monthlyData = listOf(
        "Jan" to 85000.0,
        "Feb" to 92000.0,
        "Mar" to 110000.0,
        "Apr" to 98000.0,
        "May" to 125000.0,
        "Jun" to 143000.0,
    )
    val maxValue = monthlyData.maxOf { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Finance", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { AppBottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Financial Overview", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatsCard(
                            title = "TOTAL REVENUE",
                            value = "₹${String.format("%,.0f", stats.totalRevenue)}",
                            subtitle = "All time",
                            icon = Icons.Default.TrendingUp,
                            iconTint = StatusCompleted,
                            iconBackground = StatusCompletedLight,
                            modifier = Modifier.weight(1f)
                        )
                        StatsCard(
                            title = "THIS MONTH",
                            value = "₹${String.format("%,.0f", stats.monthlyRevenue)}",
                            subtitle = "Current month",
                            icon = Icons.Default.CurrencyRupee,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconBackground = Color(0xFFEFF6FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatsCard(
                            title = "EXPENSES",
                            value = "₹69,000",
                            subtitle = "This month",
                            icon = Icons.Default.TrendingDown,
                            iconTint = StatusAccident,
                            iconBackground = StatusAccidentLight,
                            modifier = Modifier.weight(1f)
                        )
                        StatsCard(
                            title = "NET PROFIT",
                            value = "₹${String.format("%,.0f", stats.monthlyRevenue - 69000)}",
                            subtitle = "This month",
                            icon = Icons.Default.AccountBalance,
                            iconTint = Color(0xFF7C3AED),
                            iconBackground = Color(0xFFF5F3FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Revenue Bar Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Monthly Revenue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Last 6 months", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        Spacer(Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            monthlyData.forEach { (month, value) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.height(120.dp)
                                ) {
                                    Text(
                                        text = "₹${String.format("%.0fK", value / 1000)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 9.sp,
                                        color = Color(0xFF64748B)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    val barHeight = ((value / maxValue) * 80).dp
                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height(barHeight)
                                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(month, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }
                }
            }

            // Expense breakdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Expense Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        val expenses = listOf(
                            Triple("Driver Salaries", 18000.0, Color(0xFF3B82F6)),
                            Triple("Insurance", 45000.0, Color(0xFFEF4444)),
                            Triple("Maintenance", 3500.0, Color(0xFFF59E0B)),
                            Triple("Fuel", 2500.0, Color(0xFF10B981)),
                        )
                        val total = expenses.sumOf { it.second }
                        expenses.forEach { (name, amount, color) ->
                            ExpenseRow(name = name, amount = amount, total = total, color = color)
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ExpenseRow(name: String, amount: Double, total: Double, color: Color) {
    val percent = (amount / total * 100).toInt()
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(8.dp))
                Text(name, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF475569))
            }
            Text("₹${String.format("%,.0f", amount)} ($percent%)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = Color(0xFF1A202C))
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = (amount / total).toFloat(),
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = color,
            trackColor = Color(0xFFF1F5F9)
        )
    }
}
