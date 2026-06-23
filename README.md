# 🏥 CarePoint — Hospital Management System

<p align="center">
  <img src="screenshots/03_admin_dashboard.png" alt="Admin Dashboard" width="100%">
</p>

<p align="center">
  <b>A full-stack Hospital Management System built with Spring Boot, Thymeleaf, MySQL, and Spring Security.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?style=flat-square&logo=springboot" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=flat-square&logo=mysql" />
  <img src="https://img.shields.io/badge/Maven-3.9-red?style=flat-square&logo=apachemaven" />
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square" />
</p>

---

## 📋 Table of Contents

- [About the Project](#-about-the-project)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Screenshots](#-screenshots)
- [Database Schema](#-database-schema)
- [Getting Started](#-getting-started)
- [Default Login Credentials](#-default-login-credentials)
- [Project Structure](#-project-structure)
- [API / URL Routes](#-api--url-routes)
- [Contributing](#-contributing)

---

## 🔍 About the Project

**CarePoint** is a comprehensive Hospital Management System designed to streamline the operations of a hospital. It provides role-based access to four types of users — **Admin**, **Doctor**, **Receptionist**, and **Patient** — each with their own dedicated portal and set of features.

---

## ✨ Features

### 👨‍💼 Admin
- Full system dashboard with live statistics
- Manage Doctors — add, view, remove
- Manage Patients — browse all registered patients
- Manage Receptionists
- Manage Departments (Cardiology, Neurology, Pediatrics, etc.)
- View and manage all Appointments

### 👨‍⚕️ Doctor
- Personalized dashboard with today's appointments
- View assigned patient list
- View appointment schedule
- Write and manage Prescriptions
- Manage profile and settings

### 🧑‍💼 Receptionist
- Dashboard with appointment overview
- Manage and schedule patient appointments
- View and search patient records
- Billing management

### 🧑‍🤝‍🧑 Patient
- Self-service patient dashboard
- Book appointments with doctors
- View prescriptions and diagnoses
- Access personal medical records
- Manage own profile

### 🔐 Security
- Spring Security authentication with role-based access control (RBAC)
- Secure logout with session invalidation
- CSRF protection disabled for API-friendly usage
- Password encoding support (configurable)

---

## 🛠 Tech Stack

| Layer       | Technology                         |
|-------------|-------------------------------------|
| Backend     | Java 17, Spring Boot 3.2.5          |
| Web Layer   | Spring MVC, Thymeleaf               |
| Security    | Spring Security 6                   |
| Database    | MySQL 8 + Spring JDBC               |
| Build Tool  | Apache Maven 3.9                    |
| PDF Export  | OpenPDF (LibrePDF) 1.3.30           |
| Frontend    | HTML5, CSS3 (custom), Font Awesome  |
| Fonts       | Google Fonts — Outfit               |

---

## 📸 Screenshots

### 🔑 Login Page
<p align="center">
  <img src="screenshots/01_login.png" alt="Login Page" width="80%">
</p>

---

### 📝 Patient Registration
<p align="center">
  <img src="screenshots/02_register.png" alt="Register Page" width="80%">
</p>

---

### 🏠 Admin Dashboard
<p align="center">
  <img src="screenshots/03_admin_dashboard.png" alt="Admin Dashboard" width="100%">
</p>

### 👨‍⚕️ Admin — Manage Doctors
<p align="center">
  <img src="screenshots/04_admin_doctors.png" alt="Admin Doctors" width="100%">
</p>

### 👥 Admin — Manage Patients
<p align="center">
  <img src="screenshots/05_admin_patients.png" alt="Admin Patients" width="100%">
</p>

### 📅 Admin — Appointments
<p align="center">
  <img src="screenshots/06_admin_appointments.png" alt="Admin Appointments" width="100%">
</p>

### 🏢 Admin — Departments
<p align="center">
  <img src="screenshots/07_admin_departments.png" alt="Admin Departments" width="100%">
</p>

### 🧑‍💼 Admin — Receptionists
<p align="center">
  <img src="screenshots/08_admin_receptionists.png" alt="Admin Receptionists" width="100%">
</p>

---

### 🩺 Doctor Dashboard
<p align="center">
  <img src="screenshots/09_doctor_dashboard.png" alt="Doctor Dashboard" width="100%">
</p>

### 👨‍👩‍👧 Doctor — Patient List
<p align="center">
  <img src="screenshots/10_doctor_patients.png" alt="Doctor Patients" width="100%">
</p>

### 🗓 Doctor — Schedule
<p align="center">
  <img src="screenshots/11_doctor_schedule.png" alt="Doctor Schedule" width="100%">
</p>

---

### 🏨 Receptionist Dashboard
<p align="center">
  <img src="screenshots/12_receptionist_dashboard.png" alt="Receptionist Dashboard" width="100%">
</p>

### 📋 Receptionist — Appointments
<p align="center">
  <img src="screenshots/13_receptionist_appointments.png" alt="Receptionist Appointments" width="100%">
</p>

---

### 🧑‍🤝‍🧑 Patient Dashboard
<p align="center">
  <img src="screenshots/14_patient_dashboard.png" alt="Patient Dashboard" width="100%">
</p>

### 💊 Patient — Prescriptions
<p align="center">
  <img src="screenshots/15_patient_prescriptions.png" alt="Patient Prescriptions" width="100%">
</p>

### 📁 Patient — Medical Records
<p align="center">
  <img src="screenshots/16_patient_medical_records.png" alt="Patient Medical Records" width="100%">
</p>

---

## 🗄 Database Schema

The system uses the following tables in the `hospital_db` MySQL database:

```
hospital_db
├── users           — All system users (admin, doctor, receptionist, patient)
├── departments     — Hospital departments (Cardiology, Neurology, etc.)
├── doctors         — Doctor details (specialization, experience, fee)
├── patients        — Patient details (DOB, gender, blood group, address)
├── receptionists   — Receptionist details (shift time)
├── appointments    — Appointment records (patient ↔ doctor)
├── prescriptions   — Prescriptions linked to appointments
└── medical_reports — Uploaded medical report files
```

### Entity Relationships
- Each **Doctor** and **Patient** is linked to a **User** record (via `user_id`)
- **Appointments** link a **Patient** to a **Doctor** with date, time, and status
- **Prescriptions** are linked to an **Appointment**, **Doctor**, and **Patient**
- **Medical Reports** are uploaded per **Patient**, optionally linked to a **Doctor**

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version   |
|-------------|-----------|
| Java JDK    | 17+       |
| Maven       | 3.6+      |
| MySQL       | 8.0+      |

### 1. Clone the Repository

```bash
git clone https://github.com/madannavarputtaraju-debug/Hospital_Management_System-.git
cd Hospital_Management_System-
```

### 2. Configure the Database

Open `src/main/resources/application.properties` and update your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

> The database `hospital_db` is **automatically created** on first run via `schema.sql` and seeded with demo data from `data.sql`.

### 3. Build and Run

```bash
mvn spring-boot:run
```

Or build the JAR and run it:

```bash
mvn clean package -DskipTests
java -jar target/hms-0.0.1-SNAPSHOT.jar
```

### 4. Open in Browser

```
http://localhost:8080
```

---

## 🔐 Default Login Credentials

All demo accounts use the password: **`password`**

| Role            | Username        | Password   | Dashboard URL              |
|-----------------|-----------------|------------|----------------------------|
| Administrator   | `admin`         | `password` | `/admin/dashboard`         |
| Doctor          | `dr.arjun`      | `password` | `/doctor/dashboard`        |
| Doctor          | `dr.sarah`      | `password` | `/doctor/dashboard`        |
| Receptionist    | `priya.sharma`  | `password` | `/receptionist/dashboard`  |
| Patient         | `rahul.verma`   | `password` | `/patient/dashboard`       |

> 💡 New patients can self-register via the `/register` page.

---

## 📁 Project Structure

```
hospital1/
├── src/
│   └── main/
│       ├── java/com/hospital/hms/
│       │   ├── HospitalManagementSystemApplication.java  ← Entry point
│       │   ├── config/
│       │   │   └── SecurityConfig.java                   ← Auth & roles
│       │   ├── controller/
│       │   │   ├── AdminController.java
│       │   │   ├── AuthController.java
│       │   │   ├── DoctorController.java
│       │   │   ├── PatientController.java
│       │   │   ├── ProfileController.java
│       │   │   └── ReceptionistController.java
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Doctor.java
│       │   │   ├── Patient.java
│       │   │   ├── Receptionist.java
│       │   │   ├── Department.java
│       │   │   ├── Appointment.java
│       │   │   └── Prescription.java
│       │   ├── repository/                               ← JDBC repositories
│       │   └── service/                                  ← Business logic
│       └── resources/
│           ├── application.properties
│           ├── schema.sql                                ← DB schema
│           ├── data.sql                                  ← Seed data
│           ├── static/
│           │   ├── css/styles.css
│           │   └── images/
│           └── templates/
│               ├── login.html
│               ├── register.html
│               ├── admin/
│               ├── doctor/
│               ├── receptionist/
│               └── patient/
├── screenshots/                                          ← App screenshots
├── pom.xml
└── README.md
```

---

## 🌐 API / URL Routes

| Route                          | Role          | Description                       |
|--------------------------------|---------------|-----------------------------------|
| `GET /`                        | Public        | Home / redirect to login          |
| `GET /login`                   | Public        | Login page                        |
| `GET /register`                | Public        | Patient registration page         |
| `POST /register`               | Public        | Create new patient account        |
| `GET /admin/dashboard`         | ADMIN         | Admin overview                    |
| `GET /admin/doctors`           | ADMIN         | Manage doctors                    |
| `GET /admin/patients`          | ADMIN         | View all patients                 |
| `GET /admin/appointments`      | ADMIN         | View all appointments             |
| `GET /admin/departments`       | ADMIN         | Manage departments                |
| `GET /admin/receptionists`     | ADMIN         | Manage receptionists              |
| `GET /doctor/dashboard`        | DOCTOR        | Doctor home                       |
| `GET /doctor/patients`         | DOCTOR        | Doctor's patient list             |
| `GET /doctor/schedule`         | DOCTOR        | Doctor appointment schedule       |
| `GET /doctor/prescription`     | DOCTOR        | Write prescription                |
| `GET /receptionist/dashboard`  | RECEPTIONIST  | Receptionist home                 |
| `GET /receptionist/appointments`| RECEPTIONIST | Manage appointments               |
| `GET /patient/dashboard`       | PATIENT       | Patient home                      |
| `GET /patient/prescriptions`   | PATIENT       | View prescriptions                |
| `GET /patient/medical-records` | PATIENT       | View medical reports              |
| `GET /profile`                 | Any Auth      | View/edit own profile             |
| `GET /logout`                  | Any Auth      | Logout                            |

---

## 🤝 Contributing

Contributions, issues and feature requests are welcome!

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

---

## 📄 License

This project is licensed under the **MIT License**.

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/madannavarputtaraju-debug">madannavarputtaraju-debug</a>
</p>
