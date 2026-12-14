-- ScholarBridge database: discovery, eligibility checking and bookmarks only.
-- There is intentionally NO applications table or application-tracking feature.
CREATE DATABASE IF NOT EXISTS scholarbridge;
USE scholarbridge;

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    course VARCHAR(60) NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    annual_income DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS scholarships (
    scholarship_id INT PRIMARY KEY AUTO_INCREMENT,
    scholarship_name VARCHAR(150) NOT NULL,
    provider VARCHAR(100),
    course VARCHAR(50) DEFAULT 'Any',
    min_percentage DECIMAL(5,2) DEFAULT 0,
    max_family_income DECIMAL(12,2) DEFAULT 999999999,
    amount DECIMAL(10,2) DEFAULT 0,
    deadline DATE
);

CREATE TABLE IF NOT EXISTS saved_scholarships (
    saved_id INT PRIMARY KEY AUTO_INCREMENT,
    student_email VARCHAR(160) NOT NULL,
    scholarship_id INT NOT NULL,
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_saved_item (student_email, scholarship_id),
    CONSTRAINT fk_saved_scholarship FOREIGN KEY (scholarship_id)
        REFERENCES scholarships(scholarship_id) ON DELETE CASCADE
);

-- Insert sample records only when that scholarship name is not already present.
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Need Based Scholarship', 'Education Support Trust', 'B.Tech', 60, 300000, 25000, '2027-04-15'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Need Based Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Engineering Talent Scholarship', 'Tech Education Foundation', 'B.Tech', 80, 800000, 30000, '2027-02-28'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Engineering Talent Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Financial Assistance Scholarship', 'Student Welfare Foundation', 'B.Tech', 50, 250000, 20000, '2027-05-30'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Financial Assistance Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Bright Future Scholarship', 'Bright Future Trust', 'B.Tech', 75, 500000, 35000, '2027-04-30'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Bright Future Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'First Year Student Scholarship', 'University Support Program', 'B.Tech', 70, 700000, 15000, '2027-03-20'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='First Year Student Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Women in Technology Scholarship', 'Women Tech Foundation', 'B.Tech', 75, 800000, 45000, '2027-04-10'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Women in Technology Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Student Achievement Scholarship', 'Academic Development Trust', 'B.Tech', 85, 1000000, 30000, '2027-05-15'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Student Achievement Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'General Student Scholarship', 'National Student Fund', 'B.Tech', 60, 600000, 10000, '2027-06-30'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='General Student Scholarship');
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Merit Excellence Scholarship', 'ScholarBridge Foundation', 'B.Tech', 95, 400000, 50000, '2027-03-31'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Merit Excellence Scholarship' AND min_percentage=95);
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Merit Excellence Scholarship', 'ScholarBridge Foundation', 'B.Tech', 97, 400000, 50000, '2027-03-31'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Merit Excellence Scholarship' AND min_percentage=97);
INSERT INTO scholarships (scholarship_name, provider, course, min_percentage, max_family_income, amount, deadline)
SELECT 'Academic Excellence Award', 'National Education Society', 'B.Tech', 85, 1200000, 40000, '2027-03-15'
WHERE NOT EXISTS (SELECT 1 FROM scholarships WHERE scholarship_name='Academic Excellence Award');


-- Keep the sample catalogue useful for different degree programmes.
UPDATE scholarships SET course='B.Tech' WHERE scholarship_name IN
('Need Based Scholarship', 'Engineering Talent Scholarship', 'Women in Technology Scholarship');
UPDATE scholarships SET course='BCA' WHERE scholarship_name IN
('Financial Assistance Scholarship', 'First Year Student Scholarship', 'General Student Scholarship');
UPDATE scholarships SET course='B.Sc' WHERE scholarship_name IN
('Bright Future Scholarship', 'Student Achievement Scholarship', 'Academic Excellence Award');
UPDATE scholarships SET course='M.Sc' WHERE scholarship_name='Merit Excellence Scholarship';
