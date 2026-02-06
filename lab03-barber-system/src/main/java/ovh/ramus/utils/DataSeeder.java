package ovh.ramus.utils;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.*;

import java.time.LocalDateTime;
import java.util.List;


public class DataSeeder {
    private final WorkplaceDao workplaceDao;
    private final PersonDao personDao;
    private final ServiceDao serviceDao;
    private final ReservationDao reservationDao;
    private final TimeSimulator timeSimulator;

    public DataSeeder(WorkplaceDao workplaceDao, PersonDao personDao, ServiceDao serviceDao,
                      ReservationDao reservationDao, TimeSimulator timeSimulator) {
        this.workplaceDao = workplaceDao;
        this.personDao = personDao;
        this.serviceDao = serviceDao;
        this.reservationDao = reservationDao;
        this.timeSimulator = timeSimulator;
    }

    public void seedDatabase() throws DatabaseException, EntityNotFoundException {
        System.out.println("Seeding database");

        // Check if data already exists
        try {
            List<Person> existingPersons = personDao.findAll();
            if (!existingPersons.isEmpty()) {
                System.out.println("Database already contains data. Skipping seed.");
                System.out.println("Delete salon.db file if you want to reseed the database.");
                return;
            }
        } catch (DatabaseException e) {
            // Continue with seeding if check fails
        }

        // Create services
        Service haircut = new Service(0, "Haircut", 50.0);
        Service shave = new Service(0, "Shave", 30.0);
        Service coloring = new Service(0, "Hair Coloring", 120.0);
        Service styling = new Service(0, "Hair Styling", 40.0);
        Service beard = new Service(0, "Beard Trim", 25.0);

        serviceDao.create(haircut);
        serviceDao.create(shave);
        serviceDao.create(coloring);
        serviceDao.create(styling);
        serviceDao.create(beard);
        System.out.println("Created services");

        // Create owner
        Person owner = new Person(0, null, "John Owner", PersonRole.OWNER);
        personDao.create(owner);
        System.out.println("Created owner: " + owner.getName() + " (ID: " + owner.getId() + ")");

        // Create salon
        Workplace salon = new Workplace(0, "StyleCut Salon", 5, owner.getId());
        workplaceDao.create(salon);
        System.out.println("Created salon: " + salon.getName() + " (ID: " + salon.getId() + ")");

        // Create cashier 
        Person cashier = new Person(0, salon.getId(), "Alice Cashier", PersonRole.CASHIER);
        personDao.create(cashier);
        System.out.println("Created cashier: " + cashier.getName() + " (ID: " + cashier.getId() + ")");

        // Create employees
        Person employee1 = new Person(0, salon.getId(), "Bob Barber", PersonRole.EMPLOYEE);
        Person employee2 = new Person(0, salon.getId(), "Carol Stylist", PersonRole.EMPLOYEE);
        personDao.create(employee1);
        personDao.create(employee2);
        System.out.println("Created employees: " + employee1.getName() + " (ID: " + employee1.getId() + "), " +
                employee2.getName() + " (ID: " + employee2.getId() + ")");

        // Create clients
        Person client1 = new Person(0, null, "David Client", PersonRole.CLIENT);
        Person client2 = new Person(0, null, "Emma Client", PersonRole.CLIENT);
        personDao.create(client1);
        personDao.create(client2);
        System.out.println("Created clients: " + client1.getName() + " (ID: " + client1.getId() + "), " +
                client2.getName() + " (ID: " + client2.getId() + ")");

        // Create sample reservations
        LocalDateTime baseTime = timeSimulator.getCurrentTime();
        
        // Normalize to :00 or :30 minute slot
        int minute = baseTime.getMinute();
        if (minute < 30) {
            baseTime = baseTime.withMinute(0).withSecond(0).withNano(0);
        } else {
            baseTime = baseTime.withMinute(30).withSecond(0).withNano(0);
        }

        // Pending reservation
        Reservation res1 = new Reservation(
                0, salon.getId(), baseTime.plusHours(2),
                haircut.getId(), employee1.getId(), client1.getId(), ReservationStatus.PENDING
        );
        reservationDao.create(res1);

        // Confirmed reservation
        Reservation res2 = new Reservation(
                0, salon.getId(), baseTime.plusHours(3).plusMinutes(30),
                shave.getId(), employee2.getId(), client2.getId(), ReservationStatus.CONFIRMED
        );
        reservationDao.create(res2);

        // Paid reservation
        Reservation res3 = new Reservation(
                0, salon.getId(), baseTime.minusHours(1),
                coloring.getId(), employee1.getId(), client1.getId(), ReservationStatus.PAID
        );
        reservationDao.create(res3);

        // Cancelled reservation 
        Reservation res4 = new Reservation(
                0, salon.getId(), baseTime.minusHours(3).plusMinutes(30),
                beard.getId(), employee2.getId(), client2.getId(), ReservationStatus.CANCELLED
        );
        reservationDao.create(res4);

        System.out.println("Created sample reservations");
        System.out.println("\n=== Test Data Summary ===");
        System.out.println("Salon ID: " + salon.getId());
        System.out.println("Owner ID: " + owner.getId());
        System.out.println("Cashier ID: " + cashier.getId());
        System.out.println("Employee 1 ID: " + employee1.getId());
        System.out.println("Employee 2 ID: " + employee2.getId());
        System.out.println("Client 1 ID: " + client1.getId());
        System.out.println("Client 2 ID: " + client2.getId());
        System.out.println("\nDatabase seeding completed successfully!");
    }
}
