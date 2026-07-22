-- =========================================================
-- PostgreSQL Schema for Educational Leitner Application
-- Database Setup for Liara.ir & PostgreSQL
-- =========================================================

-- 1. Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('STUDENT', 'TEACHER')),
    grade VARCHAR(50) DEFAULT 'پایه اول',
    teaching_subject VARCHAR(100) DEFAULT '',
    score INT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Create Questions Table
CREATE TABLE IF NOT EXISTS questions (
    id VARCHAR(50) PRIMARY KEY,
    question_text TEXT NOT NULL,
    answer_text TEXT NOT NULL,
    grade VARCHAR(50) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    box_number INT DEFAULT 1 CHECK (box_number BETWEEN 1 AND 5),
    created_by_id VARCHAR(50) REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. Create Student Card Progress Table
CREATE TABLE IF NOT EXISTS student_card_progress (
    id SERIAL PRIMARY KEY,
    student_id VARCHAR(50) REFERENCES users(id) ON DELETE CASCADE,
    question_id VARCHAR(50) REFERENCES questions(id) ON DELETE CASCADE,
    box_number INT DEFAULT 1 CHECK (box_number BETWEEN 1 AND 5),
    last_reviewed_at BIGINT DEFAULT 0,
    next_review_at BIGINT DEFAULT 0,
    UNIQUE(student_id, question_id)
);

-- 4. Create Activity Logs Table
CREATE TABLE IF NOT EXISTS activity_logs (
    id VARCHAR(50) PRIMARY KEY,
    student_id VARCHAR(50) REFERENCES users(id) ON DELETE CASCADE,
    question_id VARCHAR(50) REFERENCES questions(id) ON DELETE CASCADE,
    is_correct BOOLEAN NOT NULL,
    timestamp BIGINT NOT NULL,
    box_from INT NOT NULL,
    box_to INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. Create Teacher Feedbacks Table
CREATE TABLE IF NOT EXISTS teacher_feedbacks (
    id VARCHAR(50) PRIMARY KEY,
    student_id VARCHAR(50) REFERENCES users(id) ON DELETE CASCADE,
    teacher_name VARCHAR(150) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    grade_assigned VARCHAR(50) DEFAULT '',
    created_at BIGINT NOT NULL
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_questions_grade ON questions(grade);
CREATE INDEX IF NOT EXISTS idx_activity_logs_student ON activity_logs(student_id);
CREATE INDEX IF NOT EXISTS idx_feedbacks_student ON teacher_feedbacks(student_id);

-- Initial Seed Data
INSERT INTO users (id, username, password_hash, full_name, role, grade, score)
VALUES
  ('STU-10001', 'student1', '$2a$10$wE4S49zD11h4A7eE2M8G3.9cZkX1H2I3J4K5L6M7N8O9P0Q1R2S3T4U5V6', 'دانش‌آموز علی رضایی', 'STUDENT', 'پایه دوازدهم', 120),
  ('TCH-10001', 'teacher1', '$2a$10$wE4S49zD11h4A7eE2M8G3.9cZkX1H2I3J4K5L6M7N8O9P0Q1R2S3T4U5V6', 'استاد محمد حسینی', 'TEACHER', 'پایه دوازدهم', 0)
ON CONFLICT (username) DO NOTHING;

INSERT INTO questions (id, question_text, answer_text, grade, subject, box_number)
VALUES
  ('q_g12_1', 'مشتق تابع f(x) = xⁿ در حسابان چیست؟', 'پاسخ: f''(x) = n × xⁿ⁻¹', 'پایه دوازدهم', 'ریاضی', 1),
  ('q_g12_2', 'رابطه هم‌ارزی جرم و انرژی اینشتین چیست؟', 'پاسخ: E = m × c²', 'پایه دوازدهم', 'فیزیک', 1),
  ('q_g12_3', 'فرمول فتوسنتز در زیست‌شناسی چیست؟', 'واکنش: 6CO₂ + 6H₂O + نور → C₆H₁₂O₆ + 6O₂', 'پایه دوازدهم', 'زیست‌شناسی', 1)
ON CONFLICT (id) DO NOTHING;
