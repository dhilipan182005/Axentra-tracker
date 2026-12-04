ALTER TABLE attendance ADD COLUMN IF NOT EXISTS is_demo_temp BOOLEAN NOT NULL DEFAULT FALSE;
CREATE INDEX IF NOT EXISTS idx_attendance_demo_temp ON attendance(is_demo_temp);
