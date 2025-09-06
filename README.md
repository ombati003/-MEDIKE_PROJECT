# Medike Pharmacy System Implementation Guide

## System Overview
The Medike Pharmacy System is a comprehensive web-based application built in Java that enables users to order medicines, consult doctors, and track their medical orders online. 

The system provides an integrated chat feature for doctor consultations, prescription generation, automated billing, and medicine order tracking.

## Core Technologies
- **Backend**: Java, JavaFX, AWT, JDBC
- **Database**: MySQL
- **Authentication**: Custom Java authentication mechanism
- **PDF Generation**: iText, JasperReports
- **Real-time Chat**: Custom implementation using Socket programming
- **In App Notifications**: Java 

## System Architecture

### 1. User Management Module
- User registration
- Secure login with password and session management
- Role-based access (Admin/Pharmacist, Doctor, Patient)
- Profile management using Swing forms

### 2. Doctor Consultation Module
- Real-time chat interface using Java Socket programming
- Consultation history storage in MySQL
- Chat archiving for medical records

### 3. Prescription System
- Digital prescription generation by doctors
- Standard prescription template with customizable fields
- Digital signature using Java Security APIs
- Prescription history and tracking in MySQL
- Integration with medicine database for automatic cost calculation

### 4. Billing and Payment Module
- Automatic fee calculation (consultation + medicines)
- PDF invoice generation using iText
- Payment tracking system
- Payment history and receipt management


### 5. Medicine Management System
- Comprehensive medicine database in MySQL
- Inventory management using JDBC transactions
- Medicine search functionality with optimized SQL queries
- Automatic prescription-to-order conversion
- Expiry tracking and notifications


### 6. Order Processing Module
- Order placement from prescriptions
- Order status tracking (Processing, Packaged, Shipped, Delivered)
- Delivery address management
- Order history stored in MySQL


### 7. Notification System
- In app notifications using Java
- Prescription ready alerts
- Payment confirmation
- Appointment reminders


## Implementation Workflow

### Patient Journey
1. Patient registers/logs in through JavaFX interface
2. Initiates chat with available doctor
3. Consults with doctor and shares necessary health information
4. Doctor generates digital prescription after consultation
5. System calculates costs and generates PDF invoice
6. Patient completes payment
7. Prescription sent to order processing
8. Patient can track order status

### Doctor Journey
1. Doctor logs in with specialized access
2. Views chats by patients
3. Conducts consultations via integrated chat
4. Access patient medical history (if available)
5. Creates digital prescriptions with medicine recommendations
6. Submits completed prescriptions to the system
7. Reviews patient follow-ups

### Admin Functions
1. Chat Management
2. Patient management
3. Medicine management
4. Doctor management

## Database Design
- **Users Table**: Stores user credentials and role information
- **Doctors Table**: Contains doctor specialization and availability
- **Patients Table**: Stores patient medical history and contact details
- **Prescriptions Table**: Links patients to doctors and contains prescribed medicines
- **Medicines Table**: Comprehensive medicine inventory with pricing
- **Orders Table**: Tracks order status
- **Payments Table**: Records all transaction details
- **Chat Logs Table**: Archives all consultations for record-keeping



##  Screenshots

### Login Page
![Login Screen](screenshots/login_screen.png)

### Forgot Password Page
![Forgot Screen](screenshots/forgot_screen.png)


### Patient Register Page
![Registration Screen](screenshots/registration_screen.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin_dashboard.png)

### Doctor Dashboard
![Doctor Dashboard](screenshots/doctor_dashboard.png)

### Patient Dashboard
![Patient Dashboard](screenshots/patient_dashboard.png)

---
