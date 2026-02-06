package ovh.ramus.apps;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.*;
import ovh.ramus.services.OwnerService;
import ovh.ramus.utils.ConsoleUtils;
import ovh.ramus.utils.TimeSimulator;

import java.time.LocalDateTime;
import java.util.List;


public class OwnerApp {
    private final OwnerService ownerService;
    private final TimeSimulator timeSimulator;
    private final ServiceDao serviceDao;
    private final int ownerId;
    private boolean running = true;

    public OwnerApp(ServiceDao serviceDao, ReservationDao reservationDao, WorkplaceDao workplaceDao,
                    PersonDao personDao, TimeSimulator timeSimulator, int ownerId) {
        this.timeSimulator = timeSimulator;
        this.serviceDao = serviceDao;
        this.ownerService = new OwnerService(serviceDao, reservationDao, workplaceDao, personDao);
        this.ownerId = ownerId;
    }

    public void run() {
        ConsoleUtils.println("=== OWNER APPLICATION ===");
        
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
        ConsoleUtils.println("1. Manage Services");
        ConsoleUtils.println("2. Manage Persons");
        ConsoleUtils.println("3. Manage Salons");
        ConsoleUtils.println("4. View All Reservations");
        ConsoleUtils.println("5. View Revenue");
        ConsoleUtils.println("0. Exit");
        ConsoleUtils.printSeparator();
    }

    private void handleMenuChoice(int choice) throws Exception {
        switch (choice) {
            case 1 -> manageServices();
            case 2 -> managePersons();
            case 3 -> manageSalons();
            case 4 -> viewReservations();
            case 5 -> viewRevenue();
            case 0 -> {
                running = false;
                ConsoleUtils.println("Goodbye!");
            }
            default -> ConsoleUtils.println("Invalid choice. Please try again.");
        }
    }

    private void manageServices() throws DatabaseException, ValidationException, EntityNotFoundException {
        ConsoleUtils.println("\n--- Service Management ---");
        ConsoleUtils.println("1. Add Service");
        ConsoleUtils.println("2. Update Service");
        ConsoleUtils.println("3. Delete Service");
        ConsoleUtils.println("4. List All Services");
        
        int choice = ConsoleUtils.readInt("Enter your choice: ");
        
        switch (choice) {
            case 1 -> addService();
            case 2 -> updateService();
            case 3 -> deleteService();
            case 4 -> listServices();
            default -> ConsoleUtils.println("Invalid choice.");
        }
    }

    private void addService() throws DatabaseException, ValidationException {
        String name = ConsoleUtils.readString("Enter service name: ");
        double price = ConsoleUtils.readDouble("Enter price: ");
        
        ownerService.addService(name, price);
        ConsoleUtils.printSuccess("Service added successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void updateService() throws DatabaseException, EntityNotFoundException, ValidationException { 
        listServices();
        int id = ConsoleUtils.readInt("Enter service ID to update: ");
        String name = ConsoleUtils.readString("Enter new service name: ");
        double price = ConsoleUtils.readDouble("Enter new price: ");
        
        ownerService.updateService(id, name, price);
        ConsoleUtils.printSuccess("Service updated successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void deleteService() throws DatabaseException, EntityNotFoundException, ValidationException  {
        listServices();
        int id = ConsoleUtils.readInt("Enter service ID to delete: ");
        
        if (ConsoleUtils.readYesNo("Are you sure you want to delete this service?")) {
            ownerService.deleteService(id);
            ConsoleUtils.printSuccess("Service deleted successfully!");
        }
        ConsoleUtils.waitForEnter();
    }

    private void listServices() throws DatabaseException {
        List<Service> services = ownerService.getAllServices();
        ConsoleUtils.println("\n--- Services ---");
        if (services.isEmpty()) {
            ConsoleUtils.println("No services found.");
        } else {
            for (Service service : services) {
                ConsoleUtils.println(String.format("ID: %d | Name: %s | Price: %.2f PLN",
                    service.getId(), service.getServiceName(), service.getPrice()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewReservations() throws DatabaseException {
        ConsoleUtils.println("\n--- All Reservations ---");
        List<Reservation> reservations = ownerService.getAllReservations();
        
        if (reservations.isEmpty()) {
            ConsoleUtils.println("No reservations found.");
        } else {
            for (Reservation res : reservations) {
                String serviceName = ConsoleUtils.getServiceName(serviceDao, res.getServiceId());
                ConsoleUtils.println(String.format("ID: %d | Salon: %d | Client: %d | Employee: %d | Service: %s | Date: %s | Status: %s",
                    res.getId(), res.getSalonId(), res.getClientId(), res.getEmployeeId(),
                    serviceName, res.getDateTime(), res.getStatus()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewRevenue() throws Exception {
        ConsoleUtils.println("\n--- Revenue Report ---");
        ConsoleUtils.println("1. Total Revenue (All Salons)");
        ConsoleUtils.println("2. Revenue for My Salon");
        ConsoleUtils.println("3. Revenue for Date Range");
        
        int choice = ConsoleUtils.readInt("Enter your choice: ");
        
        switch (choice) {
            case 1 -> {
                double total = ownerService.calculateTotalRevenue();
                ConsoleUtils.println(String.format("Total Revenue: %.2f PLN", total));
            }
            case 2 -> {
                Workplace salon = ownerService.getSalonInfo(ownerId);
                double total = ownerService.calculateRevenueForSalon(salon.getId());
                ConsoleUtils.println(String.format("Revenue for %s: %.2f PLN", salon.getName(), total));
            }
            case 3 -> {
                LocalDateTime start = ConsoleUtils.readDateTime("Enter start date/time");
                LocalDateTime end = ConsoleUtils.readDateTime("Enter end date/time");
                double total = ownerService.calculateRevenueForPeriod(start, end);
                ConsoleUtils.println(String.format("Revenue for period: %.2f PLN", total));
            }
            default -> ConsoleUtils.println("Invalid choice.");
        }
        ConsoleUtils.waitForEnter();
    }

    private void managePersons() throws Exception {
        ConsoleUtils.println("\n--- Person Management ---");
        ConsoleUtils.println("1. Add Person");
        ConsoleUtils.println("2. Update Person");
        ConsoleUtils.println("3. Delete Person");
        ConsoleUtils.println("4. List All Persons");
        ConsoleUtils.println("5. List Persons by Role");
        ConsoleUtils.println("6. List Persons by Salon");
        
        int choice = ConsoleUtils.readInt("Enter your choice: ");
        
        switch (choice) {
            case 1 -> addPerson();
            case 2 -> updatePerson();
            case 3 -> deletePerson();
            case 4 -> listAllPersons();
            case 5 -> listPersonsByRole();
            case 6 -> listPersonsBySalon();
            default -> ConsoleUtils.println("Invalid choice.");
        }
    }

    private void addPerson() throws DatabaseException, ValidationException, EntityNotFoundException {
        String name = ConsoleUtils.readString("Enter person name: ");
        
        PersonRole role = ConsoleUtils.selectRole("Select role:");
        
        if (role == null) {
            ConsoleUtils.println("Invalid role choice.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        Integer salonId = null;
        if (role == PersonRole.EMPLOYEE || role == PersonRole.CASHIER) {
            listAllSalons();
            salonId = ConsoleUtils.readInt("Enter salon ID (required for employees/cashiers): ");
            
            // Validate salon exists before attempting to add person
            try {
                ownerService.getSalonById(salonId);
            } catch (EntityNotFoundException e) {
                ConsoleUtils.printError("Salon with ID " + salonId + " does not exist!");
                ConsoleUtils.waitForEnter();
                return;
            } catch (ValidationException e) {
                ConsoleUtils.printError(e.getMessage());
                ConsoleUtils.waitForEnter();
                return;
            }
        }
        
        ownerService.addPerson(name, role, salonId);
        ConsoleUtils.printSuccess("Person added successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void updatePerson() throws Exception {
        listAllPersons();
        int id = ConsoleUtils.readInt("Enter person ID to update: ");
        
        String name = ConsoleUtils.readString("Enter new name: ");
        
        PersonRole role = ConsoleUtils.selectRole("Select new role:");
        
        if (role == null) {
            ConsoleUtils.println("Invalid role choice.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        Integer salonId = null;
        if (role == PersonRole.EMPLOYEE || role == PersonRole.CASHIER) {
            listAllSalons();
            salonId = ConsoleUtils.readInt("Enter salon ID (required for employees/cashiers): ");
            
            // Validate salon exists before attempting to update person
            try {
                ownerService.getSalonById(salonId);
            } catch (EntityNotFoundException e) {
                ConsoleUtils.printError("Salon with ID " + salonId + " does not exist!");
                ConsoleUtils.waitForEnter();
                return;
            } catch (ValidationException e) {
                ConsoleUtils.printError(e.getMessage());
                ConsoleUtils.waitForEnter();
                return;
            }
        }
        
        ownerService.updatePerson(id, name, role, salonId);
        ConsoleUtils.printSuccess("Person updated successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void deletePerson() throws Exception {
        listAllPersons();
        int id = ConsoleUtils.readInt("Enter person ID to delete: ");
        
        if (ConsoleUtils.readYesNo("Are you sure you want to delete this person?")) {
            ownerService.deletePerson(id);
            ConsoleUtils.printSuccess("Person deleted successfully!");
        }
        ConsoleUtils.waitForEnter();
    }

    private void listAllPersons() throws DatabaseException {
        List<Person> persons = ownerService.getAllPersons();
        ConsoleUtils.println("\n--- All Persons ---");
        if (persons.isEmpty()) {
            ConsoleUtils.println("No persons found.");
        } else {
            for (Person person : persons) {
                String salonInfo = person.getSalonId() != null ? String.valueOf(person.getSalonId()) : "N/A";
                ConsoleUtils.println(String.format("ID: %d | Name: %s | Role: %s | Salon: %s",
                    person.getId(), person.getName(), person.getRole(), salonInfo));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void listPersonsByRole() throws DatabaseException {
        PersonRole role = ConsoleUtils.selectRole("Select role:");
        
        if (role == null) {
            ConsoleUtils.println("Invalid role choice.");
            ConsoleUtils.waitForEnter();
            return;
        }
        
        List<Person> persons = ownerService.getPersonsByRole(role);
        ConsoleUtils.println("\n--- Persons with role: " + role + " ---");
        if (persons.isEmpty()) {
            ConsoleUtils.println("No persons found.");
        } else {
            for (Person person : persons) {
                String salonInfo = person.getSalonId() != null ? String.valueOf(person.getSalonId()) : "N/A";
                ConsoleUtils.println(String.format("ID: %d | Name: %s | Salon: %s",
                    person.getId(), person.getName(), salonInfo));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void listPersonsBySalon() throws DatabaseException, ValidationException, EntityNotFoundException {
        listAllSalons();
        int salonId = ConsoleUtils.readInt("Enter salon ID: ");
        
        try {
            List<Person> persons = ownerService.getPersonsBySalon(salonId);
            ConsoleUtils.println("\n--- Persons in Salon " + salonId + " ---");
            if (persons.isEmpty()) {
                ConsoleUtils.println("No persons found.");
            } else {
                for (Person person : persons) {
                    ConsoleUtils.println(String.format("ID: %d | Name: %s | Role: %s",
                        person.getId(), person.getName(), person.getRole()));
                }
            }
        } catch (EntityNotFoundException e) {
            ConsoleUtils.printError("Salon with ID " + salonId + " does not exist!");
        } catch (ValidationException e) {
            ConsoleUtils.printError(e.getMessage());
        }
        
        
    }

    private void manageSalons() throws Exception {
        ConsoleUtils.println("\n--- Salon Management ---");
        ConsoleUtils.println("1. Add Salon");
        ConsoleUtils.println("2. Update Salon");
        ConsoleUtils.println("3. Delete Salon");
        ConsoleUtils.println("4. List All Salons");
        ConsoleUtils.println("5. View Salon Details");
        
        int choice = ConsoleUtils.readInt("Enter your choice: ");
        
        switch (choice) {
            case 1 -> addSalon();
            case 2 -> updateSalon();
            case 3 -> deleteSalon();
            case 4 -> listAllSalons();
            case 5 -> viewSalonDetails();
            default -> ConsoleUtils.println("Invalid choice.");
        }
    }

    private void addSalon() throws DatabaseException, ValidationException, EntityNotFoundException {
        String name = ConsoleUtils.readString("Enter salon name: ");
        int stations = ConsoleUtils.readInt("Enter number of stations: ");
        
        ownerService.addSalon(name, stations, ownerId);
        ConsoleUtils.printSuccess("Salon added successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void updateSalon() throws Exception {
        listAllSalons();
        int id = ConsoleUtils.readInt("Enter salon ID to update: ");
        
        String name = ConsoleUtils.readString("Enter new salon name: ");
        int stations = ConsoleUtils.readInt("Enter new number of stations: ");
        
        ownerService.updateSalon(id, name, stations);
        ConsoleUtils.printSuccess("Salon updated successfully!");
        ConsoleUtils.waitForEnter();
    }

    private void deleteSalon() throws Exception {
        listAllSalons();
        int id = ConsoleUtils.readInt("Enter salon ID to delete: ");
        
        if (ConsoleUtils.readYesNo("Are you sure you want to delete this salon?")) {
            ownerService.deleteSalon(id);
            ConsoleUtils.printSuccess("Salon deleted successfully!");
        }
        ConsoleUtils.waitForEnter();
    }

    private void listAllSalons() throws DatabaseException {
        List<Workplace> salons = ownerService.getAllSalons();
        ConsoleUtils.println("\n--- All Salons ---");
        if (salons.isEmpty()) {
            ConsoleUtils.println("No salons found.");
        } else {
            for (Workplace salon : salons) {
                ConsoleUtils.println(String.format("ID: %d | Name: %s | Stations: %d | Owner: %d",
                    salon.getId(), salon.getName(), salon.getNumberOfStations(), salon.getOwnerId()));
            }
        }
        ConsoleUtils.waitForEnter();
    }

    private void viewSalonDetails() throws DatabaseException, EntityNotFoundException, ValidationException   {
        listAllSalons();
        int salonId = ConsoleUtils.readInt("Enter salon ID: ");
        
        Workplace salon = ownerService.getSalonById(salonId);
        ConsoleUtils.println("\n--- Salon Details ---");
        ConsoleUtils.println("ID: " + salon.getId());
        ConsoleUtils.println("Name: " + salon.getName());
        ConsoleUtils.println("Number of Stations: " + salon.getNumberOfStations());
        ConsoleUtils.println("Owner ID: " + salon.getOwnerId());
        
        // Show employees and cashiers
        List<Person> staff = ownerService.getPersonsBySalon(salonId);
        if (!staff.isEmpty()) {
            ConsoleUtils.println("\nStaff:");
            for (Person person : staff) {
                ConsoleUtils.println(String.format("  - %s (%s)", person.getName(), person.getRole()));
            }
        }
        
        ConsoleUtils.waitForEnter();
    }
}
