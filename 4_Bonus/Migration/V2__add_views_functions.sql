-- Person 6 - View: application_details
-- One row per adoption application with the pet name, species, adopter name,
-- status and date, so the application list can be read without repeating the joins.

DROP VIEW IF EXISTS application_details;

CREATE VIEW application_details AS
SELECT
    a.application_id,
    p.name AS pet_name,
    p.species,
    ad.first_name || ' ' || ad.last_name AS adopter_name,
    a.application_status,
    a.application_date
FROM adoption_application a
JOIN pet p     ON p.pet_id = a.pet_id
JOIN adopter ad ON ad.adopter_id = a.adopter_id;

-- Screenshot: run this and capture the result grid
SELECT * FROM application_details;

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

-- Person 6 - Index: idx_app_status
-- Speeds up filtering and grouping applications by application_status.

DROP INDEX IF EXISTS idx_app_status;

CREATE INDEX idx_app_status ON adoption_application(application_status);

-- Screenshot: run this and capture the result grid
SELECT indexname, tablename
FROM pg_indexes
WHERE tablename = 'adoption_application';

-- Task 7: PL/pgSQL function and stored procedure
-- Pet Adoption Center Management System - Team 108

CREATE OR REPLACE FUNCTION public.count_pet_medical_records(p_pet_id BIGINT)
RETURNS INTEGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_record_count INTEGER;
BEGIN
    SELECT COUNT(*)::INTEGER
      INTO v_record_count
      FROM public.medical_record
     WHERE pet_id = p_pet_id;

    RETURN v_record_count;
END;
$$;

CREATE OR REPLACE PROCEDURE public.submit_adoption_application(
    p_adopter_id BIGINT,
    p_pet_id BIGINT,
    p_staff_id BIGINT
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_pet_status VARCHAR(20);
BEGIN
    SELECT adoption_status
      INTO v_pet_status
      FROM public.pet
     WHERE pet_id = p_pet_id
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Pet ID % does not exist', p_pet_id;
    END IF;

    IF v_pet_status <> 'available' THEN
        RAISE EXCEPTION 'Pet ID % is not available; current status is %',
            p_pet_id, v_pet_status;
    END IF;

    IF NOT EXISTS (
        SELECT 1
          FROM public.adopter
         WHERE adopter_id = p_adopter_id
    ) THEN
        RAISE EXCEPTION 'Adopter ID % does not exist', p_adopter_id;
    END IF;

    IF NOT EXISTS (
        SELECT 1
          FROM public.staff
         WHERE staff_id = p_staff_id
    ) THEN
        RAISE EXCEPTION 'Staff ID % does not exist', p_staff_id;
    END IF;

    INSERT INTO public.adoption_application (
        adopter_id,
        pet_id,
        staff_id,
        application_date,
        application_status
    )
    VALUES (
        p_adopter_id,
        p_pet_id,
        p_staff_id,
        CURRENT_DATE,
        'submitted'
    );

    UPDATE public.pet
       SET adoption_status = 'under_review'
     WHERE pet_id = p_pet_id;
END;
$$;
