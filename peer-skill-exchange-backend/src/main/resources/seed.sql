-- ============================================================
-- Peer Skill Exchange — Seed Data
-- Run this AFTER the application has started at least once
-- so that JPA has created the tables via ddl-auto=update
--
-- Passwords: all users have password "password123"
-- BCrypt hash of "password123" (strength 12):
-- $2a$12$eImiTXuWVxfM37uY4JANjQ==  <-- placeholder, use the actual hash below
-- ============================================================

-- Clear existing data (for re-seeding)
DELETE FROM sessions;
DELETE FROM session_requests;
DELETE FROM user_skills;
DELETE FROM users;

-- Reset auto-increment
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE user_skills AUTO_INCREMENT = 1;

-- ============================================================
-- USERS
-- BCrypt hash of "password123" with strength 12
-- Generated with: new BCryptPasswordEncoder(12).encode("password123")
-- ============================================================
INSERT INTO users (id, name, email, password_hash, department, bio, availability) VALUES
(1, 'Arjun',   'arjun@test.com',   '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Computer Science',   'DSA and Python enthusiast. Love competitive programming.', 'WEEKDAYS'),
(2, 'Priya',   'priya@test.com',   '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Design',             'UI/UX designer with 2 years of freelancing experience.',  'WEEKENDS'),
(3, 'Rahul',   'rahul@test.com',   '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Data Science',       'Excel wizard and SQL pro. Love turning data into stories.','BOTH'),
(4, 'Sneha',   'sneha@test.com',   '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'English Literature', 'Content creator and public speaking coach.',              'WEEKENDS'),
(5, 'Karthik', 'karthik@test.com', '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Media Studies',      'Photography and video editing are my superpower.',        'BOTH'),
(6, 'Meera',   'meera@test.com',   '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Computer Science',   'Java backend dev — Spring Boot is my second language.',   'WEEKDAYS'),
(7, 'Dev',     'dev@test.com',     '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Computer Science',   'System design geek. Git power user.',                    'BOTH'),
(8, 'Ananya',  'ananya@test.com',  '$2a$12$0UGx1qmjWrAmmUgo0v4kCetdaGKvfC8II9wrVf01ZRwOluXSCZslq', 'Languages',          'French and German tutor — language is my passion.',       'WEEKDAYS');

-- ============================================================
-- USER SKILLS
-- Row format: (user_id, skill, type)  -- type: 'TEACH' or 'LEARN'
-- ============================================================

-- Arjun: teaches Python, DSA, Java  |  wants to learn Figma, Public Speaking
INSERT INTO user_skills (user_id, skill, type) VALUES
(1, 'Python',          'TEACH'),
(1, 'DSA',             'TEACH'),
(1, 'Java',            'TEACH'),
(1, 'Figma',           'LEARN'),
(1, 'Public Speaking', 'LEARN');

-- Priya: teaches Figma, Canva, UI Design  |  wants to learn Python, Excel
INSERT INTO user_skills (user_id, skill, type) VALUES
(2, 'Figma',      'TEACH'),
(2, 'Canva',      'TEACH'),
(2, 'UI Design',  'TEACH'),
(2, 'Python',     'LEARN'),
(2, 'Excel',      'LEARN');

-- Rahul: teaches Excel, SQL, Data Analysis  |  wants to learn Java, DSA
INSERT INTO user_skills (user_id, skill, type) VALUES
(3, 'Excel',         'TEACH'),
(3, 'SQL',           'TEACH'),
(3, 'Data Analysis', 'TEACH'),
(3, 'Java',          'LEARN'),
(3, 'DSA',           'LEARN');

-- Sneha: teaches Public Speaking, Content Writing  |  wants to learn Python, Figma
INSERT INTO user_skills (user_id, skill, type) VALUES
(4, 'Public Speaking',  'TEACH'),
(4, 'Content Writing',  'TEACH'),
(4, 'Python',           'LEARN'),
(4, 'Figma',            'LEARN');

-- Karthik: teaches Photography, Video Editing  |  wants to learn SQL, Java
INSERT INTO user_skills (user_id, skill, type) VALUES
(5, 'Photography',   'TEACH'),
(5, 'Video Editing', 'TEACH'),
(5, 'SQL',           'LEARN'),
(5, 'Java',          'LEARN');

-- Meera: teaches Java, Spring Boot  |  wants to learn DSA, System Design
INSERT INTO user_skills (user_id, skill, type) VALUES
(6, 'Java',          'TEACH'),
(6, 'Spring Boot',   'TEACH'),
(6, 'DSA',           'LEARN'),
(6, 'System Design', 'LEARN');

-- Dev: teaches System Design, Git  |  wants to learn Python, Figma
INSERT INTO user_skills (user_id, skill, type) VALUES
(7, 'System Design', 'TEACH'),
(7, 'Git',           'TEACH'),
(7, 'Python',        'LEARN'),
(7, 'Figma',         'LEARN');

-- Ananya: teaches French, German  |  wants to learn Java, SQL
INSERT INTO user_skills (user_id, skill, type) VALUES
(8, 'French',  'TEACH'),
(8, 'German',  'TEACH'),
(8, 'Java',    'LEARN'),
(8, 'SQL',     'LEARN');

-- ============================================================
-- VERIFICATION QUERY
-- When Arjun (id=1) calls GET /api/matches:
-- Expected: Priya (Figma match), Sneha (Public Speaking match)
-- Also: Dev (teaches nothing Arjun wants... wait, no — Arjun wants Figma)
--       Dev wants Figma but doesn't teach it. Priya teaches Figma ✓
--
-- To verify manually:
-- SELECT skill FROM user_skills WHERE user_id = 1 AND type = 'LEARN';
-- → Figma, Public Speaking
--
-- SELECT DISTINCT u.name, us.skill FROM users u
-- JOIN user_skills us ON us.user_id = u.id AND us.type = 'TEACH'
-- WHERE us.skill IN ('Figma','Public Speaking') AND u.id != 1;
-- → Priya (Figma), Sneha (Public Speaking)
-- ============================================================
