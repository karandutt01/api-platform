package management.exception;

public class ApiAlreadyExistsException extends RuntimeException {
    public ApiAlreadyExistsException(String message) {
        super(message);
    }
}
