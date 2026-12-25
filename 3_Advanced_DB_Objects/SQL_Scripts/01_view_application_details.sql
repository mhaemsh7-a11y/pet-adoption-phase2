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
