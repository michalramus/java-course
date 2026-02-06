package ovh.ramus.dao;

import ovh.ramus.exceptions.DatabaseException;
import ovh.ramus.exceptions.EntityNotFoundException;
import ovh.ramus.models.Person;
import ovh.ramus.models.PersonRole;

import java.util.List;

public interface PersonDao {
    void create(Person person) throws DatabaseException;
    List<Person> findAll() throws DatabaseException;
    Person findById(int id) throws DatabaseException, EntityNotFoundException;
    List<Person> findBySalonId(int salonId) throws DatabaseException;
    List<Person> findByRole(PersonRole role) throws DatabaseException;
    List<Person> findBySalonIdAndRole(int salonId, PersonRole role) throws DatabaseException;
    void update(Person person) throws DatabaseException, EntityNotFoundException;
    void delete(int id) throws DatabaseException, EntityNotFoundException;
}
