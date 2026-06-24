package com.carbata.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.carbata.app.ui.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object Fleet : Screen("fleet")
    object VehicleDetail : Screen("vehicle_detail/{vehicleId}") {
        fun createRoute(id: Long) = "vehicle_detail/$id"
    }
    object AddVehicle : Screen("vehicle_add")
    object EditVehicle : Screen("vehicle_edit/{vehicleId}") {
        fun createRoute(id: Long) = "vehicle_edit/$id"
    }
    object Drivers : Screen("drivers")
    object DriverDetail : Screen("driver_detail/{driverId}") {
        fun createRoute(id: Long) = "driver_detail/$id"
    }
    object AddDriver : Screen("driver_add")
    object Bookings : Screen("bookings")
    object BookingDetail : Screen("booking_detail/{bookingId}") {
        fun createRoute(id: Long) = "booking_detail/$id"
    }
    object CreateBooking : Screen("booking_create")
    object Customers : Screen("customers")
    object Finance : Screen("finance")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = { fadeIn() + slideInHorizontally { it / 4 } },
        exitTransition = { fadeOut() + slideOutHorizontally { -it / 4 } },
        popEnterTransition = { fadeIn() + slideInHorizontally { -it / 4 } },
        popExitTransition = { fadeOut() + slideOutHorizontally { it / 4 } }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.Fleet.route) {
            FleetScreen(navController = navController)
        }
        composable(Screen.AddVehicle.route) {
            AddEditVehicleScreen(vehicleId = null, navController = navController)
        }
        composable(
            route = Screen.EditVehicle.route,
            arguments = listOf(navArgument("vehicleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getLong("vehicleId") ?: 0L
            AddEditVehicleScreen(vehicleId = vehicleId, navController = navController)
        }
        composable(
            route = Screen.VehicleDetail.route,
            arguments = listOf(navArgument("vehicleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getLong("vehicleId") ?: 0L
            VehicleDetailScreen(vehicleId = vehicleId, navController = navController)
        }
        composable(Screen.Drivers.route) {
            DriversScreen(navController = navController)
        }
        composable(Screen.AddDriver.route) {
            AddEditDriverScreen(driverId = null, navController = navController)
        }
        composable(
            route = Screen.DriverDetail.route,
            arguments = listOf(navArgument("driverId") { type = NavType.LongType })
        ) { backStackEntry ->
            val driverId = backStackEntry.arguments?.getLong("driverId") ?: 0L
            DriverDetailScreen(driverId = driverId, navController = navController)
        }
        composable(Screen.Bookings.route) {
            BookingsScreen(navController = navController)
        }
        composable(Screen.CreateBooking.route) {
            CreateBookingScreen(navController = navController)
        }
        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.LongType })
        ) { backStackEntry ->
            val bookingId = backStackEntry.arguments?.getLong("bookingId") ?: 0L
            BookingDetailScreen(bookingId = bookingId, navController = navController)
        }
        composable(Screen.Customers.route) {
            CustomersScreen(navController = navController)
        }
        composable(Screen.Finance.route) {
            FinanceScreen(navController = navController)
        }
    }
}
