-- =====================================================================
-- Development Sample Data Script (Non-Production)
-- Note: Master reference data (departments, categories, settings) is
-- also idempotently seeded on startup in dev profile via DataSeeder.
-- =====================================================================

USE online_complaint_management;

-- Academic Departments
INSERT IGNORE INTO academic_departments (code, name, active) VALUES
('CSE', 'Computer Science & Engineering', TRUE),
('ECE', 'Electronics & Communication Engineering', TRUE),
('EEE', 'Electrical & Electronics Engineering', TRUE),
('MECH', 'Mechanical Engineering', TRUE),
('CIVIL', 'Civil Engineering', TRUE),
('IT', 'Information Technology', TRUE),
('MBA', 'Master of Business Administration', TRUE),
('MCA', 'Master of Computer Applications', TRUE);

-- Complaint-Handling Departments
INSERT IGNORE INTO departments (code, name, description, default_sla_hours, active) VALUES
('ELEC', 'Electrical Maintenance', 'Power, lighting, fans, AC, and electrical fixtures', 48, TRUE),
('CIVIL', 'Civil Maintenance', 'Plumbing, carpentry, classroom furniture, and building repairs', 72, TRUE),
('IT', 'IT Support', 'Wi-Fi, campus network, computer labs, and projector systems', 24, TRUE),
('HOSTEL', 'Hostel Administration', 'Hostel rooms, water supply, and residential facilities', 48, TRUE),
('TRANS', 'Transport Department', 'College buses, routes, and parking facilities', 48, TRUE),
('LIB', 'Library Department', 'Library books, reading rooms, and digital resources', 72, TRUE),
('ACAD', 'Academic Department', 'Timetables, exams, and academic records', 72, TRUE),
('ADMIN', 'Administration', 'Certificates, fees, ID cards, and general administration', 72, TRUE),
('HOUSE', 'Housekeeping', 'Campus sanitation, waste management, and cleanliness', 24, TRUE),
('SEC', 'Security', 'Campus safety, gate access, and CCTV', 12, TRUE),
('CANT', 'Canteen Management', 'Food quality, hygiene, and canteen facilities', 24, TRUE);
