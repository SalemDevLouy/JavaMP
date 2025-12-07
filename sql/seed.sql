-- CloudMP University Management System - Seed Data

INSERT INTO users (full_name, email, password, role, status) VALUES
('Super Admin', 'admin@example.com', 'admin123', 'Administrateur', 'approved'),
('Dr. Ahmed Hassan', 'ahmed.hassan@university.com', 'teacher123', 'Enseignant', 'approved'),
('Dr. Sarah Martin', 'sarah.martin@university.com', 'teacher123', 'Enseignant', 'approved'),
('Mohamed Ali', 'mohamed.ali@university.com', 'student123', 'Etudiant', 'approved'),
('Fatima Zahra', 'fatima.zahra@university.com', 'student123', 'Etudiant', 'approved'),
('Omar Slimani', 'omar.slimani@university.com', 'manager123', 'Gestionnaire', 'approved'),
('Karim Bennani', 'karim.bennani@university.com', 'worker123', 'Travailleur', 'approved'),
('Jane Doe', 'jane.doe@example.com', 'password', 'Etudiant', 'pending')
ON CONFLICT (email) DO NOTHING;

INSERT INTO departments (name, code, description, manager_id) VALUES
('Computer Science', 'CS', 'Department of Computer Science', (SELECT id FROM users WHERE email='omar.slimani@university.com')),
('Mathematics', 'MATH', 'Department of Mathematics', (SELECT id FROM users WHERE email='omar.slimani@university.com')),
('Physics', 'PHYS', 'Department of Physics', (SELECT id FROM users WHERE email='omar.slimani@university.com'))
ON CONFLICT (code) DO NOTHING;

INSERT INTO courses (name, code, department_id, teacher_id, credits, max_students, description) VALUES
('Introduction to Programming', 'CS101', (SELECT id FROM departments WHERE code='CS'), (SELECT id FROM users WHERE email='ahmed.hassan@university.com'), 3, 30, 'Learn Java programming'),
('Data Structures', 'CS201', (SELECT id FROM departments WHERE code='CS'), (SELECT id FROM users WHERE email='ahmed.hassan@university.com'), 4, 25, 'Advanced data structures'),
('Calculus I', 'MATH101', (SELECT id FROM departments WHERE code='MATH'), (SELECT id FROM users WHERE email='sarah.martin@university.com'), 4, 35, 'Differential calculus'),
('Linear Algebra', 'MATH201', (SELECT id FROM departments WHERE code='MATH'), (SELECT id FROM users WHERE email='sarah.martin@university.com'), 3, 30, 'Vectors and matrices')
ON CONFLICT (code) DO NOTHING;

INSERT INTO enrollments (student_id, course_id, status, grade) VALUES
((SELECT id FROM users WHERE email='mohamed.ali@university.com'), (SELECT id FROM courses WHERE code='CS101'), 'completed', 15.5),
((SELECT id FROM users WHERE email='mohamed.ali@university.com'), (SELECT id FROM courses WHERE code='CS201'), 'active', NULL),
((SELECT id FROM users WHERE email='fatima.zahra@university.com'), (SELECT id FROM courses WHERE code='CS101'), 'active', NULL),
((SELECT id FROM users WHERE email='fatima.zahra@university.com'), (SELECT id FROM courses WHERE code='MATH101'), 'active', NULL),
((SELECT id FROM users WHERE email='jane.doe@example.com'), (SELECT id FROM courses WHERE code='CS101'), 'active', NULL)
ON CONFLICT (student_id, course_id) DO NOTHING;

INSERT INTO classrooms (name, building, capacity, equipment, status, managed_by) VALUES
('Room A101', 'Building A', 40, 'Projector, Whiteboard, AC', 'available', (SELECT id FROM users WHERE email='karim.bennani@university.com')),
('Lab B201', 'Building B', 30, 'Computers, Projector, AC', 'available', (SELECT id FROM users WHERE email='karim.bennani@university.com')),
('Room C301', 'Building C', 50, 'Smart Board, Projector, AC', 'available', (SELECT id FROM users WHERE email='karim.bennani@university.com'))
ON CONFLICT DO NOTHING;

INSERT INTO schedules (course_id, classroom_id, day_of_week, start_time, end_time) VALUES
((SELECT id FROM courses WHERE code='CS101'), (SELECT id FROM classrooms WHERE name='Lab B201'), 'Monday', '08:00', '10:00'),
((SELECT id FROM courses WHERE code='CS101'), (SELECT id FROM classrooms WHERE name='Lab B201'), 'Wednesday', '08:00', '10:00'),
((SELECT id FROM courses WHERE code='CS201'), (SELECT id FROM classrooms WHERE name='Lab B201'), 'Tuesday', '10:00', '12:00'),
((SELECT id FROM courses WHERE code='MATH101'), (SELECT id FROM classrooms WHERE name='Room A101'), 'Monday', '10:00', '12:00')
ON CONFLICT DO NOTHING;

INSERT INTO announcements (title, content, author_id, target_audience, priority) VALUES
('Welcome to New Semester', 'Welcome all students!', (SELECT id FROM users WHERE email='admin@example.com'), 'students', 'high'),
('Faculty Meeting', 'Meeting Friday 2PM', (SELECT id FROM users WHERE email='admin@example.com'), 'teachers', 'normal'),
('Maintenance Schedule', 'Building B maintenance', (SELECT id FROM users WHERE email='admin@example.com'), 'workers', 'normal')
ON CONFLICT DO NOTHING;

INSERT INTO tasks (title, description, assigned_to, assigned_by, classroom_id, status, priority, due_date) VALUES
('Check AC in Lab B201', 'AC not working properly', (SELECT id FROM users WHERE email='karim.bennani@university.com'), (SELECT id FROM users WHERE email='admin@example.com'), (SELECT id FROM classrooms WHERE name='Lab B201'), 'pending', 'high', CURRENT_DATE + INTERVAL '2 days'),
('Clean Room A101', 'Deep cleaning required', (SELECT id FROM users WHERE email='karim.bennani@university.com'), (SELECT id FROM users WHERE email='admin@example.com'), (SELECT id FROM classrooms WHERE name='Room A101'), 'pending', 'normal', CURRENT_DATE + INTERVAL '5 days')
ON CONFLICT DO NOTHING;

INSERT INTO attendance (enrollment_id, attendance_date, status, notes)
SELECT e.id, CURRENT_DATE - INTERVAL '7 days', 'present', 'Regular attendance'
FROM enrollments e WHERE e.status = 'active' LIMIT 5
ON CONFLICT DO NOTHING;
