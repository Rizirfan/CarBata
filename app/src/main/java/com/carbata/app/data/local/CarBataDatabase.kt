package com.carbata.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.carbata.app.data.local.dao.*
import com.carbata.app.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Database(
    entities = [
        VehicleEntity::class,
        DriverEntity::class,
        BookingEntity::class,
        CustomerEntity::class,
        UserEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CarBataDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun driverDao(): DriverDao
    abstract fun bookingDao(): BookingDao
    abstract fun customerDao(): CustomerDao
    abstract fun userDao(): UserDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: CarBataDatabase? = null

        fun getInstance(context: Context): CarBataDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, CarBataDatabase::class.java, "carbata.db")
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database)
                                }
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }

        private suspend fun seedDatabase(db: CarBataDatabase) {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val userDao = db.userDao()
            val vehicleDao = db.vehicleDao()
            val driverDao = db.driverDao()
            val customerDao = db.customerDao()
            val bookingDao = db.bookingDao()
            val expenseDao = db.expenseDao()

            // Admin user (password: admin123)
            userDao.insertUser(
                UserEntity(name = "Raj Kumar", email = "admin@carbata.com",
                    passwordHash = "admin123", role = "CompanyOwner", companyId = 1)
            )

            // Vehicles
            val vehicles = listOf(
                VehicleEntity(registrationNumber = "TN01AB1234", make = "Toyota", model = "Innova Crysta",
                    year = 2022, color = "White", fuelType = "Diesel", transmission = "Manual",
                    seatingCapacity = 7, status = "Available", category = "Van",
                    dailyRate = 2500.0, totalTrips = 48, totalRevenue = 120000.0),
                VehicleEntity(registrationNumber = "TN01CD5678", make = "Honda", model = "City",
                    year = 2023, color = "Silver", fuelType = "Petrol", transmission = "Automatic",
                    seatingCapacity = 5, status = "Booked", category = "Car",
                    dailyRate = 1800.0, totalTrips = 32, totalRevenue = 57600.0),
                VehicleEntity(registrationNumber = "TN02EF9012", make = "Maruti", model = "Swift",
                    year = 2021, color = "Red", fuelType = "Petrol", transmission = "Manual",
                    seatingCapacity = 5, status = "Available", category = "Car",
                    dailyRate = 1200.0, totalTrips = 65, totalRevenue = 78000.0),
                VehicleEntity(registrationNumber = "TN03GH3456", make = "Mercedes", model = "E-Class",
                    year = 2023, color = "Black", fuelType = "Petrol", transmission = "Automatic",
                    seatingCapacity = 5, status = "ActiveTrip", category = "Luxury",
                    dailyRate = 6000.0, totalTrips = 18, totalRevenue = 108000.0),
                VehicleEntity(registrationNumber = "TN04IJ7890", make = "Tata", model = "Nexon EV",
                    year = 2023, color = "Blue", fuelType = "Electric", transmission = "Automatic",
                    seatingCapacity = 5, status = "Maintenance", category = "Car",
                    dailyRate = 2000.0, totalTrips = 28, totalRevenue = 56000.0),
                VehicleEntity(registrationNumber = "TN05KL1234", make = "Force", model = "Traveller",
                    year = 2020, color = "White", fuelType = "Diesel", transmission = "Manual",
                    seatingCapacity = 14, status = "Available", category = "Van",
                    dailyRate = 3500.0, totalTrips = 40, totalRevenue = 140000.0),
                VehicleEntity(registrationNumber = "TN06MN5678", make = "Honda", model = "Activa",
                    year = 2022, color = "Grey", fuelType = "Petrol", transmission = "Automatic",
                    seatingCapacity = 2, status = "Available", category = "Bike",
                    dailyRate = 500.0, totalTrips = 120, totalRevenue = 60000.0),
                VehicleEntity(registrationNumber = "TN07OP9012", make = "Hyundai", model = "Creta",
                    year = 2022, color = "Bronze", fuelType = "Diesel", transmission = "Manual",
                    seatingCapacity = 5, status = "Available", category = "Car",
                    dailyRate = 2200.0, totalTrips = 55, totalRevenue = 121000.0),
            )
            vehicles.forEach { vehicleDao.insertVehicle(it) }

            // Drivers
            val drivers = listOf(
                DriverEntity(name = "Murugan K", mobileNumber = "9876543210",
                    email = "murugan@carbata.com", licenseNumber = "TN0120210012345",
                    status = "Available", rating = 4.8f, totalTrips = 156, totalRevenue = 312000.0,
                    joinDate = "2021-03-15", companyId = 1),
                DriverEntity(name = "Ravi S", mobileNumber = "9876543211",
                    email = "ravi@carbata.com", licenseNumber = "TN0220190023456",
                    status = "OnTrip", rating = 4.5f, totalTrips = 98, totalRevenue = 196000.0,
                    joinDate = "2022-06-01", companyId = 1),
                DriverEntity(name = "Karthik P", mobileNumber = "9876543212",
                    email = "karthik@carbata.com", licenseNumber = "TN0320220034567",
                    status = "Available", rating = 4.9f, totalTrips = 203, totalRevenue = 406000.0,
                    joinDate = "2020-11-10", companyId = 1),
                DriverEntity(name = "Suresh M", mobileNumber = "9876543213",
                    email = "suresh@carbata.com", licenseNumber = "TN0420210045678",
                    status = "OnLeave", rating = 4.3f, totalTrips = 74, totalRevenue = 148000.0,
                    joinDate = "2022-01-20", companyId = 1),
                DriverEntity(name = "Ganesh R", mobileNumber = "9876543214",
                    email = "ganesh@carbata.com", licenseNumber = "TN0520230056789",
                    status = "Available", rating = 4.7f, totalTrips = 45, totalRevenue = 90000.0,
                    joinDate = "2023-03-05", companyId = 1),
            )
            drivers.forEach { driverDao.insertDriver(it) }

            // Customers
            val customers = listOf(
                CustomerEntity(name = "Priya Sharma", mobileNumber = "9988776655",
                    email = "priya@example.com", licenseNumber = "DL0420180012345",
                    totalBookings = 8, totalSpending = 24000.0, customerScore = 95,
                    registeredDate = "2022-04-10", companyId = 1),
                CustomerEntity(name = "Arjun Nair", mobileNumber = "9988776644",
                    email = "arjun@example.com", licenseNumber = "KL0120190023456",
                    totalBookings = 3, totalSpending = 9000.0, customerScore = 88,
                    registeredDate = "2023-01-15", companyId = 1),
                CustomerEntity(name = "Meena Devi", mobileNumber = "9988776633",
                    email = "meena@example.com",
                    totalBookings = 12, totalSpending = 60000.0, customerScore = 98,
                    registeredDate = "2021-09-20", companyId = 1),
                CustomerEntity(name = "Vijay Corp", mobileNumber = "9988776622",
                    email = "vijay@vijcorp.com",
                    totalBookings = 25, totalSpending = 250000.0, customerScore = 100,
                    registeredDate = "2020-12-01", companyId = 1),
            )
            customers.forEach { customerDao.insertCustomer(it) }

            // Bookings
            val bookings = listOf(
                BookingEntity(bookingNumber = "BK-2024-001", customerId = 1, customerName = "Priya Sharma",
                    vehicleId = 1, vehicleNumber = "TN01AB1234", vehicleModel = "Toyota Innova Crysta",
                    driverId = 1, driverName = "Murugan K",
                    bookingType = "DriverIncluded", status = "Completed",
                    pickupLocation = "Chennai Airport", dropLocation = "Coimbatore",
                    startDate = "2024-01-10", endDate = "2024-01-11", rentalDays = 2,
                    dailyRate = 2500.0, totalAmount = 5000.0, paidAmount = 5000.0, createdAt = today),
                BookingEntity(bookingNumber = "BK-2024-002", customerId = 2, customerName = "Arjun Nair",
                    vehicleId = 2, vehicleNumber = "TN01CD5678", vehicleModel = "Honda City",
                    bookingType = "SelfDrive", status = "Active",
                    pickupLocation = "T Nagar, Chennai",
                    startDate = today, endDate = today, rentalDays = 1,
                    dailyRate = 1800.0, totalAmount = 1800.0, paidAmount = 900.0, createdAt = today),
                BookingEntity(bookingNumber = "BK-2024-003", customerId = 4, customerName = "Vijay Corp",
                    vehicleId = 4, vehicleNumber = "TN03GH3456", vehicleModel = "Mercedes E-Class",
                    driverId = 2, driverName = "Ravi S",
                    bookingType = "Corporate", status = "Active",
                    pickupLocation = "Anna Nagar, Chennai", dropLocation = "Mahabalipuram",
                    startDate = today, endDate = today, rentalDays = 1,
                    dailyRate = 6000.0, totalAmount = 6000.0, paidAmount = 6000.0, createdAt = today),
                BookingEntity(bookingNumber = "BK-2024-004", customerId = 3, customerName = "Meena Devi",
                    vehicleId = 3, vehicleNumber = "TN02EF9012", vehicleModel = "Maruti Swift",
                    bookingType = "SelfDrive", status = "Created",
                    pickupLocation = "Velachery, Chennai",
                    startDate = "2024-02-01", endDate = "2024-02-03", rentalDays = 3,
                    dailyRate = 1200.0, totalAmount = 3600.0, paidAmount = 0.0, createdAt = today),
            )
            bookings.forEach { bookingDao.insertBooking(it) }

            // Expenses
            val expenses = listOf(
                ExpenseEntity(category = "Fuel", description = "Diesel refill - TN01AB1234",
                    amount = 2500.0, vehicleId = 1, date = today, companyId = 1),
                ExpenseEntity(category = "DriverSalary", description = "Monthly salary - Murugan K",
                    amount = 18000.0, driverId = 1, date = today, companyId = 1),
                ExpenseEntity(category = "Maintenance", description = "Oil change - TN04IJ7890",
                    amount = 3500.0, vehicleId = 5, date = today, companyId = 1),
                ExpenseEntity(category = "Insurance", description = "Annual insurance renewal",
                    amount = 45000.0, date = today, companyId = 1),
            )
            expenses.forEach { expenseDao.insertExpense(it) }
        }
    }
}
