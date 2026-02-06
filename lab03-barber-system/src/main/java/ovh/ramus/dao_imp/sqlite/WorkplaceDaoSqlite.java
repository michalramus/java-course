package ovh.ramus.dao_imp.sqlite;

import ovh.ramus.dao.WorkplaceDao;
import ovh.ramus.database.DatabaseManager;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Workplace;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkplaceDaoSqlite implements WorkplaceDao {
    private final DatabaseManager dbManager;

    public WorkplaceDaoSqlite(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void create(Workplace workplace) throws DatabaseException {
        String sql = "INSERT INTO salon (name, number_of_stations, owner_id) VALUES (?, ?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, workplace.getName());
            pstmt.setInt(2, workplace.getNumberOfStations());
            pstmt.setInt(3, workplace.getOwnerId());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                workplace.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create salon: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Workplace> findAll() throws DatabaseException {
        String sql = "SELECT * FROM salon";
        List<Workplace> workplaces = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                workplaces.add(mapResultSetToWorkplace(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find all salons: " + e.getMessage(), e);
        }
        
        return workplaces;
    }

    @Override
    public Workplace findById(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM salon WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToWorkplace(rs);
            } else {
                throw new EntityNotFoundException("Salon with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find salon by id: " + e.getMessage(), e);
        }
    }

    @Override
    public Workplace findByOwnerId(int ownerId) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM salon WHERE owner_id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, ownerId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToWorkplace(rs);
            } else {
                throw new EntityNotFoundException("Salon with owner_id " + ownerId + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find salon by owner: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Workplace workplace) throws DatabaseException, EntityNotFoundException {
        String sql = "UPDATE salon SET name = ?, number_of_stations = ?, owner_id = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, workplace.getName());
            pstmt.setInt(2, workplace.getNumberOfStations());
            pstmt.setInt(3, workplace.getOwnerId());
            pstmt.setInt(4, workplace.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Salon with id " + workplace.getId() + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update salon: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "DELETE FROM salon WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Salon with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete salon: " + e.getMessage(), e);
        }
    }

    private Workplace mapResultSetToWorkplace(ResultSet rs) throws SQLException {
        return new Workplace(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("number_of_stations"),
            rs.getInt("owner_id")
        );
    }
}
