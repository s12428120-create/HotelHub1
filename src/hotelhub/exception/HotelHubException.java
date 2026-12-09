package hotelhub.exception;

public abstract class HotelHubException extends RuntimeException {

    protected HotelHubException(String message) {
        super(message);
    }
}