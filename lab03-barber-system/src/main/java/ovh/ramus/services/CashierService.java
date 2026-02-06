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


public class CashierService {
    private final ReservationDao reservationDao;
    private final ServiceDao serviceDao;
    private final PersonDao personDao;
    private final int cashierSalonId;

    public CashierService(ReservationDao reservationDao, ServiceDao serviceDao, 
                         PersonDao personDao, int cashierSalonId) {
        this.reservationDao = reservationDao;
        this.serviceDao = serviceDao;
        this.personDao = personDao;
        this.cashierSalonId = cashierSalonId;
    }


    public List<Reservation> viewSalonReservations() throws DatabaseException {
        return reservationDao.findBySalonId(cashierSalonId);
    }

    public List<Reservation> viewReservationsByStatus(ReservationStatus status) throws DatabaseException {
        return reservationDao.findBySalonIdAndStatus(cashierSalonId, status);
    }

    public void settleReservation(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        if (reservationId <= 0) {
            throw new ValidationException("Reservation ID must be positive");
        }
        
        Reservation reservation = reservationDao.findById(reservationId);
        
        // Verify reservation belongs to this salon
        if (reservation.getSalonId() != cashierSalonId) {
            throw new InvalidOperationException("Reservation does not belong to your salon");
        }
        
        // Verify reservation is confirmed (ready for payment)
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidOperationException("Can only settle confirmed reservations. Current status: " + reservation.getStatus());
        }
        
        reservation.setStatus(ReservationStatus.PAID);
        reservationDao.update(reservation);
    }


    public String getReservationDetails(int reservationId) 
            throws DatabaseException, EntityNotFoundException, InvalidOperationException, ValidationException {
        Reservation reservation = reservationDao.findById(reservationId);
        
        if (reservation.getSalonId() != cashierSalonId) {
            throw new InvalidOperationException("Reservation does not belong to your salon");
        }
        
        return CommonService.getReservationDetails(reservationId, reservationDao, serviceDao, personDao, true, true);
    }
}
