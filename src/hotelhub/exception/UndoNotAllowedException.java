package hotelhub.exception;

public class UndoNotAllowedException
        extends HotelHubException {

    private final String reason;

    public UndoNotAllowedException(String reason) {
        super(reason);
        this.reason = reason;
    }
}