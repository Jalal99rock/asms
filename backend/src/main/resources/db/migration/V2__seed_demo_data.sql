-- Demo class
INSERT INTO classes (id, name, description) VALUES
    (1, 'Class 10 - Section A', 'Demo class for evaluation purposes');

-- Demo subjects
INSERT INTO subjects (id, name, class_id) VALUES
    (1, 'Mathematics', 1),
    (2, 'Physics', 1);

-- Demo users
-- Admin      -> admin@asms.com    / Admin@123
-- Teacher    -> teacher@asms.com  / Teacher@123
-- Student    -> student@asms.com  / Student@123
INSERT INTO users (id, full_name, email, password_hash, role, is_active, class_id) VALUES
    (1, 'System Admin',   'admin@asms.com',   '$2b$10$VAwG1bDaXEBXoHtSkTE72Oub/2k.UM6dzAX/lruTKf1U6QYfUWktm', 'ADMIN',   TRUE, NULL),
    (2, 'Jane Teacher',   'teacher@asms.com', '$2b$10$Ai85.wMqdUXFIj0QbQlN3O2KXWdsyQD7HqrYy3d/SwQtP8zYzO9py', 'TEACHER', TRUE, NULL),
    (3, 'John Student',   'student@asms.com', '$2b$10$wd31CW9.0qIhK973XtxJ3.ymwSnhiANfaGPyxJjVHAlEAr7o6q.Wa', 'STUDENT', TRUE, 1);

-- Assign teacher to subjects
INSERT INTO teacher_subject_assignments (teacher_id, subject_id) VALUES
    (2, 1),
    (2, 2);

-- Restart sequences past the seeded ids
SELECT setval('classes_id_seq', 1, true);
SELECT setval('subjects_id_seq', 2, true);
SELECT setval('users_id_seq', 3, true);

