-- El bloqueo mantiene estable el preflight hasta instalar ambas restricciones.
LOCK TABLE appointment IN ACCESS EXCLUSIVE MODE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM appointment a
        JOIN appointment b ON a.id <> b.id
            AND (a.professional_id = b.professional_id OR a.chair_id = b.chair_id)
            AND tstzrange(a.start_at, a.end_at) && tstzrange(b.start_at, b.end_at)
        WHERE a.status = 'NO_SHOW'
          AND b.status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS', 'NO_SHOW')
    ) THEN
        RAISE EXCEPTION 'V3: existen solapamientos de turnos NO_SHOW por profesional o sillon'
            USING HINT = 'Ejecute el preflight de solo lectura del handoff C-05 y resuelva los cruces antes de reintentar.';
    END IF;
END
$$;

ALTER TABLE appointment
    DROP CONSTRAINT no_overlap_professional,
    DROP CONSTRAINT no_overlap_chair,
    ADD CONSTRAINT no_overlap_professional
        EXCLUDE USING gist (professional_id WITH =, tstzrange(start_at, end_at) WITH &&)
        WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS', 'NO_SHOW')),
    ADD CONSTRAINT no_overlap_chair
        EXCLUDE USING gist (chair_id WITH =, tstzrange(start_at, end_at) WITH &&)
        WHERE (status IN ('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS', 'NO_SHOW'));
