package com.dispensary.service;

import com.dispensary.dao.AppointmentDAO;
import com.dispensary.dao.BillDAO;
import com.dispensary.dao.DoctorDAO;
import com.dispensary.dao.MedicineDAO;
import com.dispensary.dao.PatientDAO;
import com.dispensary.model.Appointment;
import com.dispensary.model.Bill;
import com.dispensary.model.Doctor;
import com.dispensary.model.Medicine;
import com.dispensary.model.Patient;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Business-logic facade over the DAO layer. The UI talks only to this class,
 * keeping persistence details and validation in one place.
 */
public class DispensaryService {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final BillDAO billDAO = new BillDAO();

    public void initialize() throws SQLException {
        com.dispensary.database.DBConnection.initializeSchema();
    }

    // ----- Patients -----

    public Patient addPatient(Patient p) throws SQLException {
        requireText(p.getName(), "Patient name");
        if (p.getAge() < 0) {
            throw new IllegalArgumentException("Age cannot be negative.");
        }
        return patientDAO.create(p);
    }

    public List<Patient> listPatients() throws SQLException {
        return patientDAO.findAll();
    }

    public Optional<Patient> findPatient(int id) throws SQLException {
        return patientDAO.findById(id);
    }

    public boolean updatePatient(Patient p) throws SQLException {
        requireText(p.getName(), "Patient name");
        return patientDAO.update(p);
    }

    public boolean deletePatient(int id) throws SQLException {
        return patientDAO.delete(id);
    }

    // ----- Doctors -----

    public Doctor addDoctor(Doctor d) throws SQLException {
        requireText(d.getName(), "Doctor name");
        return doctorDAO.create(d);
    }

    public List<Doctor> listDoctors() throws SQLException {
        return doctorDAO.findAll();
    }

    public Optional<Doctor> findDoctor(int id) throws SQLException {
        return doctorDAO.findById(id);
    }

    public boolean updateDoctor(Doctor d) throws SQLException {
        requireText(d.getName(), "Doctor name");
        return doctorDAO.update(d);
    }

    public boolean deleteDoctor(int id) throws SQLException {
        return doctorDAO.delete(id);
    }

    // ----- Medicines -----

    public Medicine addMedicine(Medicine m) throws SQLException {
        requireText(m.getName(), "Medicine name");
        if (m.getPrice() == null || m.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Price must be zero or positive.");
        }
        if (m.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        return medicineDAO.create(m);
    }

    public List<Medicine> listMedicines() throws SQLException {
        return medicineDAO.findAll();
    }

    public Optional<Medicine> findMedicine(int id) throws SQLException {
        return medicineDAO.findById(id);
    }

    public boolean updateMedicine(Medicine m) throws SQLException {
        requireText(m.getName(), "Medicine name");
        return medicineDAO.update(m);
    }

    public boolean deleteMedicine(int id) throws SQLException {
        return medicineDAO.delete(id);
    }

    public List<Medicine> listExpiredMedicines() throws SQLException {
        return medicineDAO.findExpired();
    }

    public List<Medicine> listLowStockMedicines(int threshold) throws SQLException {
        return medicineDAO.findLowStock(threshold);
    }

    // ----- Appointments -----

    public Appointment scheduleAppointment(int patientId, int doctorId,
                                           LocalDateTime when, String reason) throws SQLException {
        if (findPatient(patientId).isEmpty()) {
            throw new IllegalArgumentException("No patient with id " + patientId);
        }
        if (findDoctor(doctorId).isEmpty()) {
            throw new IllegalArgumentException("No doctor with id " + doctorId);
        }
        Appointment a = new Appointment(0, patientId, doctorId, when, reason, "SCHEDULED");
        return appointmentDAO.create(a);
    }

    public List<Appointment> listAppointments() throws SQLException {
        return appointmentDAO.findAll();
    }

    public List<Appointment> listAppointmentsForPatient(int patientId) throws SQLException {
        return appointmentDAO.findByPatient(patientId);
    }

    public boolean setAppointmentStatus(int id, String status) throws SQLException {
        return appointmentDAO.updateStatus(id, status);
    }

    public boolean cancelAppointment(int id) throws SQLException {
        return appointmentDAO.delete(id);
    }

    // ----- Billing -----

    /**
     * Creates and persists a bill for a patient. Stock is decremented atomically;
     * if any medicine is out of stock the whole bill is rejected.
     */
    public Bill createBill(Bill bill) throws SQLException {
        if (findPatient(bill.getPatientId()).isEmpty()) {
            throw new IllegalArgumentException("No patient with id " + bill.getPatientId());
        }
        return billDAO.saveBill(bill);
    }

    public Optional<Bill> findBill(int id) throws SQLException {
        return billDAO.findById(id);
    }

    public List<Bill> listBills() throws SQLException {
        return billDAO.findAll();
    }

    // ----- helpers -----

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
