# Full Dispensary Management System

A console-based **Dispensary / Hospital Pharmacy Management System** built with
**Java 17**, **JDBC** and **PostgreSQL**. It manages patients, doctors,
medicine stock, appointments and billing, and demonstrates the four core OOP
pillars (encapsulation, inheritance, polymorphism, abstraction).

## Features

Core (implemented and working):

- **Patients** — full CRUD plus a per-patient view that shows medical-history notes and appointment history.
- **Doctors** — full CRUD.
- **Medicines / stock** — full CRUD with price, quantity, batch number and expiry date.
- **Appointments** — schedule appointments linking a patient and a doctor, list them (with names joined in), mark completed, and cancel.
- **Billing** — build a multi-item bill for a patient; stock is decremented **atomically** in a single transaction, and a bill is rejected (rolled back) if any medicine is out of stock. Prints a receipt.
- **Dashboard** — at-a-glance counts of patients, doctors, medicines, appointments, bills, plus expired / low-stock totals.
- **Stock alerts** — lists expired medicines and low-stock medicines (default threshold ≤ 10).

The schema is created automatically on first run (see `src/main/resources/schema.sql`).

## Tech stack

| | |
|---|---|
| Language | Java 17 |
| Build | Maven |
| Database | PostgreSQL |
| DB access | JDBC (PostgreSQL driver) |
| UI | Console (text menu) |

## Project structure

```
src/main/java/com/dispensary/
├── Main.java                  # entry point
├── model/                     # domain objects (encapsulation/inheritance/polymorphism)
│   ├── Person.java            # abstract base for Patient/Doctor
│   ├── Patient.java
│   ├── Doctor.java
│   ├── Medicine.java
│   ├── Appointment.java
│   └── Bill.java              # contains nested Bill.Item (line items)
├── dao/                       # data access (JDBC)
│   ├── GenericDAO.java        # CRUD interface (abstraction)
│   ├── PatientDAO.java
│   ├── DoctorDAO.java
│   ├── MedicineDAO.java
│   ├── AppointmentDAO.java
│   └── BillDAO.java           # transactional bill + stock decrement
├── database/
│   └── DBConnection.java      # connection factory + schema bootstrap
├── service/
│   └── DispensaryService.java # business logic / validation facade
└── ui/
    └── MainMenu.java          # console menus

src/main/resources/
├── schema.sql                 # idempotent PostgreSQL schema
└── db.properties              # default DB settings
```

## OOP concepts demonstrated

- **Abstraction** — `Person` is abstract with an abstract `describe()`; `GenericDAO<T>` defines a common CRUD contract.
- **Inheritance** — `Patient` and `Doctor` extend `Person`.
- **Polymorphism** — subclasses override `describe()` / `toString()`; callers treat them uniformly.
- **Encapsulation** — all model fields are private with getters/setters.

## Prerequisites

- JDK 17+
- Maven 3.6+
- PostgreSQL 12+

## Database setup

Create a database and user (defaults expected by the app):

```sql
CREATE USER dispensary WITH PASSWORD 'dispensary';
CREATE DATABASE dispensary_db OWNER dispensary;
GRANT ALL PRIVILEGES ON DATABASE dispensary_db TO dispensary;
```

The application creates the tables itself on startup, so no manual migration is needed.

## Configuration

Defaults live in `src/main/resources/db.properties` and can be overridden with
environment variables (handy for CI / containers):

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/dispensary_db` |
| `DB_USER` | `dispensary` |
| `DB_PASSWORD` | `dispensary` |

## Build & run

```bash
# Build a runnable fat jar
mvn package

# Run it
java -jar target/full-dispensary.jar
```

Or run directly with Maven:

```bash
mvn exec:java
```

You'll get an interactive menu:

```
----------------- MAIN MENU -----------------
 1. Dashboard
 2. Patients
 3. Doctors
 4. Medicines / Stock
 5. Appointments
 6. Billing
 7. Stock alerts
 0. Exit
```

## Roadmap (advanced features)

These are natural next steps not yet implemented:

- Swing / JavaFX GUI
- Barcode medicine tracking
- SMS appointment reminders
- Prescription / PDF report generation
- Role-based access control
- Database backup & restore
