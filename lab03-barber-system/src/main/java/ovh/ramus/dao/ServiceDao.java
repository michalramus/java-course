package ovh.ramus.dao;

import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Service;

import java.util.List;

public interface ServiceDao {
    void create(Service service) throws DatabaseException;
    List<Service> findAll() throws DatabaseException;
    Service findById(int id) throws DatabaseException, EntityNotFoundException;
    Service findByServiceName(String serviceName) throws DatabaseException, EntityNotFoundException;
    void update(Service service) throws DatabaseException, EntityNotFoundException;
    void delete(int id) throws DatabaseException, EntityNotFoundException;
}
