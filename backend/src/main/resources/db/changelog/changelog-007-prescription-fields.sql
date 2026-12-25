--liquibase formatted sql

--changeset justyna:007-prescription-fields dbms:postgresql
-- Some development databases already have a subset of these columns from Hibernate.
ALTER TABLE prescriptions
    ADD COLUMN IF NOT EXISTS medicine_name varchar(255),
    ADD COLUMN IF NOT EXISTS dosage varchar(255),
    ADD COLUMN IF NOT EXISTS instructions varchar(1000);

-- Keep the original free text and its patient/doctor references intact.
-- Never infer a dose or an appointment from a historical prescription.
ALTER TABLE prescriptions
    ALTER COLUMN patient_id DROP NOT NULL,
    ALTER COLUMN doctor_id DROP NOT NULL,
    ALTER COLUMN prescription_details DROP NOT NULL,
    ADD CONSTRAINT ck_prescription_content CHECK (
        (patient_id IS NOT NULL AND doctor_id IS NOT NULL AND prescription_details IS NOT NULL)
        OR
        (appointment_id IS NOT NULL AND medicine_name IS NOT NULL AND dosage IS NOT NULL)
    );

--changeset justyna:007-user-fields dbms:postgresql
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS address varchar(255),
    ADD COLUMN IF NOT EXISTS pesel varchar(11);

--changeset justyna:007-seed-appointment-enums dbms:postgresql
-- Use the enum values expected by the app without editing applied change sets.
UPDATE appointments SET appointment_type = 'STATIONARY'
WHERE id IN (2001, 2003) AND appointment_type = 'IN_PERSON';
UPDATE appointments SET status = 'CANCELED'
WHERE id = 2003 AND status = 'CANCELLED';
