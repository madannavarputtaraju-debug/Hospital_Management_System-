-- Initial Data for Hospital Management System

USE hospital_db;

-- Departments
INSERT IGNORE INTO departments (id, name, description) VALUES 
(1, 'Cardiology', 'Heart and blood vessel related issues'),
(2, 'Neurology', 'Brain and nervous system related issues'),
(3, 'Pediatrics', 'Children and infant healthcare'),
(4, 'Orthopedics', 'Bone and muscle related issues'),
(5, 'Dermatology', 'Skin related issues');

-- Users
INSERT IGNORE INTO users (id, username, password, full_name, email, phone, role) VALUES 
(1, 'admin', 'password', 'System Administrator', 'admin@carepoint.com', '1234567890', 'ADMIN'),
(2, 'dr.arjun', 'password', 'Dr. Arjun Mehta', 'arjun.mehta@carepoint.com', '9876543210', 'DOCTOR'),
(3, 'dr.sarah', 'password', 'Dr. Sarah Wilson', 'sarah.wilson@carepoint.com', '9876543211', 'DOCTOR'),
(4, 'priya.sharma', 'password', 'Priya Sharma', 'priya.sharma@carepoint.com', '9876543212', 'RECEPTIONIST'),
(5, 'rahul.verma', 'password', 'Rahul Verma', 'rahul.verma@gmail.com', '9876543213', 'PATIENT');

-- Doctors Detail
INSERT IGNORE INTO doctors (id, user_id, department_id, specialization, experience, consultation_fee) VALUES 
(1, 2, 1, 'Senior Cardiologist', 15, 800.00),
(2, 3, 2, 'Consultant Neurologist', 10, 750.00);

-- Patients Detail
INSERT IGNORE INTO patients (id, user_id, dob, gender, blood_group, address) VALUES 
(1, 5, '1988-08-22', 'Male', 'A+', 'Flat 402, Skyline Apartments, Mumbai');

-- Receptionists Detail
INSERT IGNORE INTO receptionists (id, user_id, shift_time) VALUES 
(1, 4, 'Day Shift (9 AM - 5 PM)');

-- Appointments
INSERT IGNORE INTO appointments (id, patient_id, doctor_id, appointment_date, appointment_time, status, reason) VALUES 
(1, 1, 1, '2026-05-15', '10:30:00', 'APPROVED', 'Post-surgery follow-up');

-- Prescriptions
INSERT IGNORE INTO prescriptions (id, appointment_id, doctor_id, patient_id, diagnosis, medicines, instructions, date) VALUES 
(1, 1, 1, 1, 'Recovering well from minor arrhythmia', 'Atorvastatin 20mg, Aspirin 75mg', 'Take Atorvastatin at night after dinner', '2026-05-15 11:00:00');
