-- Full Dispensary Management System — PostgreSQL schema
-- This script is idempotent: it can be run multiple times safely.
-- It is executed automatically on application startup (see DBConnection / DispensaryService).

CREATE TABLE IF NOT EXISTS patients (
    id              SERIAL PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    age             INTEGER      NOT NULL CHECK (age >= 0),
    gender          VARCHAR(10)  NOT NULL,
    phone           VARCHAR(30),
    address         VARCHAR(255),
    medical_history TEXT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS doctors (
    id             SERIAL PRIMARY KEY,
    name           VARCHAR(120) NOT NULL,
    specialization VARCHAR(120),
    phone          VARCHAR(30),
    email          VARCHAR(120),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS medicines (
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(120)  NOT NULL,
    manufacturer VARCHAR(120),
    batch_no     VARCHAR(60),
    price        NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    quantity     INTEGER       NOT NULL CHECK (quantity >= 0),
    expiry_date  DATE,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS appointments (
    id               SERIAL PRIMARY KEY,
    patient_id       INTEGER     NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
    doctor_id        INTEGER     NOT NULL REFERENCES doctors(id) ON DELETE CASCADE,
    appointment_date TIMESTAMP   NOT NULL,
    reason           VARCHAR(255),
    status           VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bills (
    id           SERIAL PRIMARY KEY,
    patient_id   INTEGER       NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
    total_amount NUMERIC(10,2) NOT NULL DEFAULT 0,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bill_items (
    id          SERIAL PRIMARY KEY,
    bill_id     INTEGER       NOT NULL REFERENCES bills(id) ON DELETE CASCADE,
    medicine_id INTEGER       NOT NULL REFERENCES medicines(id),
    quantity    INTEGER       NOT NULL CHECK (quantity > 0),
    unit_price  NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    subtotal    NUMERIC(10,2) NOT NULL CHECK (subtotal >= 0)
);

CREATE INDEX IF NOT EXISTS idx_appointments_patient ON appointments(patient_id);
CREATE INDEX IF NOT EXISTS idx_appointments_doctor  ON appointments(doctor_id);
CREATE INDEX IF NOT EXISTS idx_bill_items_bill       ON bill_items(bill_id);
