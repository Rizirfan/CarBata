package com.carbata.app.di

import android.content.Context
import com.carbata.app.data.local.CarBataDatabase
import com.carbata.app.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CarBataDatabase =
        CarBataDatabase.getInstance(context)

    @Provides
    fun provideVehicleDao(db: CarBataDatabase): VehicleDao = db.vehicleDao()

    @Provides
    fun provideDriverDao(db: CarBataDatabase): DriverDao = db.driverDao()

    @Provides
    fun provideBookingDao(db: CarBataDatabase): BookingDao = db.bookingDao()

    @Provides
    fun provideCustomerDao(db: CarBataDatabase): CustomerDao = db.customerDao()

    @Provides
    fun provideUserDao(db: CarBataDatabase): UserDao = db.userDao()

    @Provides
    fun provideExpenseDao(db: CarBataDatabase): ExpenseDao = db.expenseDao()
}
