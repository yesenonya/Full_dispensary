package com.dispensary;

import com.dispensary.service.DispensaryService;
import com.dispensary.ui.MainMenu;

import java.sql.SQLException;

/** Application entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        DispensaryService service = new DispensaryService();
        try {
            service.initialize();
        } catch (SQLException e) {
            System.err.println("Could not connect to the database or create the schema.");
            System.err.println("Reason: " + e.getMessage());
            System.err.println();
            System.err.println("Check that PostgreSQL is running and that DB_URL / DB_USER / DB_PASSWORD");
            System.err.println("(or src/main/resources/db.properties) point at a reachable database.");
            System.exit(1);
            return;
        }
        new MainMenu(service).run();
    }
}
