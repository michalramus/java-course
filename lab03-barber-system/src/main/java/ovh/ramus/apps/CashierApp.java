package ovh.ramus.apps;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;
import ovh.ramus.services.CashierService;
import ovh.ramus.utils.ConsoleUtils;
import ovh.ramus.utils.TimeSimulator;

import java.util.List;


public class CashierApp {
    private final CashierService cashierService;
    private final TimeSimulator timeSimulator;
    private final ServiceDao serviceDao;
    private boolean running = true;

    public CashierApp(ReservationDao reservationDao, ServiceDao serviceDao, PersonDao personDao,
                      TimeSimulator timeSimulator, int cashierId, int salonId) {
        this.timeSimulator = timeSimulator;
        this.serviceDao = serviceDao;
        this.cashierService = new CashierService(reservationDao, serviceDao, personDao, salonId);
    }

    public void run() {
        ConsoleUtils.println("=== CASHIER APPLICATION ===");
        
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
        ConsoleUtils.println("1. View All Reservations");
        ConsoleUtils.println("2. View Reservations by Status");
        ConsoleUtils.println("3. Settle Reservation (Mark as Paid)");
        ConsoleUtils.println("4. View Reservation Details");
        ConsoleUtils.println("0. Exit");
        ConsoleUtils.printSeparator();
    }

    private void handleMenuChoice(int choice) throws Exception {
        switch (choice) {
            case 1 -> viewAllReservations();
            case 2 -> viewReservationsByStatus();
            case 3 -> settleReservation();
            case 4 -> viewReservationDetails();
            case 0 -> {
                running = false;
                ConsoleUtils.println("Goodbye!");
            }
            default -> ConsoleUtils.println("Invalid choice. Please try again.");
        }
    }

    private void viewAllReservations() throws DatabaseException {
        ConsoleUtils.println("\n--- All Salon Reservations ---");
        List<Reservation> reservations = cashierService.viewSalonReservations();
        
        if (reservations.isEmpty()) {
            ConsoleUtils.println("No reservations found.");
        } else {
            for (Reservation res : reservations) {
                String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                ConsoleUtils.println(String.format("ID: %d | Client: %d | Employee: %d | Service: %s | Date: %s | Status: %s",
                    res.getId(), res.getClientId(), res.getEmployeeId(),
                    serviceName, res.getDateTime(), res.getStatus()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewReservationsByStatus() throws DatabaseException {
        ReservationStatus status = ConsoleUtils.selectStatus();
        
        if (status != null) {
            List<Reservation> reservations = cashierService.viewReservationsByStatus(status);
            ConsoleUtils.println("\n--- Reservations with status: " + status + " ---");
            if (reservations.isEmpty()) {
                ConsoleUtils.println("No reservations found.");
            } else {
                for (Reservation res : reservations) {
                    String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                    ConsoleUtils.println(String.format("ID: %d | Client: %d | Employee: %d | Service: %s | Date: %s",
                        res.getId(), res.getClientId(), res.getEmployeeId(),
                        serviceName, res.getDateTime()));
                }
            }
        } else {
            ConsoleUtils.println("Invalid status choice.");
        }
        ConsoleUtils.waitForEnter();
    }

    private void settleReservation() throws Exception {
        List<Reservation> confirmed = cashierService.viewReservationsByStatus(ReservationStatus.CONFIRMED);
        ConsoleUtils.println("\n--- Confirmed Reservations (Ready to Settle) ---");
        if (confirmed.isEmpty()) {
            ConsoleUtils.println("No confirmed reservations to settle.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        for (Reservation res : confirmed) {
            String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
            ConsoleUtils.println(String.format("ID: %d | Client: %d | Service: %s | Date: %s",
                res.getId(), res.getClientId(), serviceName, res.getDateTime()));
        }
        
        int resId = ConsoleUtils.readInt("\nEnter reservation ID to settle: ");
        cashierService.settleReservation(resId);
        ConsoleUtils.printSuccess("Reservation marked as PAID!");
        ConsoleUtils.waitForEnter();
    }

    private void viewReservationDetails() throws Exception {
        viewAllReservations();
        int resId = ConsoleUtils.readInt("\nEnter reservation ID: ");
        String details = cashierService.getReservationDetails(resId);
        ConsoleUtils.println("\n" + details);
        ConsoleUtils.waitForEnter();
    }
}
