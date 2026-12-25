-- Person 6 - Index: idx_app_status
-- Speeds up filtering and grouping applications by application_status.

DROP INDEX IF EXISTS idx_app_status;

CREATE INDEX idx_app_status ON adoption_application(application_status);

-- Screenshot: run this and capture the result grid
SELECT indexname, tablename
FROM pg_indexes
WHERE tablename = 'adoption_application';
