package ovh.ramus.utils;

import ovh.ramus.dao.ServiceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.PersonRole;
import ovh.ramus.models.ReservationStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utility class for console input/output operations
 */
public class ConsoleUtils {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static LocalDateTime readDateTime(String prompt) {
        while (true) {
            try {
                System.out.print(prompt + " (format: yyyy-MM-dd HH:mm): ");
                String input = scanner.nextLine().trim();
                return LocalDateTime.parse(input, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date/time format. Please use yyyy-MM-dd HH:mm (e.g., 2025-11-06 14:30)");
            }
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            } else {
                System.out.println("Please enter 'y' or 'n'");
            }
        }
    }

    public static void println(String message) {
        System.out.println(message);
    }

    public static void printError(String message) {
        System.err.println("ERROR: " + message);
    }

    public static void printSuccess(String message) {
        System.out.println(message);
    }

    public static void printSeparator() {
        System.out.println("=====================================");
    }



    public static void waitForEnter() {
        System.out.println("\nPress ENTER to continue...");
        scanner.nextLine();
    }


    public static void displayCurrentTime(TimeSimulator timeSimulator) {
        try {
            LocalDateTime currentTime = timeSimulator.getCurrentTime();
            println("\n[Current Time: " + currentTime + "]");
        } catch (DatabaseException e) {
            printError("Failed to get current time");
        }
    }
    
    /**
     * Get service name by ID, returning "Unknown" if not found
     */
    public static String getServiceName(ServiceDao serviceDao, int serviceId) {
        try {
            return serviceDao.findById(serviceId).getServiceName();
        } catch (DatabaseException | EntityNotFoundException e) {
            return "Unknown";
        }
    }
    
    /**
     * Prompt user to select a reservation status
     */
    public static ReservationStatus selectStatus() {
        println("\n--- Filter by Status ---");
        println("1. PENDING");
        println("2. CONFIRMED");
        println("3. PAID");
        println("4. CANCELLED");
        
        int choice = readInt("Enter status number: ");
        return switch (choice) {
            case 1 -> ReservationStatus.PENDING;
            case 2 -> ReservationStatus.CONFIRMED;
            case 3 -> ReservationStatus.PAID;
            case 4 -> ReservationStatus.CANCELLED;
            default -> null;
        };
    }
    
    /**
     * Prompt user to select a person role
     */
    public static PersonRole selectRole(String prompt) {
        println(prompt);
        println("1. OWNER");
        println("2. CASHIER");
        println("3. EMPLOYEE");
        println("4. CLIENT");
        int roleChoice = readInt("Enter role number: ");
        
        return switch (roleChoice) {
            case 1 -> PersonRole.OWNER;
            case 2 -> PersonRole.CASHIER;
            case 3 -> PersonRole.EMPLOYEE;
            case 4 -> PersonRole.CLIENT;
            default -> null;
        };
    }
}
