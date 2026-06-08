package com.dispensary.ui;

import com.dispensary.model.Appointment;
import com.dispensary.model.Bill;
import com.dispensary.model.Doctor;
import com.dispensary.model.Medicine;
import com.dispensary.model.Patient;
import com.dispensary.service.DispensaryService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Text-based console UI. Each menu maps user choices to {@link DispensaryService}
 * calls and renders the results.
 */
public class MainMenu {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int LOW_STOCK_THRESHOLD = 10;

    private final DispensaryService service;
    private final Scanner scanner = new Scanner(System.in);

    public MainMenu(DispensaryService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("============================================");
        System.out.println("   Full Dispensary Management System");
        System.out.println("============================================");
        boolean running = true;
        while (running) {
            printMainMenu();
            switch (prompt("Choose an option")) {
                case "1" -> dashboard();
                case "2" -> patientMenu();
                case "3" -> doctorMenu();
                case "4" -> medicineMenu();
                case "5" -> appointmentMenu();
                case "6" -> billingMenu();
                case "7" -> alertsMenu();
                case "0" -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("----------------- MAIN MENU -----------------");
        System.out.println(" 1. Dashboard");
        System.out.println(" 2. Patients");
        System.out.println(" 3. Doctors");
        System.out.println(" 4. Medicines / Stock");
        System.out.println(" 5. Appointments");
        System.out.println(" 6. Billing");
        System.out.println(" 7. Stock alerts");
        System.out.println(" 0. Exit");
    }

    // ---------------- Dashboard ----------------

    private void dashboard() {
        try {
            System.out.println();
            System.out.println("================ DASHBOARD ================");
            System.out.printf("Patients      : %d%n", service.listPatients().size());
            System.out.printf("Doctors       : %d%n", service.listDoctors().size());
            System.out.printf("Medicines     : %d%n", service.listMedicines().size());
            System.out.printf("Appointments  : %d%n", service.listAppointments().size());
            System.out.printf("Bills         : %d%n", service.listBills().size());
            System.out.printf("Expired meds  : %d%n", service.listExpiredMedicines().size());
            System.out.printf("Low stock(<=%d): %d%n", LOW_STOCK_THRESHOLD,
                    service.listLowStockMedicines(LOW_STOCK_THRESHOLD).size());
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Patients ----------------

    private void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--------------- PATIENTS ---------------");
            System.out.println(" 1. Add patient");
            System.out.println(" 2. List patients");
            System.out.println(" 3. View patient + history");
            System.out.println(" 4. Update patient");
            System.out.println(" 5. Delete patient");
            System.out.println(" 0. Back");
            switch (prompt("Choose")) {
                case "1" -> addPatient();
                case "2" -> listPatients();
                case "3" -> viewPatient();
                case "4" -> updatePatient();
                case "5" -> deletePatient();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addPatient() {
        try {
            Patient p = new Patient();
            p.setName(prompt("Name"));
            p.setAge(promptInt("Age"));
            p.setGender(prompt("Gender"));
            p.setPhone(prompt("Phone"));
            p.setAddress(prompt("Address"));
            p.setMedicalHistory(prompt("Medical history notes"));
            p = service.addPatient(p);
            System.out.println("Created: " + p);
        } catch (IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        } catch (SQLException e) {
            error(e);
        }
    }

    private void listPatients() {
        try {
            List<Patient> patients = service.listPatients();
            if (patients.isEmpty()) {
                System.out.println("(no patients yet)");
                return;
            }
            patients.forEach(System.out::println);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void viewPatient() {
        try {
            int id = promptInt("Patient id");
            Optional<Patient> p = service.findPatient(id);
            if (p.isEmpty()) {
                System.out.println("No patient with id " + id);
                return;
            }
            System.out.println(p.get());
            String history = p.get().getMedicalHistory();
            System.out.println("History notes: " + (history == null || history.isBlank() ? "(none)" : history));
            System.out.println("Appointments:");
            List<Appointment> appts = service.listAppointmentsForPatient(id);
            if (appts.isEmpty()) {
                System.out.println("  (none)");
            } else {
                appts.forEach(a -> System.out.println("  " + a));
            }
        } catch (SQLException e) {
            error(e);
        }
    }

    private void updatePatient() {
        try {
            int id = promptInt("Patient id to update");
            Optional<Patient> existing = service.findPatient(id);
            if (existing.isEmpty()) {
                System.out.println("No patient with id " + id);
                return;
            }
            Patient p = existing.get();
            p.setName(promptDefault("Name", p.getName()));
            p.setAge(promptIntDefault("Age", p.getAge()));
            p.setGender(promptDefault("Gender", p.getGender()));
            p.setPhone(promptDefault("Phone", p.getPhone()));
            p.setAddress(promptDefault("Address", p.getAddress()));
            p.setMedicalHistory(promptDefault("Medical history", p.getMedicalHistory()));
            System.out.println(service.updatePatient(p) ? "Updated." : "Update failed.");
        } catch (SQLException e) {
            error(e);
        }
    }

    private void deletePatient() {
        try {
            int id = promptInt("Patient id to delete");
            System.out.println(service.deletePatient(id) ? "Deleted." : "Nothing deleted.");
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Doctors ----------------

    private void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--------------- DOCTORS ---------------");
            System.out.println(" 1. Add doctor");
            System.out.println(" 2. List doctors");
            System.out.println(" 3. Update doctor");
            System.out.println(" 4. Delete doctor");
            System.out.println(" 0. Back");
            switch (prompt("Choose")) {
                case "1" -> addDoctor();
                case "2" -> listDoctors();
                case "3" -> updateDoctor();
                case "4" -> deleteDoctor();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addDoctor() {
        try {
            Doctor d = new Doctor();
            d.setName(prompt("Name"));
            d.setSpecialization(prompt("Specialization"));
            d.setPhone(prompt("Phone"));
            d.setEmail(prompt("Email"));
            d = service.addDoctor(d);
            System.out.println("Created: " + d);
        } catch (IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        } catch (SQLException e) {
            error(e);
        }
    }

    private void listDoctors() {
        try {
            List<Doctor> doctors = service.listDoctors();
            if (doctors.isEmpty()) {
                System.out.println("(no doctors yet)");
                return;
            }
            doctors.forEach(System.out::println);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void updateDoctor() {
        try {
            int id = promptInt("Doctor id to update");
            Optional<Doctor> existing = service.findDoctor(id);
            if (existing.isEmpty()) {
                System.out.println("No doctor with id " + id);
                return;
            }
            Doctor d = existing.get();
            d.setName(promptDefault("Name", d.getName()));
            d.setSpecialization(promptDefault("Specialization", d.getSpecialization()));
            d.setPhone(promptDefault("Phone", d.getPhone()));
            d.setEmail(promptDefault("Email", d.getEmail()));
            System.out.println(service.updateDoctor(d) ? "Updated." : "Update failed.");
        } catch (SQLException e) {
            error(e);
        }
    }

    private void deleteDoctor() {
        try {
            int id = promptInt("Doctor id to delete");
            System.out.println(service.deleteDoctor(id) ? "Deleted." : "Nothing deleted.");
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Medicines ----------------

    private void medicineMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--------------- MEDICINES ---------------");
            System.out.println(" 1. Add medicine");
            System.out.println(" 2. List medicines");
            System.out.println(" 3. Update medicine");
            System.out.println(" 4. Delete medicine");
            System.out.println(" 0. Back");
            switch (prompt("Choose")) {
                case "1" -> addMedicine();
                case "2" -> listMedicines();
                case "3" -> updateMedicine();
                case "4" -> deleteMedicine();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addMedicine() {
        try {
            Medicine m = new Medicine();
            m.setName(prompt("Name"));
            m.setManufacturer(prompt("Manufacturer"));
            m.setBatchNo(prompt("Batch no"));
            m.setPrice(promptDecimal("Price"));
            m.setQuantity(promptInt("Quantity"));
            m.setExpiryDate(promptDate("Expiry date (yyyy-MM-dd, blank = none)", true));
            m = service.addMedicine(m);
            System.out.println("Created: " + m);
        } catch (IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        } catch (SQLException e) {
            error(e);
        }
    }

    private void listMedicines() {
        try {
            List<Medicine> meds = service.listMedicines();
            if (meds.isEmpty()) {
                System.out.println("(no medicines yet)");
                return;
            }
            meds.forEach(System.out::println);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void updateMedicine() {
        try {
            int id = promptInt("Medicine id to update");
            Optional<Medicine> existing = service.findMedicine(id);
            if (existing.isEmpty()) {
                System.out.println("No medicine with id " + id);
                return;
            }
            Medicine m = existing.get();
            m.setName(promptDefault("Name", m.getName()));
            m.setManufacturer(promptDefault("Manufacturer", m.getManufacturer()));
            m.setBatchNo(promptDefault("Batch no", m.getBatchNo()));
            m.setPrice(promptDecimalDefault("Price", m.getPrice()));
            m.setQuantity(promptIntDefault("Quantity", m.getQuantity()));
            LocalDate exp = promptDate("Expiry date (yyyy-MM-dd, blank = keep)", true);
            if (exp != null) {
                m.setExpiryDate(exp);
            }
            System.out.println(service.updateMedicine(m) ? "Updated." : "Update failed.");
        } catch (SQLException e) {
            error(e);
        }
    }

    private void deleteMedicine() {
        try {
            int id = promptInt("Medicine id to delete");
            System.out.println(service.deleteMedicine(id) ? "Deleted." : "Nothing deleted.");
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Appointments ----------------

    private void appointmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--------------- APPOINTMENTS ---------------");
            System.out.println(" 1. Schedule appointment");
            System.out.println(" 2. List appointments");
            System.out.println(" 3. Mark completed");
            System.out.println(" 4. Cancel (delete) appointment");
            System.out.println(" 0. Back");
            switch (prompt("Choose")) {
                case "1" -> scheduleAppointment();
                case "2" -> listAppointments();
                case "3" -> completeAppointment();
                case "4" -> deleteAppointment();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void scheduleAppointment() {
        try {
            int patientId = promptInt("Patient id");
            int doctorId = promptInt("Doctor id");
            LocalDateTime when = promptDateTime("Appointment date/time (yyyy-MM-dd HH:mm)");
            String reason = prompt("Reason");
            Appointment a = service.scheduleAppointment(patientId, doctorId, when, reason);
            System.out.println("Scheduled: " + a);
        } catch (IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        } catch (SQLException e) {
            error(e);
        }
    }

    private void listAppointments() {
        try {
            List<Appointment> appts = service.listAppointments();
            if (appts.isEmpty()) {
                System.out.println("(no appointments yet)");
                return;
            }
            appts.forEach(System.out::println);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void completeAppointment() {
        try {
            int id = promptInt("Appointment id to mark COMPLETED");
            System.out.println(service.setAppointmentStatus(id, "COMPLETED") ? "Updated." : "Not found.");
        } catch (SQLException e) {
            error(e);
        }
    }

    private void deleteAppointment() {
        try {
            int id = promptInt("Appointment id to cancel");
            System.out.println(service.cancelAppointment(id) ? "Cancelled." : "Nothing cancelled.");
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Billing ----------------

    private void billingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--------------- BILLING ---------------");
            System.out.println(" 1. Create bill");
            System.out.println(" 2. List bills");
            System.out.println(" 3. View bill (receipt)");
            System.out.println(" 0. Back");
            switch (prompt("Choose")) {
                case "1" -> createBill();
                case "2" -> listBills();
                case "3" -> viewBill();
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void createBill() {
        try {
            int patientId = promptInt("Patient id");
            if (service.findPatient(patientId).isEmpty()) {
                System.out.println("No patient with id " + patientId);
                return;
            }
            Bill bill = new Bill(patientId);
            boolean adding = true;
            while (adding) {
                int medId = promptInt("Medicine id (0 to finish)");
                if (medId == 0) {
                    adding = false;
                    continue;
                }
                Optional<Medicine> med = service.findMedicine(medId);
                if (med.isEmpty()) {
                    System.out.println("No medicine with id " + medId);
                    continue;
                }
                Medicine m = med.get();
                int qty = promptInt("Quantity (in stock: " + m.getQuantity() + ")");
                if (qty <= 0) {
                    System.out.println("Quantity must be positive.");
                    continue;
                }
                bill.addItem(new Bill.Item(m.getId(), m.getName(), qty, m.getPrice()));
                System.out.println("Added. Running total: " + bill.recalculateTotal());
            }
            if (bill.getItems().isEmpty()) {
                System.out.println("No items added; bill discarded.");
                return;
            }
            bill = service.createBill(bill);
            System.out.println("Bill created:");
            printReceipt(bill);
        } catch (IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("! Could not create bill: " + e.getMessage());
        }
    }

    private void listBills() {
        try {
            List<Bill> bills = service.listBills();
            if (bills.isEmpty()) {
                System.out.println("(no bills yet)");
                return;
            }
            bills.forEach(System.out::println);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void viewBill() {
        try {
            int id = promptInt("Bill id");
            Optional<Bill> bill = service.findBill(id);
            if (bill.isEmpty()) {
                System.out.println("No bill with id " + id);
                return;
            }
            printReceipt(bill.get());
        } catch (SQLException e) {
            error(e);
        }
    }

    private void printReceipt(Bill bill) {
        System.out.println("--------------------------------------------");
        System.out.println("RECEIPT  Bill #" + bill.getId());
        System.out.println("Patient: " + (bill.getPatientName() == null
                ? bill.getPatientId() : bill.getPatientName()));
        if (bill.getCreatedAt() != null) {
            System.out.println("Date   : " + bill.getCreatedAt().format(DATE_TIME));
        }
        System.out.println("--------------------------------------------");
        bill.getItems().forEach(System.out::println);
        System.out.println("--------------------------------------------");
        System.out.println("TOTAL: " + bill.getTotalAmount());
        System.out.println("--------------------------------------------");
    }

    // ---------------- Alerts ----------------

    private void alertsMenu() {
        try {
            System.out.println();
            System.out.println("--------------- STOCK ALERTS ---------------");
            List<Medicine> expired = service.listExpiredMedicines();
            System.out.println("Expired medicines:");
            if (expired.isEmpty()) {
                System.out.println("  (none)");
            } else {
                expired.forEach(m -> System.out.println("  " + m));
            }
            List<Medicine> low = service.listLowStockMedicines(LOW_STOCK_THRESHOLD);
            System.out.println("Low stock (<= " + LOW_STOCK_THRESHOLD + "):");
            if (low.isEmpty()) {
                System.out.println("  (none)");
            } else {
                low.forEach(m -> System.out.println("  " + m));
            }
        } catch (SQLException e) {
            error(e);
        }
    }

    // ---------------- Input helpers ----------------

    private String prompt(String label) {
        System.out.print(label + ": ");
        if (!scanner.hasNextLine()) {
            // End of input (e.g. piped input or Ctrl+D): behave like "back/exit".
            return "0";
        }
        return scanner.nextLine().trim();
    }

    private String promptDefault(String label, String current) {
        System.out.print(label + " [" + (current == null ? "" : current) + "]: ");
        if (!scanner.hasNextLine()) {
            return current;
        }
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    private int promptInt(String label) {
        while (true) {
            String input = prompt(label);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private int promptIntDefault(String label, int current) {
        String input = prompt(label + " [" + current + "]");
        if (input.isEmpty()) {
            return current;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Keeping " + current + ".");
            return current;
        }
    }

    private BigDecimal promptDecimal(String label) {
        while (true) {
            String input = prompt(label);
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount (e.g. 12.50).");
            }
        }
    }

    private BigDecimal promptDecimalDefault(String label, BigDecimal current) {
        String input = prompt(label + " [" + current + "]");
        if (input.isEmpty()) {
            return current;
        }
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("Keeping " + current + ".");
            return current;
        }
    }

    private LocalDate promptDate(String label, boolean allowBlank) {
        while (true) {
            String input = prompt(label);
            if (input.isEmpty() && allowBlank) {
                return null;
            }
            try {
                return LocalDate.parse(input, DATE);
            } catch (DateTimeParseException e) {
                System.out.println("Please use the format yyyy-MM-dd.");
            }
        }
    }

    private LocalDateTime promptDateTime(String label) {
        while (true) {
            String input = prompt(label);
            try {
                return LocalDateTime.parse(input, DATE_TIME);
            } catch (DateTimeParseException e) {
                // Allow a plain date too, defaulting to 09:00.
                try {
                    return LocalDateTime.of(LocalDate.parse(input, DATE), LocalTime.of(9, 0));
                } catch (DateTimeParseException ignored) {
                    System.out.println("Please use the format yyyy-MM-dd HH:mm.");
                }
            }
        }
    }

    private void error(SQLException e) {
        System.out.println("! Database error: " + e.getMessage());
    }
}
