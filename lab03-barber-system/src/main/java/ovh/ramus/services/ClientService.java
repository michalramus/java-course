package ovh.ramus.services;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.exceptions.InvalidOperationException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.*;
import ovh.ramus.utils.TimeSimulator;

import java.time.LocalDateTime;
import java.util.List;


public class ClientService {
    private final ReservationDao reservationDao;
    private final ServiceDao serviceDao;
    private final PersonDao personDao;
    private final WorkplaceDao workplaceDao;
    private final TimeSimulator timeSimulator;
    private final int clientId;

    public ClientService(ReservationDao reservationDao, ServiceDao serviceDao, 
                        PersonDao personDao, WorkplaceDao workplaceDao, TimeSimulator timeSimulator, int clientId) {
        this.reservationDao = reservationDao;
        this.serviceDao = serviceDao;
        this.personDao = personDao;
        this.workplaceDao = workplaceDao;
        this.timeSimulator = timeSimulator;
        this.clientId = clientId;
    }

    public List<Reservation> viewMyReservations() throws DatabaseException {
        return reservationDao.findByClientId(clientId);
    }

    public List<Service> viewAvailableServices() throws DatabaseException {
        return serviceDao.findAll();
    }

    public void createReservation(int salonId, LocalDateTime dateTime, int serviceId, int employeeId) 
            throws DatabaseException, ValidationException, EntityNotFoundException {
        
        // Validate inputs
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        if (serviceId <= 0) {
            throw new ValidationException("Service ID must be positive");
        }
        if (employeeId <= 0) {
            throw new ValidationException("Employee ID must be positive");
        }
        CommonService.validateTimeSlot(dateTime);
        
        if (dateTime.isBefore(timeSimulator.getCurrentTime())) {
            throw new ValidationException("Cannot book reservation in the past");
        }
        
        // Verify service exists
        serviceDao.findById(serviceId);
        
        // Verify employee exists and works at the salon
        Person employee = personDao.findById(employeeId);
        if (employee.getRole() != PersonRole.EMPLOYEE) {
            throw new ValidationException("Selected person is not an employee");
        }
        if (employee.getSalonId() != salonId) {
            throw new ValidationException("Employee does not work at this salon");
        }
        
        if (!CommonService.isEmployeeAvailable(employeeId, dateTime, null, reservationDao)) {
            throw new ValidationException("Employee is not available at this time. Please choose a different time slot.");
        }
        
        if (!CommonService.isClientAvailable(clientId, dateTime, null, reservationDao)) {
            throw new ValidationException("You already have a reservation at this time. Please choose a different time slot.");
        }
        
        Reservation reservation = new Reservation(
            0, salonId, dateTime, serviceId, employeeId, clientId, ReservationStatus.PENDING
        );
        
        reservationDao.create(reservation);
    }


    public void cancelReservation(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getClientId() != clientId) {
            throw new InvalidOperationException("This reservation does not belong to you");
        }
        
        // Can only cancel pending reservations
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new InvalidOperationException("Can only cancel pending reservations. Current status: " + reservation.getStatus());
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationDao.update(reservation);
    }

    public List<String> viewAnonymizedReservationStatuses(int salonId) throws DatabaseException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        
        List<Reservation> reservations = reservationDao.findBySalonId(salonId);
        
        return reservations.stream()
            .filter(r -> r.getStatus() == ReservationStatus.PENDING || r.getStatus() == ReservationStatus.CONFIRMED)
            .map(r -> {
                try {
                    Service service = serviceDao.findById(r.getServiceId());
                    return String.format("Reservation #%d - Service: %s - Status: %s - Time: %s",
                        r.getId(),
                        service.getServiceName(),
                        r.getStatus(),
                        r.getDateTime());
                } catch (DatabaseException | EntityNotFoundException e) {
                    return String.format("Reservation #%d - Service: Unknown - Status: %s - Time: %s",
                        r.getId(),
                        r.getStatus(),
                        r.getDateTime());
                }
            })
            .toList();
    }


    public String getMyReservationDetails(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getClientId() != clientId) {
            throw new InvalidOperationException("This reservation does not belong to you");
        }
        
        return CommonService.getReservationDetails(reservationId, reservationDao, serviceDao, personDao, true, false);
    }


    public void rescheduleReservation(int reservationId, LocalDateTime newDateTime) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getClientId() != clientId) {
            throw new InvalidOperationException("This reservation does not belong to you");
        }
        
        if (reservation.getStatus() != ReservationStatus.PENDING && 
            reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidOperationException("Can only reschedule pending or confirmed reservations");
        }
        
        CommonService.validateTimeSlot(newDateTime);
        
        if (newDateTime.isBefore(timeSimulator.getCurrentTime())) {
            throw new ValidationException("Cannot reschedule to a time in the past");
        }
        
        int employeeId = reservation.getEmployeeId();
        if (!CommonService.isEmployeeAvailable(employeeId, newDateTime, reservationId, reservationDao)) {
            throw new ValidationException("Employee is not available at this time. Please choose a different time slot.");
        }
        
        if (!CommonService.isClientAvailable(clientId, newDateTime, reservationId, reservationDao)) {
            throw new ValidationException("You already have another reservation at this time. Please choose a different time slot.");
        }
        
        reservation.setDateTime(newDateTime);
        reservationDao.update(reservation);
    }


    public List<Person> getEmployeesAtSalon(int salonId) throws DatabaseException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        return personDao.findBySalonIdAndRole(salonId, PersonRole.EMPLOYEE);
    }


    public List<Person> getAvailableEmployees(int salonId, LocalDateTime dateTime) 
            throws DatabaseException, ValidationException {
        if (salonId <= 0) {
            throw new ValidationException("Salon ID must be positive");
        }
        if (dateTime == null) {
            throw new ValidationException("Date and time must be specified");
        }
        
        List<Person> allEmployees = personDao.findBySalonIdAndRole(salonId, PersonRole.EMPLOYEE);
        
        // Filter out employees who are busy at this time
        List<Person> availableEmployees = new java.util.ArrayList<>();
        for (Person employee : allEmployees) {
            boolean isBusy = false;
            
            List<Reservation> employeeReservations = reservationDao.findByEmployeeId(employee.getId());
            for (Reservation res : employeeReservations) {
                if (res.getStatus() == ReservationStatus.CANCELLED) {
                    continue;
                }
                
                if (res.getDateTime().equals(dateTime)) {
                    isBusy = true;
                    break;
                }
            }
            
            if (!isBusy) {
                availableEmployees.add(employee);
            }
        }
        
        return availableEmployees;
    }

    public List<Workplace> getAllSalons() throws DatabaseException {
        return workplaceDao.findAll();
    }
}
