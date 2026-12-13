-- Person 6 - Materialized View: pet_stats
-- Number of pets per species and adoption status, stored on disk and refreshed
-- on demand, which is what a summary report needs.

DROP MATERIALIZED VIEW IF EXISTS pet_stats;

CREATE MATERIALIZED VIEW pet_stats AS
SELECT
    species,
    adoption_status,
    COUNT(*) AS total_pets
FROM pet
GROUP BY species, adoption_status;

-- Screenshot: run this and capture the result grid
SELECT * FROM pet_stats;

-- After data changes:
-- REFRESH MATERIALIZED VIEW pet_stats;
