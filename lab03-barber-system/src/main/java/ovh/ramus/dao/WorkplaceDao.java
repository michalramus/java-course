package ovh.ramus.dao;

import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Workplace;

import java.util.List;

public interface WorkplaceDao {
    void create(Workplace workplace) throws DatabaseException;
    List<Workplace> findAll() throws DatabaseException;
    Workplace findById(int id) throws DatabaseException, EntityNotFoundException;
    Workplace findByOwnerId(int ownerId) throws DatabaseException, EntityNotFoundException;
    void update(Workplace workplace) throws DatabaseException, EntityNotFoundException;
    void delete(int id) throws DatabaseException, EntityNotFoundException;
}
