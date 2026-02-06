package ovh.ramus.dao_imp.sqlite;

import ovh.ramus.dao.PersonDao;
import ovh.ramus.database.DatabaseManager;
import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Person;
import ovh.ramus.models.PersonRole;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonDaoSqlite implements PersonDao {
    private final DatabaseManager dbManager;

    public PersonDaoSqlite(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void create(Person person) throws DatabaseException {
        String sql = "INSERT INTO person (salon_id, name, role) VALUES (?, ?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (person.getSalonId() != null) {
                pstmt.setInt(1, person.getSalonId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, person.getName());
            pstmt.setString(3, person.getRole().name());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                person.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create person: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Person> findAll() throws DatabaseException {
        String sql = "SELECT * FROM person";
        List<Person> persons = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                persons.add(mapResultSetToPerson(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find all persons: " + e.getMessage(), e);
        }
        
        return persons;
    }

    @Override
    public Person findById(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "SELECT * FROM person WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPerson(rs);
            } else {
                throw new EntityNotFoundException("Person with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find person by id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Person> findBySalonId(int salonId) throws DatabaseException {
        String sql = "SELECT * FROM person WHERE salon_id = ?";
        List<Person> persons = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, salonId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                persons.add(mapResultSetToPerson(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find persons by salon: " + e.getMessage(), e);
        }
        
        return persons;
    }

    @Override
    public List<Person> findByRole(PersonRole role) throws DatabaseException {
        String sql = "SELECT * FROM person WHERE role = ?";
        List<Person> persons = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                persons.add(mapResultSetToPerson(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find persons by role: " + e.getMessage(), e);
        }
        
        return persons;
    }

    @Override
    public List<Person> findBySalonIdAndRole(int salonId, PersonRole role) throws DatabaseException {
        String sql = "SELECT * FROM person WHERE salon_id = ? AND role = ?";
        List<Person> persons = new ArrayList<>();
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, salonId);
            pstmt.setString(2, role.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                persons.add(mapResultSetToPerson(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find persons by salon and role: " + e.getMessage(), e);
        }
        
        return persons;
    }

    @Override
    public void update(Person person) throws DatabaseException, EntityNotFoundException {
        String sql = "UPDATE person SET salon_id = ?, name = ?, role = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (person.getSalonId() != null) {
                pstmt.setInt(1, person.getSalonId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, person.getName());
            pstmt.setString(3, person.getRole().name());
            pstmt.setInt(4, person.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Person with id " + person.getId() + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update person: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException, EntityNotFoundException {
        String sql = "DELETE FROM person WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new EntityNotFoundException("Person with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete person: " + e.getMessage(), e);
        }
    }

    private Person mapResultSetToPerson(ResultSet rs) throws SQLException {
        Integer salonId = rs.getInt("salon_id");
        if (rs.wasNull()) {
            salonId = null;
        }
        
        return new Person(
            rs.getInt("id"),
            salonId,
            rs.getString("name"),
            PersonRole.valueOf(rs.getString("role"))
        );
    }
}
