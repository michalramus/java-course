package ovh.ramus.exceptions;

/**
 * Exception thrown when a requested entity is not found in the database
 */
public class EntityNotFoundException extends Exception {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
