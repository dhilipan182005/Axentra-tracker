CREATE TABLE batch_department (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id      BIGINT NOT NULL REFERENCES batches(id),
    department_id BIGINT NOT NULL REFERENCES departments(id),
    CONSTRAINT uk_batch_department UNIQUE (batch_id, department_id)
);

CREATE TABLE student_batch (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES students(id),
    batch_id   BIGINT NOT NULL REFERENCES batches(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_batch UNIQUE (student_id, batch_id)
);

INSERT INTO batch_department (batch_id, department_id)
SELECT id, department_id FROM batches WHERE department_id IS NOT NULL;

INSERT INTO student_batch (student_id, batch_id)
SELECT id, batch_id FROM students WHERE batch_id IS NOT NULL;

ALTER TABLE batches ADD COLUMN note VARCHAR(500);

ALTER TABLE batches DROP COLUMN department_id;
ALTER TABLE batches DROP COLUMN start_year;
ALTER TABLE batches DROP COLUMN end_year;

ALTER TABLE students ALTER COLUMN batch_id SET NULL;

ALTER TABLE attendance DROP CONSTRAINT IF EXISTS fk_attendance_batch;
ALTER TABLE attendance DROP COLUMN batch_id;
