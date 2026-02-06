package ovh.ramus.dao_imp.sqlite;

import ovh.ramus.dao.ReservationDao;
import ovh.ramus.database.DatabaseManager;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Reservation;
import ovh.ramus.models.ReservationStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReservationDaoSqlite implements ReservationDao {
    private final DatabaseManager dbManager;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ReservationDaoSqlite(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void create(Reservation reservation) throws DatabaseException {
        String sql = "INSERT INTO reservation (salon_id, date_time, service_id, employee_id, client_id, status) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, reservation.getSalonId());
            pstmt.setString(2, reservation.getDateTime().format(FORMATTER));
            pstmt.setInt(3, reservation.getServiceId());
            pstmt.setInt(4, reservation.getEmployeeId());
            pstmt.setInt(5, reservation.getClientId());
            pstmt.setString(6, reservation.getStatus().name());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                reservation.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create reservation: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Reservation> findAll() throws DatabaseException {
        String sql = "SELECT * FROM reservation";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find all reservations: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public Reservation findById(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM reservation WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToReservation(rs);
            } else {
                throw new EntityNotFoundException("Reservation with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservation by id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Reservation> findBySalonId(int salonId) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE salon_id = ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, salonId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by salon: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public List<Reservation> findByEmployeeId(int employeeId) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE employee_id = ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, employeeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by employee: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public List<Reservation> findByClientId(int clientId) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE client_id = ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, clientId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by client: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public List<Reservation> findByStatus(ReservationStatus status) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE status = ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by status: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public List<Reservation> findBySalonIdAndStatus(int salonId, ReservationStatus status) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE salon_id = ? AND status = ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, salonId);
            pstmt.setString(2, status.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by salon and status: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public List<Reservation> findByDateRange(LocalDateTime start, LocalDateTime end) throws DatabaseException {
        String sql = "SELECT * FROM reservation WHERE date_time BETWEEN ? AND ? ORDER BY date_time";
        List<Reservation> reservations = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, start.format(FORMATTER));
            pstmt.setString(2, end.format(FORMATTER));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find reservations by date range: " + e.getMessage(), e);
        }
        
        return reservations;
    }

    @Override
    public void update(Reservation reservation) throws DatabaseException, EntityNotFoundException {
        String sql = "UPDATE reservation SET salon_id = ?, date_time = ?, service_id = ?, employee_id = ?, client_id = ?, status = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, reservation.getSalonId());
            pstmt.setString(2, reservation.getDateTime().format(FORMATTER));
            pstmt.setInt(3, reservation.getServiceId());
            pstmt.setInt(4, reservation.getEmployeeId());
            pstmt.setInt(5, reservation.getClientId());
            pstmt.setString(6, reservation.getStatus().name());
            pstmt.setInt(7, reservation.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Reservation with id " + reservation.getId() + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update reservation: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "DELETE FROM reservation WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Reservation with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete reservation: " + e.getMessage(), e);
        }
    }

    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        return new Reservation(
            rs.getInt("id"),
            rs.getInt("salon_id"),
            LocalDateTime.parse(rs.getString("date_time"), FORMATTER),
            rs.getInt("service_id"),
            rs.getInt("employee_id"),
            rs.getInt("client_id"),
            ReservationStatus.valueOf(rs.getString("status"))
        );
    }
}
