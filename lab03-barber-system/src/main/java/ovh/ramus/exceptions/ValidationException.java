package ovh.ramus.exceptions;

/**
 * Exception thrown when validation of input data fails
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
