package ovh.ramus.dao;

import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationDao {
    void create(Reservation reservation) throws DatabaseException;
    List<Reservation> findAll() throws DatabaseException;
    Reservation findById(int id) throws DatabaseException, EntityNotFoundException;
    List<Reservation> findBySalonId(int salonId) throws DatabaseException;
    List<Reservation> findByEmployeeId(int employeeId) throws DatabaseException;
    List<Reservation> findByClientId(int clientId) throws DatabaseException;
    List<Reservation> findByStatus(ReservationStatus status) throws DatabaseException;
    List<Reservation> findBySalonIdAndStatus(int salonId, ReservationStatus status) throws DatabaseException;
    List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end) throws DatabaseException;
    void update(Reservation reservation) throws DatabaseException, EntityNotFoundException;
    void delete(int id) throws DatabaseException, EntityNotFoundException;
}
