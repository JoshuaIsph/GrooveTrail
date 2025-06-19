package at.qe.skeleton.exceptions;

public class RaspberryNotReachableException extends RuntimeException {
    public RaspberryNotReachableException(String message) {
        super(message);
    }

    public RaspberryNotReachableException(String message, Throwable cause) {
        super(message, cause);
    }
}