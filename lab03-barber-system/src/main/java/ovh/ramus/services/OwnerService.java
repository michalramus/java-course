package ovh.ramus.services;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.*;

import java.time.LocalDateTime;
import java.util.List;


public class OwnerService {
    private final ServiceDao serviceDao;
    private final ReservationDao reservationDao;
    private final WorkplaceDao workplaceDao;
    private final PersonDao personDao;

    public OwnerService(ServiceDao serviceDao, ReservationDao reservationDao, 
                       WorkplaceDao workplaceDao, PersonDao personDao) {
        this.serviceDao = serviceDao;
        this.reservationDao = reservationDao;
        this.workplaceDao = workplaceDao;
        this.personDao = personDao;
    }

    // Service Management
    public void addService(String serviceName, double price) throws DatabaseException, ValidationException {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new ValidationException("Service name cannot be empty");
        }
        if (price <= 0) {
            throw new ValidationException("Price must be positive");
        }

        Service service = new Service(0, serviceName.trim(), price);
        serviceDao.create(service);
    }

    public List<Service> getAllServices() throws DatabaseException {
        return serviceDao.findAll();
    }

    public void updateService(int serviceId, String newName, double newPrice) 
            throws DatabaseException, EntityNotFoundException, ValidationException {
        if (serviceId <= 0) {
            throw new ValidationException("Service ID must be positive");
        }
        if (newName == null || newName.trim().isEmpty()) {
            throw new ValidationException("Service name cannot be empty");
        }
        if (newPrice <= 0) {
            throw new ValidationException("Price must be positive");
        }

        Service service = serviceDao.findById(serviceId);
        service.setServiceName(newName.trim());
        service.setPrice(newPrice);
        serviceDao.update(service);
    }

    public void deleteService(int serviceId) throws DatabaseException, EntityNotFoundException, ValidationException {
        if (serviceId <= 0) {
            throw new ValidationException("Service ID must be positive");
        }
        
        List<Reservation> allReservations = reservationDao.findAll();
        for (Reservation reservation : allReservations) {
            if (reservation.getServiceId() == serviceId) {
                reservationDao.delete(reservation.getId());
            }
        }
        
        serviceDao.delete(serviceId);
    }

    // Reservation Viewing
    public List<Reservation> getAllReservations() throws DatabaseException {
        return reservationDao.findAll();
    }

    public List<Reservation> getReservationsBySalon(int salonId) throws DatabaseException, ValidationException, EntityNotFoundException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        // Verify salon exists
        workplaceDao.findById(salonId);
        return reservationDao.findBySalonId(salonId);
    }

    // Revenue Calculation
    public double calculateTotalRevenue() throws DatabaseException {
        List<Reservation> paidReservations = reservationDao.findByStatus(ReservationStatus.PAID);
        double total = 0;
        
        for (Reservation res : paidReservations) {
            try {
                Service service = serviceDao.findById(res.getServiceId());
                total += service.getPrice();
            } catch (EntityNotFoundException e) {
                // Skip if service not found
            }
        }
        
        return total;
    }

    public double calculateRevenueForSalon(int salonId) throws DatabaseException, ValidationException, EntityNotFoundException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        // Verify salon exists
        workplaceDao.findById(salonId);
        
        List<Reservation> paidReservations = reservationDao.findBySalonIdAndStatus(salonId, ReservationStatus.PAID);
        double total = 0;
        
        for (Reservation res : paidReservations) {
            try {
                Service service = serviceDao.findById(res.getServiceId());
                total += service.getPrice();
            } catch (EntityNotFoundException e) {
                // Skip if service not found
            }
        }
        
        return total;
    }

    public double calculateRevenueForPeriod(LocalDateTime start, LocalDateTime end) throws DatabaseException {
        List<Reservation> reservations = reservationDao.findByDateRange(start, end);
        double total = 0;
        
        for (Reservation res : reservations) {
            if (res.getStatus() == ReservationStatus.PAID) {
                try {
                    Service service = serviceDao.findById(res.getServiceId());
                    total += service.getPrice();
                } catch (EntityNotFoundException e) {
                    // Skip if service not found
                }
            }
        }
        
        return total;
    }

    public Workplace getSalonInfo(int ownerId) throws DatabaseException, EntityNotFoundException {
        return workplaceDao.findByOwnerId(ownerId);
    }

    // Person Management
    public void addPerson(String name, PersonRole role, Integer salonId)
            throws DatabaseException, ValidationException, EntityNotFoundException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Person name cannot be empty");
        }
        if (role == null) {
            throw new ValidationException("Role must be specified");
        }
        
        // Validate salonId based on role
        if ((role == PersonRole.EMPLOYEE || role == PersonRole.CASHIER) && salonId == null) {
            throw new ValidationException("Employees and cashiers must be assigned to a salon");
        }
        if ((role == PersonRole.OWNER || role == PersonRole.CLIENT) && salonId != null) {
            throw new ValidationException("Owners and clients should not be assigned to a salon");
        }
        
        // Validate that the salon exists if salonId is provided
        if (salonId != null) {
            if (salonId <= 0) {
                throw new ValidationException("Salon ID must be positive");
            }
            workplaceDao.findById(salonId); // Throws EntityNotFoundException if not found
        }

        Person person = new Person(0, salonId, name.trim(), role);
        personDao.create(person);
    }

    public List<Person> getAllPersons() throws DatabaseException {
        return personDao.findAll();
    }

    public List<Person> getPersonsByRole(PersonRole role) throws DatabaseException {
        return personDao.findByRole(role);
    }

    public List<Person> getPersonsBySalon(int salonId) throws DatabaseException, ValidationException, EntityNotFoundException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        // Verify salon exists
        workplaceDao.findById(salonId);
        return personDao.findBySalonId(salonId);
    }

    public void updatePerson(int personId, String newName, PersonRole newRole, Integer newSalonId) 
            throws DatabaseException, EntityNotFoundException, ValidationException {
        if (personId <= 0) {
            throw new ValidationException("Person ID must be positive");
        }
        if (newName == null || newName.trim().isEmpty()) {
            throw new ValidationException("Person name cannot be empty");
        }
        if (newRole == null) {
            throw new ValidationException("Role must be specified");
        }
        
        // Validate salonId based on role
        if ((newRole == PersonRole.EMPLOYEE || newRole == PersonRole.CASHIER) && newSalonId == null) {
            throw new ValidationException("Employees and cashiers must be assigned to a salon");
        }
        if ((newRole == PersonRole.OWNER || newRole == PersonRole.CLIENT) && newSalonId != null) {
            throw new ValidationException("Owners and clients should not be assigned to a salon");
        }
        
        // Validate that the salon exists if salonId is provided
        if (newSalonId != null) {
            if (newSalonId <= 0) {
                throw new ValidationException("Salon ID must be positive");
            }
            workplaceDao.findById(newSalonId); // Throws EntityNotFoundException if not found
        }

        Person person = personDao.findById(personId);
        person.setName(newName.trim());
        person.setRole(newRole);
        person.setSalonId(newSalonId);
        personDao.update(person);
    }

    public void deletePerson(int personId) throws DatabaseException, EntityNotFoundException, ValidationException {
        if (personId <= 0) {
            throw new ValidationException("Person ID must be positive");
        }
        
        Person person = personDao.findById(personId);
        
        // Delete all reservations where person is employee or client
        List<Reservation> allReservations = reservationDao.findAll();
        for (Reservation reservation : allReservations) {
            if (reservation.getEmployeeId() == personId || reservation.getClientId() == personId) {
                reservationDao.delete(reservation.getId());
            }
        }
        
        // If person is an owner, delete all salons they own 
        if (person.getRole() == PersonRole.OWNER) {
            List<Workplace> allSalons = workplaceDao.findAll();
            for (Workplace salon : allSalons) {
                if (salon.getOwnerId() == personId) {
                    deleteSalon(salon.getId()); 
                }
            }
        }
        
        personDao.delete(personId);
    }

    // Salon Management
    public void addSalon(String name, int numberOfStations, int ownerId) 
            throws DatabaseException, ValidationException, EntityNotFoundException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Salon name cannot be empty");
        }
        if (numberOfStations <= 0) {
            throw new ValidationException("Number of stations must be positive");
        }
        if (ownerId <= 0) {
            throw new ValidationException("Owner ID must be positive");
        }
        
        // Validate that the owner exists
        personDao.findById(ownerId); // Throws EntityNotFoundException if not found

        Workplace salon = new Workplace(0, name.trim(), numberOfStations, ownerId);
        workplaceDao.create(salon);
    }

    public List<Workplace> getAllSalons() throws DatabaseException {
        return workplaceDao.findAll();
    }

    public Workplace getSalonById(int salonId) throws DatabaseException, EntityNotFoundException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        return workplaceDao.findById(salonId);
    }

    public void updateSalon(int salonId, String newName, int newNumberOfStations) 
            throws DatabaseException, EntityNotFoundException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        if (newName == null || newName.trim().isEmpty()) {
            throw new ValidationException("Salon name cannot be empty");
        }
        if (newNumberOfStations <= 0) {
            throw new ValidationException("Number of stations must be positive");
        }

        Workplace salon = workplaceDao.findById(salonId);
        salon.setName(newName.trim());
        salon.setNumberOfStations(newNumberOfStations);
        workplaceDao.update(salon);
    }

    public void deleteSalon(int salonId) throws DatabaseException, EntityNotFoundException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        
        // Delete all reservations for this salon
        List<Reservation> salonReservations = reservationDao.findBySalonId(salonId);
        for (Reservation reservation : salonReservations) {
            reservationDao.delete(reservation.getId());
        }
        
        // Delete all persons (employees, cashiers) assigned to this salon
        List<Person> allPersons = personDao.findAll();
        for (Person person : allPersons) {
            if (person.getSalonId() != null && person.getSalonId() == salonId) {
                personDao.delete(person.getId());
            }
        }
        
        workplaceDao.delete(salonId);
    }
}
