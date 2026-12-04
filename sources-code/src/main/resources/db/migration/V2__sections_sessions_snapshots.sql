ALTER TABLE departments ADD COLUMN short_name VARCHAR(20);

UPDATE departments SET short_name = department_code WHERE short_name IS NULL;

CREATE TABLE teacher_section_access (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES teachers(id),
    section_id BIGINT NOT NULL REFERENCES sections(id),
    CONSTRAINT uk_teacher_section UNIQUE (teacher_id, section_id)
);

INSERT INTO teacher_section_access (teacher_id, section_id)
SELECT t.id, s.id
FROM teachers t
JOIN sections s ON s.department_id = t.department_id
WHERE t.department_id IS NOT NULL;

CREATE TABLE teacher_session_access (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES teachers(id),
    session_code VARCHAR(10) NOT NULL,
    CONSTRAINT uk_teacher_session UNIQUE (teacher_id, session_code)
);

INSERT INTO teacher_session_access (teacher_id, session_code)
SELECT t.id, code FROM teachers t, (
    SELECT 'FN' AS code UNION ALL SELECT 'AN' UNION ALL SELECT 'EN'
) codes;

CREATE TABLE sessions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_code VARCHAR(10) NOT NULL UNIQUE,
    label        VARCHAR(50) NOT NULL,
    start_time   TIME NOT NULL,
    end_time     TIME NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED'))
);

INSERT INTO sessions (session_code, label, start_time, end_time) VALUES
    ('FN', 'Forenoon',  '09:00:00', '12:30:00'),
    ('AN', 'Afternoon', '13:30:00', '16:30:00'),
    ('EV', 'Evening',   '17:00:00', '19:00:00');

ALTER TABLE attendance DROP CONSTRAINT chk_session_status;

UPDATE attendance           SET session      = 'EV' WHERE session      = 'EN';
UPDATE attendance_unlocks   SET session      = 'EV' WHERE session      = 'EN';
UPDATE attendance_sessions  SET session_name = 'EV' WHERE session_name = 'EN';
UPDATE teacher_session_access SET session_code = 'EV' WHERE session_code = 'EN';

ALTER TABLE attendance ADD CONSTRAINT chk_session_status
    CHECK (session IN ('FN','AN','EV') AND status IN ('P','A','OD'));

ALTER TABLE attendance ADD COLUMN section_id_snapshot BIGINT REFERENCES sections(id);

UPDATE attendance a
SET section_id_snapshot = (SELECT s.section_id FROM students s WHERE s.id = a.student_id);

ALTER TABLE attendance ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
