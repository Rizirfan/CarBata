# CarBata – Complete Implementation Plan

### B2B Fleet & Vehicle Rental Management Platform

## Product Vision

A complete SaaS platform for vehicle rental businesses that manages

 Cars
 Bikes
 Vans
 Luxury Vehicles
 Self-Drive Rentals
 Driver-Based Rentals
 Corporate Fleet Operations

The platform provides a single dashboard for owners to manage

 Fleet
 Drivers
 Bookings
 Customers
 Revenue
 Expenses
 Profitability
 Maintenance
 Documents
 Branches

---

# User Roles

## Super Admin (Platform Owner)

Controls

 Company approvals
 Subscription plans
 Platform analytics
 Commission settings
 Support management

---

## Company Owner

Can manage

 Entire fleet
 Revenue
 Drivers
 Branches
 Employees
 Reports

---

## Branch Manager

Can manage

 Local branch fleet
 Drivers
 Bookings

---

## Dispatcher

Can

 Assign vehicles
 Assign drivers
 Manage trip schedules

---

## Driver

Can

 View assignments
 Update trip status
 Upload trip photos
 Complete inspections

---

# Authentication Module

## Login Page

Display

 Company Logo
 Company Cover Image
 Company Name
 Branch Name
 Contact Information

### Login Options

 Email + Password
 Mobile OTP
 Google Login
 Microsoft Login

### Security

 JWT Authentication
 Refresh Tokens
 Two-Factor Authentication
 Role-Based Access Control

---

# Company Management Module

## Company Profile

### Basic Information

 Company Name
 Logo
 Cover Photo
 GST Number
 Business Registration Number
 Address
 Website
 Contact Information

### Statistics

 Total Vehicles
 Total Drivers
 Total Employees
 Total Branches

### Media Gallery

 Office Photos
 Team Photos
 Fleet Photos

---

# Fleet Management Module

## Vehicle Registration

Store

 Vehicle Photo
 Registration Number
 VIN Number
 Make
 Model
 Year
 Color
 Fuel Type
 Transmission
 Seating Capacity

---

## Vehicle Documents

 RC Book
 Insurance
 Permit
 Fitness Certificate
 Pollution Certificate

---

## Vehicle Status

 Available
 Booked
 Active Trip
 Under Maintenance
 Accident
 Retired

---

## Vehicle Analytics

Track

 Revenue Generated
 Total Trips
 Utilization Rate
 Maintenance Cost
 Profit Generated

---

# Driver Management Module

## Driver Profile

### Personal Information

 Profile Photo
 Full Name
 Mobile Number
 Email
 Address

### Documents

 Driving License
 Aadhaar
 PAN
 Medical Certificate

### Performance Metrics

 Total Trips
 Revenue Generated
 Rating
 Accident Count
 Complaint Count

### Driver Status

 Available
 Assigned
 On Trip
 On Leave
 Suspended

---

# Booking Management Module

## Booking Creation

### Booking Types

 Self Drive
 Driver Included
 Corporate Booking
 Long Term Rental

---

## Booking Workflow

```text
Create Booking
↓
Assign Vehicle
↓
Assign Driver
↓
Generate Agreement
↓
Payment Collection
↓
Trip Start
↓
Trip Complete
↓
Invoice Generation
↓
Booking Closed
```

---

## Booking Information

 Customer Details
 Vehicle Details
 Driver Details
 Pickup Location
 Drop Location
 Rental Duration
 Pricing Breakdown

---

# Visual Assignment System

## Vehicle Selection

Show card-based UI

 Vehicle Photo
 Vehicle Number
 Availability
 Monthly Revenue
 Utilization %

---

## Driver Selection

Show card-based UI

 Driver Photo
 Driver Name
 Rating
 Trips Completed
 Availability Status

No dropdown menus.

Everything visual.

---

# Customer CRM Module

## Customer Profile

Store

 Photo
 Name
 Contact Details
 License Information
 KYC Documents

---

## Customer Analytics

Track

 Rental History
 Total Spending
 Number of Bookings
 Cancellation Rate

---

## Customer Score

Calculated from

 Payment History
 Rental Frequency
 Damage Reports
 Reviews

---

# Financial Management Module

## Revenue Tracking

Track

 Rental Income
 Driver Charges
 Fuel Charges
 Extra Kilometer Charges
 Late Return Fees
 Penalties

---

## Expense Tracking

Track

 Fuel
 Driver Salaries
 Vehicle EMI
 Insurance
 Maintenance
 Office Expenses

---

## Profit Tracking

Calculate

```text
Revenue
-
Expenses
=
Net Profit
```

---

## Profit Reports

### Daily

 Revenue
 Expenses
 Profit

### Monthly

 Revenue
 Expenses
 Profit

### Vehicle Wise

 Revenue
 Profitability

---

# Maintenance Module

## Service Tracking

Track

 Oil Changes
 Tire Replacement
 Battery Replacement
 General Service

---

## Expiry Tracking

Generate alerts for

 Insurance Expiry
 Permit Expiry
 RC Expiry
 License Expiry

---

# GPS & Live Tracking Module

## Live Map

Owner can view

 All Vehicles
 Active Trips
 Driver Locations

---

## GPS Features

 Geo-Fencing
 Route History
 Speed Monitoring
 Idle Time Monitoring

---

# Multi-Branch Management

## Branch Profile

Store

 Branch Name
 Branch Photo
 Manager Details
 Contact Information

---

## Branch Analytics

Track

 Revenue
 Active Fleet
 Drivers
 Bookings

---

# Employee Management

## Employee Profile

Store

 Photo
 Employee ID
 Department
 Role

---

## Roles

 Manager
 Accountant
 Dispatcher
 Driver
 Support Staff

---

# Document Management Module

Generate

 Rental Agreements
 Invoices
 Receipts
 Damage Reports
 Inspection Reports

---

## Document Features

 PDF Export
 Digital Signature
 Cloud Storage

---

# Notification Center

### Push Notifications

 Booking Created
 Vehicle Assigned
 Driver Assigned
 Payment Received

### Alerts

 Insurance Expiry
 Vehicle Service Due
 Driver License Expiry

---

# Analytics Dashboard

## Fleet Analytics

Display

 Fleet Utilization
 Most Used Vehicle
 Least Used Vehicle
 Idle Vehicles

---

## Driver Analytics

Display

 Top Driver
 Driver Revenue
 Ratings

---

## Financial Analytics

Display

 Revenue Trend
 Expense Trend
 Profit Trend

---

# AI Features (Phase 2)

## AI Fleet Advisor

Examples

 Vehicle TN01AB1234 has been idle for 15 days.
 SUV bookings increased 28% this month.
 Insurance expires in 3 days.

---

## AI Pricing Engine

Suggest prices based on

 Demand
 Season
 Holidays
 Vehicle Category

---

## AI Demand Prediction

Forecast

 Future bookings
 Vehicle demand
 Fleet shortages

---

# Mobile App

## Owner App

View

 Revenue
 Fleet Status
 Active Trips
 Driver Status

Approve

 Expenses
 Refunds
 New Vehicles

---

## Driver App

Features

 Assigned Trips
 Navigation
 Trip StartEnd
 Vehicle Inspection
 Upload Photos

---

# Tech Stack

## Frontend

 React
 Next.js
 TypeScript
 Tailwind CSS
 ShadCN UI

---

## Mobile

 React Native
 Expo

---

## Backend

 Node.js
 Express.js
 TypeScript

---

## Database

 PostgreSQL

---

## Cache

 Redis

---

## Storage

 AWS S3

---

## Authentication

 JWT
 OAuth

---

## Maps

 Google Maps API

---

## Notifications

 Firebase Cloud Messaging

---

## Payments

 Razorpay
 Stripe

---

# Database Tables

```sql
companies
branches
users
roles
permissions

vehicles
vehicle_images
vehicle_documents

drivers
driver_documents

customers
customer_documents

bookings
booking_items

payments
expenses
profits

maintenance_logs

gps_tracking

documents
notifications

subscriptions

audit_logs
```

# SaaS Business Model

### Starter

 Up to 25 vehicles

### Growth

 Up to 100 vehicles

### Professional

 Up to 500 vehicles

### Enterprise

 Unlimited vehicles
 White-label branding
 Custom integrations

# Final Product Positioning

CarBata – The Complete Operating System for Vehicle Rental Businesses

A single platform where business owners can manage vehicles, drivers, bookings, branches, finances, profitability, maintenance, documents, and real-time operations from one dashboard, replacing spreadsheets, WhatsApp coordination, and multiple disconnected tools.
