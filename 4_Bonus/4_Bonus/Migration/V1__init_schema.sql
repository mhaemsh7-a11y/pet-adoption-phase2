CREATE TABLE pet (
  pet_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  species VARCHAR(50) NOT NULL,
  breed VARCHAR(100),
  birth_date DATE,
  health_status VARCHAR(30) NOT NULL DEFAULT 'unknown',
  adoption_status VARCHAR(20) NOT NULL DEFAULT 'available',
  CONSTRAINT pet_adoption_status_chk
    CHECK (adoption_status IN ('available','under_review','adopted','on_hold')),
  CONSTRAINT pet_health_status_chk
    CHECK (health_status IN ('healthy','needs_treatment','recovering','unknown'))
);

CREATE TABLE adopter (
  adopter_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(80) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  address TEXT NOT NULL
);

CREATE TABLE adopter_phone (
  adopter_id BIGINT NOT NULL,
  phone VARCHAR(30) NOT NULL,
  CONSTRAINT adopter_phone_pk PRIMARY KEY (adopter_id, phone),
  CONSTRAINT adopter_phone_adopter_fk
    FOREIGN KEY (adopter_id) REFERENCES adopter(adopter_id) ON DELETE CASCADE
);

CREATE TABLE staff (
  staff_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(80) NOT NULL,
  role VARCHAR(60) NOT NULL,
  salary NUMERIC(12,2) NOT NULL,
  hire_date DATE NOT NULL,
  CONSTRAINT staff_salary_chk CHECK (salary >= 0)
);

CREATE TABLE medical_record (
  record_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  pet_id BIGINT NOT NULL,
  checkup_date DATE NOT NULL,
  diagnosis TEXT NOT NULL,
  CONSTRAINT medical_record_pet_fk
    FOREIGN KEY (pet_id) REFERENCES pet(pet_id) ON DELETE CASCADE
);

CREATE TABLE medical_record_vaccine (
  record_id BIGINT NOT NULL,
  vaccine_name VARCHAR(120) NOT NULL,
  CONSTRAINT medical_record_vaccine_pk PRIMARY KEY (record_id, vaccine_name),
  CONSTRAINT medical_record_vaccine_record_fk
    FOREIGN KEY (record_id) REFERENCES medical_record(record_id) ON DELETE CASCADE
);

CREATE TABLE adoption_application (
  application_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  adopter_id BIGINT NOT NULL,
  pet_id BIGINT NOT NULL,
  staff_id BIGINT NOT NULL,
  application_date DATE NOT NULL DEFAULT CURRENT_DATE,
  application_status VARCHAR(20) NOT NULL DEFAULT 'submitted',
  CONSTRAINT application_status_chk CHECK (
    application_status IN ('submitted','under_review','approved','rejected','withdrawn','completed')
  ),
  CONSTRAINT application_adopter_fk
    FOREIGN KEY (adopter_id) REFERENCES adopter(adopter_id) ON DELETE RESTRICT,
  CONSTRAINT application_pet_fk
    FOREIGN KEY (pet_id) REFERENCES pet(pet_id) ON DELETE RESTRICT,
  CONSTRAINT application_staff_fk
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE RESTRICT
);

CREATE TABLE staff_cares_for_pet (
  staff_id BIGINT NOT NULL,
  pet_id BIGINT NOT NULL,
  CONSTRAINT staff_cares_for_pet_pk PRIMARY KEY (staff_id, pet_id),
  CONSTRAINT care_staff_fk
    FOREIGN KEY (staff_id) REFERENCES staff(staff_id) ON DELETE CASCADE,
  CONSTRAINT care_pet_fk
    FOREIGN KEY (pet_id) REFERENCES pet(pet_id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX one_active_application_per_pet_uq
  ON adoption_application (pet_id)
  WHERE application_status IN ('submitted','under_review');
CREATE INDEX medical_record_pet_id_idx ON medical_record (pet_id);
CREATE INDEX application_adopter_id_idx ON adoption_application (adopter_id);
CREATE INDEX application_pet_id_idx ON adoption_application (pet_id);
CREATE INDEX application_staff_id_idx ON adoption_application (staff_id);
CREATE INDEX care_pet_id_idx ON staff_cares_for_pet (pet_id);

CREATE VIEW pet_with_age AS
SELECT p.*,
  CASE
    WHEN p.birth_date IS NULL THEN NULL
    ELSE EXTRACT(YEAR FROM AGE(CURRENT_DATE, p.birth_date))::INTEGER
  END AS age_years
FROM pet AS p;
