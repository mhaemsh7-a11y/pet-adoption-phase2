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
