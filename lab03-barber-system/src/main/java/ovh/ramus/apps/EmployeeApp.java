package ovh.ramus.apps;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;
import ovh.ramus.services.EmployeeService;
import ovh.ramus.utils.ConsoleUtils;
import ovh.ramus.utils.TimeSimulator;

import java.util.List;


public class EmployeeApp {
    private final EmployeeService employeeService;
    private final TimeSimulator timeSimulator;
    private final ServiceDao serviceDao;
    private boolean running = true;

    public EmployeeApp(ReservationDao reservationDao, ServiceDao serviceDao, PersonDao personDao,
                       TimeSimulator timeSimulator, int employeeId) {
        this.timeSimulator = timeSimulator;
        this.serviceDao = serviceDao;
        this.employeeService = new EmployeeService(reservationDao, serviceDao, personDao, employeeId);

    }

    public void run() {
        ConsoleUtils.println("=== EMPLOYEE APPLICATION ===");
        
        while (running) {
            try {
                ConsoleUtils.displayCurrentTime(timeSimulator);
                displayMenu();
                int choice = ConsoleUtils.readInt("Enter your choice: ");
                handleMenuChoice(choice);
            } catch (Exception e) {
                ConsoleUtils.printError(e.getMessage());
                
            }
        }
    }

    private void displayMenu() {
        ConsoleUtils.printSeparator();
        ConsoleUtils.println("1. View My Reservations");
        ConsoleUtils.println("2. View Reservations by Status");
        ConsoleUtils.println("3. Confirm Reservation");
        ConsoleUtils.println("4. View Reservation Details");
        ConsoleUtils.println("0. Exit");
        ConsoleUtils.printSeparator();
    }

    private void handleMenuChoice(int choice) throws Exception {
        switch (choice) {
            case 1 -> viewMyReservations();
            case 2 -> viewReservationsByStatus();
            case 3 -> confirmReservation();
            case 4 -> viewReservationDetails();
            case 0 -> {
                running = false;
                ConsoleUtils.println("Goodbye!");
            }
            default -> ConsoleUtils.println("Invalid choice. Please try again.");
        }
    }

    private void viewMyReservations() throws DatabaseException {
        ConsoleUtils.println("\n--- My Reservations ---");
        List<Reservation> reservations = employeeService.viewMyReservations();
        
        if (reservations.isEmpty()) {
            ConsoleUtils.println("No reservations assigned to you.");
        } else {
            for (Reservation res : reservations) {
                String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                ConsoleUtils.println(String.format("ID: %d | Client: %d | Service: %s | Date: %s | Status: %s",
                    res.getId(), res.getClientId(), serviceName, 
                    res.getDateTime(), res.getStatus()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewReservationsByStatus() throws DatabaseException {
        ReservationStatus status = ConsoleUtils.selectStatus();
        
        if (status != null) {
            List<Reservation> reservations = employeeService.viewMyReservationsByStatus(status);
            ConsoleUtils.println("\n--- My Reservations with status: " + status + " ---");
            if (reservations.isEmpty()) {
                ConsoleUtils.println("No reservations found.");
            } else {
                for (Reservation res : reservations) {
                    String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                    ConsoleUtils.println(String.format("ID: %d | Client: %d | Service: %s | Date: %s",
                        res.getId(), res.getClientId(), serviceName, res.getDateTime()));
                }
            }
        } else {
            ConsoleUtils.println("Invalid status choice.");
        }
        ConsoleUtils.waitForEnter();
    }

    private void confirmReservation() throws Exception {
        // Show pending reservations
        List<Reservation> pending = employeeService.viewMyReservationsByStatus(ReservationStatus.PENDING);
        ConsoleUtils.println("\n--- Pending Reservations ---");
        if (pending.isEmpty()) {
            ConsoleUtils.println("No pending reservations.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        for (Reservation res : pending) {
            String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
            ConsoleUtils.println(String.format("ID: %d | Client: %d | Service: %s | Date: %s",
                res.getId(), res.getClientId(), serviceName, res.getDateTime()));
        }
        
        int resId = ConsoleUtils.readInt("\nEnter reservation ID to confirm: ");
        employeeService.confirmReservation(resId);
        ConsoleUtils.printSuccess("Reservation confirmed!");
        ConsoleUtils.waitForEnter();
    }

    private void viewReservationDetails() throws Exception {
        viewMyReservations();
        int resId = ConsoleUtils.readInt("\nEnter reservation ID: ");
        String details = employeeService.getReservationDetails(resId);
        ConsoleUtils.println("\n" + details);
        ConsoleUtils.waitForEnter();
    }
}
