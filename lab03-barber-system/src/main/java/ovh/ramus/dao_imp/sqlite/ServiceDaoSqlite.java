package ovh.ramus.dao_imp.sqlite;

import ovh.ramus.dao.ServiceDao;
import ovh.ramus.database.DatabaseManager;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDaoSqlite implements ServiceDao {
    private final DatabaseManager dbManager;

    public ServiceDaoSqlite(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void create(Service service) throws DatabaseException {
        String sql = "INSERT INTO service (service_name, price) VALUES (?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, service.getServiceName());
            pstmt.setDouble(2, service.getPrice());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                service.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create service: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Service> findAll() throws DatabaseException {
        String sql = "SELECT * FROM service";
        List<Service> services = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                services.add(mapResultSetToService(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find all services: " + e.getMessage(), e);
        }
        
        return services;
    }

    @Override
    public Service findById(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM service WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToService(rs);
            } else {
                throw new EntityNotFoundException("Service with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find service by id: " + e.getMessage(), e);
        }
    }

    @Override
    public Service findByServiceName(String serviceName) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM service WHERE service_name = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, serviceName);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToService(rs);
            } else {
                throw new EntityNotFoundException("Service '" + serviceName + "' not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find service by name: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Service service) throws DatabaseException, EntityNotFoundException {
        String sql = "UPDATE service SET service_name = ?, price = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, service.getServiceName());
            pstmt.setDouble(2, service.getPrice());
            pstmt.setInt(3, service.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Service with id " + service.getId() + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update service: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "DELETE FROM service WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Service with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete service: " + e.getMessage(), e);
        }
    }

    private Service mapResultSetToService(ResultSet rs) throws SQLException {
        return new Service(
            rs.getInt("id"),
            rs.getString("service_name"),
            rs.getDouble("price")
        );
    }
}
