package ovh.ramus.services;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.Person;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;
import ovh.ramus.models.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Common service utilities shared across multiple service classes.
 * Contains validation methods and shared business logic.
 */
public class CommonService {
    
    /**
     * Validates that a time slot is at :00 or :30 minutes.
     */
    public static void validateTimeSlot(LocalDateTime dateTime) throws ValidationException {
        if (dateTime == null) {
            throw new ValidationException("Date and time must be specified");
        }
        int minute = dateTime.getMinute();
        if (minute != 0 && minute != 30) {
            throw new ValidationException("Reservations can only be made at :00 or :30 minutes of the hour");
        }
    }
    
    /**
     * Checks if an employee is available at a specific time.
     * @param excludeReservationId Reservation ID to exclude from check (for rescheduling), or null
     */
    public static boolean isEmployeeAvailable(int employeeId, LocalDateTime dateTime, 
                                             Integer excludeReservationId, ReservationDao reservationDao)
            throws DatabaseException {
        List<Reservation> employeeReservations = reservationDao.findByEmployeeId(employeeId);
        for (Reservation existingRes : employeeReservations) {
            if ((excludeReservationId != null && existingRes.getId() == excludeReservationId) ||
                existingRes.getStatus() == ReservationStatus.CANCELLED) {
                continue;
            }
            
            if (existingRes.getDateTime().equals(dateTime)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Checks if a client has any reservation at a specific time.
     * @param excludeReservationId Reservation ID to exclude from check (for rescheduling), or null
     */
    public static boolean isClientAvailable(int clientId, LocalDateTime dateTime, 
                                           Integer excludeReservationId, ReservationDao reservationDao) 
            throws DatabaseException {
        List<Reservation> clientReservations = reservationDao.findByClientId(clientId);
        for (Reservation existingRes : clientReservations) {
            if ((excludeReservationId != null && existingRes.getId() == excludeReservationId) ||
                existingRes.getStatus() == ReservationStatus.CANCELLED) {
                continue;
            }
            
            if (existingRes.getDateTime().equals(dateTime)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Gets detailed information about a reservation.
     * @param includeEmployee Whether to include employee name in the details
     * @param includeClient Whether to include client name in the details
     */
    public static String getReservationDetails(int reservationId, ReservationDao reservationDao,
                                               ServiceDao serviceDao, PersonDao personDao,
                                               boolean includeEmployee, boolean includeClient)
            throws DatabaseException, EntityNotFoundException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        Service service = serviceDao.findById(reservation.getServiceId());
        
        StringBuilder details = new StringBuilder();
        details.append(String.format("Reservation #%d\n", reservation.getId()));
        
        if (includeClient) {
            Person client = personDao.findById(reservation.getClientId());
            details.append(String.format("Client: %s\n", client.getName()));
        }
        
        if (includeEmployee) {
            Person employee = personDao.findById(reservation.getEmployeeId());
            details.append(String.format("Employee: %s\n", employee.getName()));
        }
        
        details.append(String.format("Service: %s (%.2f PLN)\n", service.getServiceName(), service.getPrice()));
        details.append(String.format("Date/Time: %s\n", reservation.getDateTime()));
        details.append(String.format("Status: %s", reservation.getStatus()));
        
        return details.toString();
    }
    
    
}
