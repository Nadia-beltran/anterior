-- V1: modelo de datos base del dominio (core-models / C-02)

CREATE EXTENSION IF NOT EXISTS btree_gist;

-- clinic
CREATE TABLE clinic (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(60) NOT NULL UNIQUE,
    timezone VARCHAR(40) NOT NULL DEFAULT 'America/Argentina/Buenos_Aires',
    cancellation_hours INT NOT NULL DEFAULT 24,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

-- professional
CREATE TABLE professional (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    full_name VARCHAR(120) NOT NULL,
    license_number VARCHAR(40),
    color VARCHAR(7),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

-- chair
CREATE TABLE chair (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    name VARCHAR(60) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    UNIQUE (clinic_id, name)
);

-- service
CREATE TABLE service (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    name VARCHAR(120) NOT NULL,
    duration_minutes INT NOT NULL CHECK (duration_minutes BETWEEN 5 AND 480),
    price NUMERIC(12,2),
    requires_deposit BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

-- patient
CREATE TABLE patient (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    dni VARCHAR(15) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(160),
    birth_date DATE,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    UNIQUE (clinic_id, dni)
);

-- app_user
CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('RECEPTION','DENTIST')),
    professional_id UUID REFERENCES professional(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CHECK (role <> 'DENTIST' OR professional_id IS NOT NULL)
);

-- working_hours
CREATE TABLE working_hours (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    professional_id UUID NOT NULL REFERENCES professional(id),
    weekday SMALLINT NOT NULL CHECK (weekday BETWEEN 1 AND 7),
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CHECK (start_time < end_time),
    UNIQUE (professional_id, weekday, start_time)
);

-- schedule_block
CREATE TABLE schedule_block (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    professional_id UUID REFERENCES professional(id),
    chair_id UUID REFERENCES chair(id),
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    reason VARCHAR(160),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CHECK (start_at < end_at),
    CHECK (professional_id IS NOT NULL OR chair_id IS NOT NULL)
);

-- appointment
CREATE TABLE appointment (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    patient_id UUID NOT NULL REFERENCES patient(id),
    professional_id UUID NOT NULL REFERENCES professional(id),
    chair_id UUID NOT NULL REFERENCES chair(id),
    service_id UUID NOT NULL REFERENCES service(id),
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED','CONFIRMED','IN_PROGRESS','COMPLETED','CANCELLED','NO_SHOW')),
    origin VARCHAR(20) NOT NULL CHECK (origin IN ('PUBLIC','RECEPTION')),
    created_by UUID REFERENCES app_user(id),
    cancellation_reason VARCHAR(200),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CHECK (start_at < end_at)
);

CREATE INDEX idx_appointment_professional ON appointment (professional_id, start_at, end_at);
CREATE INDEX idx_appointment_chair ON appointment (chair_id, start_at, end_at);

ALTER TABLE appointment
    ADD CONSTRAINT no_overlap_professional
    EXCLUDE USING gist (
        professional_id WITH =,
        tstzrange(start_at, end_at) WITH &&
    )
    WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS'));

ALTER TABLE appointment
    ADD CONSTRAINT no_overlap_chair
    EXCLUDE USING gist (
        chair_id WITH =,
        tstzrange(start_at, end_at) WITH &&
    )
    WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS'));

-- audit_event
CREATE TABLE audit_event (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL REFERENCES clinic(id),
    entity VARCHAR(40) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(20) NOT NULL CHECK (action IN ('CREATE','RESCHEDULE','CANCEL','STATUS_CHANGE','UPDATE')),
    actor_id UUID REFERENCES app_user(id),
    before_json JSONB,
    after_json JSONB,
    occurred_at TIMESTAMPTZ NOT NULL
);
