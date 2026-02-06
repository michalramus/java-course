package ovh.ramus.services;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.dao.ReservationDao;
import ovh.ramus.dao.ServiceDao;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.exceptions.InvalidOperationException;
import ovh.ramus.exceptions.ValidationException;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;

import java.util.List;


public class EmployeeService {
    private final ReservationDao reservationDao;
    private final ServiceDao serviceDao;
    private final PersonDao personDao;
    private final int employeeId;

    public EmployeeService(ReservationDao reservationDao, ServiceDao serviceDao, 
                          PersonDao personDao, int employeeId) {
        this.reservationDao = reservationDao;
        this.serviceDao = serviceDao;
        this.personDao = personDao;
        this.employeeId = employeeId;
    }

    public List<Reservation> viewMyReservations() throws DatabaseException {
        return reservationDao.findByEmployeeId(employeeId);
    }

    public List<Reservation> viewMyReservationsByStatus(ReservationStatus status) throws DatabaseException {
        List<Reservation> allMyReservations = reservationDao.findByEmployeeId(employeeId);
        return allMyReservations.stream()
            .filter(r -> r.getStatus() == status)
            .toList();
    }

    public void completeService(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        
        // Verify reservation belongs to this employee
        if (reservation.getEmployeeId() != employeeId) {
            throw new InvalidOperationException("This reservation is not assigned to you");
        }
        
        // Verify reservation is confirmed
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidOperationException("Can only complete confirmed reservations. Current status: " + reservation.getStatus());
        }
        
        reservation.setStatus(ReservationStatus.PAID);
        reservationDao.update(reservation);
    }

    /**
     * Get detailed information about a reservation
     */
    public String getReservationDetails(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getEmployeeId() != employeeId) {
            throw new InvalidOperationException("This reservation is not assigned to you");
        }
        
        return CommonService.getReservationDetails(reservationId, reservationDao, serviceDao, personDao, false, true);
    }

    /**
     * Confirm a pending reservation
     */
    public void confirmReservation(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getEmployeeId() != employeeId) {
            throw new InvalidOperationException("This reservation is not assigned to you");
        }
        
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new InvalidOperationException("Can only confirm pending reservations. Current status: " + reservation.getStatus());
        }
        
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationDao.update(reservation);
    }
}
