package ovh.ramus;

import ovh.ramus.apps.CashierApp;
import ovh.ramus.apps.ClientApp;
import ovh.ramus.apps.EmployeeApp;
import ovh.ramus.apps.OwnerApp;
import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.dao_imp.sqlite.PersonDaoSqlite;
import ovh.ramus.dao_imp.sqlite.ReservationDaoSqlite;
import ovh.ramus.dao_imp.sqlite.ServiceDaoSqlite;
import ovh.ramus.dao_imp.sqlite.WorkplaceDaoSqlite;
import ovh.ramus.database.DatabaseManager;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Person;
import ovh.ramus.models.PersonRole;
import ovh.ramus.utils.DataSeeder;
import ovh.ramus.utils.TimeSimulator;


public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(1);
        }

        String mode = args[0].toLowerCase();
        String dbPath = args[1];

        try {
            DatabaseManager dbManager = DatabaseManager.initialize(dbPath);


            PersonDao personDao = new PersonDaoSqlite(dbManager);
            ServiceDao serviceDao = new ServiceDaoSqlite(dbManager);
            ReservationDao reservationDao = new ReservationDaoSqlite(dbManager);
            WorkplaceDao workplaceDao = new WorkplaceDaoSqlite(dbManager);
            TimeSimulator timeSimulator = new TimeSimulator();

            System.out.println("Connected to database: " + dbPath);

            switch (mode) {
                case "seed" -> {
                    DataSeeder seeder = new DataSeeder(workplaceDao, personDao, serviceDao, reservationDao,
                            timeSimulator);
                    seeder.seedDatabase();
                }
                case "owner" -> {
                    if (args.length < 3) {
                        System.err.println("Error: Owner mode requires owner-id");
                        printUsage();
                        System.exit(1);
                    }
                    int ownerId = Integer.parseInt(args[2]);
                    verifyUserRole(personDao, ownerId, PersonRole.OWNER, "Owner");
                    OwnerApp app = new OwnerApp(serviceDao, reservationDao, workplaceDao, personDao, timeSimulator,
                            ownerId);
                    app.run();
                }
                case "cashier" -> {
                    if (args.length < 4) {
                        System.err.println("Error: Cashier mode requires cashier-id and salon-id");
                        printUsage();
                        System.exit(1);
                    }
                    int cashierId = Integer.parseInt(args[2]);
                    int salonId = Integer.parseInt(args[3]);
                    verifyUserRole(personDao, cashierId, PersonRole.CASHIER, "Cashier");
                    CashierApp app = new CashierApp(reservationDao, serviceDao, personDao, timeSimulator, cashierId,
                            salonId);
                    app.run();
                }
                case "employee" -> {
                    if (args.length < 4) {
                        System.err.println("Error: Employee mode requires employee-id and salon-id");
                        printUsage();
                        System.exit(1);
                    }
                    int employeeId = Integer.parseInt(args[2]);
                    int salonId = Integer.parseInt(args[3]);
                    verifyUserRole(personDao, employeeId, PersonRole.EMPLOYEE, "Employee");
                    EmployeeApp app = new EmployeeApp(reservationDao, serviceDao, personDao, timeSimulator, employeeId);
                    app.run();
                }
                case "client" -> {
                    if (args.length < 3) {
                        System.err.println("Error: Client mode requires client-id");
                        printUsage();
                        System.exit(1);
                    }
                    int clientId = Integer.parseInt(args[2]);
                    verifyUserRole(personDao, clientId, PersonRole.CLIENT, "Client");
                    ClientApp app = new ClientApp(reservationDao, serviceDao, personDao, workplaceDao, timeSimulator, clientId);
                    app.run();
                }
                default -> {
                    System.err.println("Error: Unknown mode '" + mode + "'");
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid ID format. IDs must be integers.");
            System.exit(1);
        } catch (DatabaseException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);

        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void verifyUserRole(PersonDao personDao, int userId, PersonRole expectedRole, String appMode)
            throws DatabaseException {
        try {
            Person person = personDao.findById(userId);

            if (person.getRole() != expectedRole) {
                System.err.println("Error: User with ID " + userId + " has role " + person.getRole() +
                        ", but " + appMode + " mode requires role " + expectedRole);
                System.err.println("Cannot launch " + appMode + " app for user: " + person.getName());
                printUsers(personDao);
                System.exit(1);
            }

            System.out.println("Logged in as: " + person.getName() + " (Role: " + person.getRole() + ")");
        } catch (EntityNotFoundException e) {
            System.err.println("Error: User with ID " + userId + " not found.");
            printUsers(personDao);
            System.exit(1);
        }
    }

    private static void printUsers(PersonDao personDao) throws DatabaseException {
        System.out.println("\n=== Users in the System ===");
        for (Person person : personDao.findAll()) {
            System.out.println("ID: " + person.getId() + ", Name: " + person.getName() + ", Role: " + person.getRole());
        }
    }

    private static void printUsage() {
        System.out.println("\n=== Hair Salon Management System ===");
        System.out.println("\nUsage: java -jar barber-system.jar <mode> <db-path> [arguments]");
        System.out.println("\nModes:");
        System.out.println("  seed <db-path>");
        System.out.println("      Initialize database with test data");
        System.out.println("\n  owner <db-path> <owner-id>");
        System.out.println("      Launch Owner application");
        System.out.println("\n  cashier <db-path> <cashier-id> <salon-id>");
        System.out.println("      Launch Cashier application");
        System.out.println("\n  employee <db-path> <employee-id> <salon-id>");
        System.out.println("      Launch Employee application");
        System.out.println("\n  client <db-path> <client-id>");
        System.out.println("      Launch Client application");
        System.out.println("\nExamples:");
        System.out.println("  java -jar barber-system.jar seed salon.db");
        System.out.println("  java -jar barber-system.jar owner salon.db 1");
        System.out.println("  java -jar barber-system.jar cashier salon.db 2 1");
        System.out.println("  java -jar barber-system.jar employee salon.db 3 1");
        System.out.println("  java -jar barber-system.jar client salon.db 5");
        System.out.println();
    }
}
