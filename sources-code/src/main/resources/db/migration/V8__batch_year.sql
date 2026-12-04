ALTER TABLE batches ADD COLUMN batch_year INT NULL;

CREATE ALIAS IF NOT EXISTS DROP_BATCH_NAME_UNIQUE FOR "jjcet.attendance.AttendanceSystemApplication.dropBatchUniqueConstraints";

CALL DROP_BATCH_NAME_UNIQUE();
DROP ALIAS DROP_BATCH_NAME_UNIQUE;

ALTER TABLE batches ADD CONSTRAINT uk_batch_name_year UNIQUE (batch_name, batch_year);
