package ovh.ramus.apps;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.Person;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.Service;
import ovh.ramus.models.Workplace;
import ovh.ramus.services.ClientService;
import ovh.ramus.utils.ConsoleUtils;
import ovh.ramus.utils.TimeSimulator;

import java.time.LocalDateTime;
import java.util.List;


public class ClientApp {
    private final ClientService clientService;
    private final TimeSimulator timeSimulator;
    private final ServiceDao serviceDao;
    private boolean running = true;

    public ClientApp(ReservationDao reservationDao, ServiceDao serviceDao, PersonDao personDao,
                     WorkplaceDao workplaceDao, TimeSimulator timeSimulator, int clientId) {
        this.timeSimulator = timeSimulator;
        this.serviceDao = serviceDao;
        this.clientService = new ClientService(reservationDao, serviceDao, personDao, workplaceDao, timeSimulator, clientId);
    }

    public void run() {
        ConsoleUtils.println("=== CLIENT APPLICATION ===");
        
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
        ConsoleUtils.println("1. View Available Services");
        ConsoleUtils.println("2. Create New Reservation");
        ConsoleUtils.println("3. View My Reservations");
        ConsoleUtils.println("4. View Reservation Details");
        ConsoleUtils.println("5. Reschedule Reservation");
        ConsoleUtils.println("6. Cancel Reservation");
        ConsoleUtils.println("7. View Anonymized Salon Status");
        ConsoleUtils.println("0. Exit");
        ConsoleUtils.printSeparator();
    }

    private void handleMenuChoice(int choice) throws Exception {
        switch (choice) {
            case 1 -> viewAvailableServices();
            case 2 -> createReservation();
            case 3 -> viewMyReservations();
            case 4 -> viewReservationDetails();
            case 5 -> rescheduleReservation();
            case 6 -> cancelReservation();
            case 7 -> viewAnonymizedStatus();
            case 0 -> {
                running = false;
                ConsoleUtils.println("Goodbye!");
            }
            default -> ConsoleUtils.println("Invalid choice. Please try again.");
        }
    }

    private void viewAvailableServices() throws DatabaseException {
        ConsoleUtils.println("\n--- Available Services ---");
        List<Service> services = clientService.viewAvailableServices();
        
        if (services.isEmpty()) {
            ConsoleUtils.println("No services available.");
        } else {
            for (Service service : services) {
                ConsoleUtils.println(String.format("ID: %d - %s (%.2f PLN)",
                    service.getId(), service.getServiceName(), service.getPrice()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void createReservation() throws Exception {
        ConsoleUtils.println("\n--- Create New Reservation ---");
        
        // Show available services
        List<Service> services = clientService.viewAvailableServices();
        ConsoleUtils.println("\nAvailable Services:");
        for (Service service : services) {
            ConsoleUtils.println(String.format("ID: %d - %s (%.2f PLN)",
                service.getId(), service.getServiceName(), service.getPrice()));
        }
        
        int serviceId = ConsoleUtils.readInt("\nEnter service ID: ");
        
        // Show available salons
        listAvailableSalons();
        int salonId = ConsoleUtils.readInt("\nEnter salon ID: ");
        
        // Ask for desired time first
        ConsoleUtils.displayCurrentTime(timeSimulator);
        ConsoleUtils.println("\nNote: Appointments can only be booked at :00 or :30 minutes (e.g., 10:00, 10:30, 11:00)");
        LocalDateTime dateTime = ConsoleUtils.readDateTime("Enter desired appointment date/time");
        
        // Show only available employees at this time
        List<Person> availableEmployees = clientService.getAvailableEmployees(salonId, dateTime);
        if (availableEmployees.isEmpty()) {
            ConsoleUtils.println("No employees available at this salon for the selected time.");
            ConsoleUtils.println("Please try a different time or salon.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        ConsoleUtils.println("\nAvailable Employees at " + dateTime + ":");
        for (Person emp : availableEmployees) {
            ConsoleUtils.println(String.format("ID: %d - %s", emp.getId(), emp.getName()));
        }
        
        int employeeId = ConsoleUtils.readInt("\nEnter employee ID: ");
        
        clientService.createReservation(salonId, dateTime, serviceId, employeeId);
        ConsoleUtils.printSuccess("Reservation created successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void viewMyReservations() throws DatabaseException {
        ConsoleUtils.println("\n--- My Reservations ---");
        List<Reservation> reservations = clientService.viewMyReservations();
        
        if (reservations.isEmpty()) {
            ConsoleUtils.println("You have no reservations.");
        } else {
            for (Reservation res : reservations) {
                String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                ConsoleUtils.println(String.format("ID: %d | Service: %s | Date: %s | Status: %s",
                    res.getId(), serviceName, res.getDateTime(), res.getStatus()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewReservationDetails() throws Exception {
        viewMyReservations();
        int resId = ConsoleUtils.readInt("\nEnter reservation ID: ");
        String details = clientService.getMyReservationDetails(resId);
        ConsoleUtils.println("\n" + details);
        ConsoleUtils.waitForEnter();
    }

    private void rescheduleReservation() throws Exception {
        viewMyReservations();
        int resId = ConsoleUtils.readInt("\nEnter reservation ID to reschedule: ");
        ConsoleUtils.println("\nNote: Appointments can only be booked at :00 or :30 minutes (e.g., 10:00, 10:30, 11:00)");
        LocalDateTime newDateTime = ConsoleUtils.readDateTime("Enter new date/time");
        
        clientService.rescheduleReservation(resId, newDateTime);
        ConsoleUtils.printSuccess("Reservation rescheduled successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void cancelReservation() throws Exception {
        viewMyReservations();
        int resId = ConsoleUtils.readInt("\nEnter reservation ID to cancel: ");
        
        if (ConsoleUtils.readYesNo("Are you sure you want to cancel this reservation?")) {
            clientService.cancelReservation(resId);
            ConsoleUtils.printSuccess("Reservation cancelled!");
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewAnonymizedStatus() throws DatabaseException, ValidationException {
        listAvailableSalons();
        int salonId = ConsoleUtils.readInt("Enter salon ID: ");
        ConsoleUtils.println("\n--- Anonymized Reservation Status for Salon " + salonId + " ---");
        
        List<String> statuses = clientService.viewAnonymizedReservationStatuses(salonId);
        if (statuses.isEmpty()) {
            ConsoleUtils.println("No reservations at this salon.");
        } else {
            for (String status : statuses) {
                ConsoleUtils.println(status);
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void listAvailableSalons() throws DatabaseException {
        List<Workplace> salons = clientService.getAllSalons();
        ConsoleUtils.println("\nAvailable Salons:");
        if (salons.isEmpty()) {
            ConsoleUtils.println("No salons available.");
        } else {
            for (Workplace salon : salons) {
                ConsoleUtils.println(String.format("ID: %d | Name: %s | Stations: %d",
                    salon.getId(), salon.getName(), salon.getNumberOfStations()));
            }
        }
    }
}
