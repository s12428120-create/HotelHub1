
package hotelhub.model.booking;

public enum BookingStatus {

    PENDING(true, false),
    CONFIRMED(true, true),
    CHECKED_IN(true, true),
    CHECKED_OUT(false, true),
    CANCELLED(false, false),
    NO_SHOW(false, false);

    private final boolean holdsRoom;
    private final boolean revenueBearing;

    BookingStatus(boolean holdsRoom, boolean revenueBearing) {
        this.holdsRoom = holdsRoom;
        this.revenueBearing = revenueBearing;
    }

    public boolean holdsRoom() {
        return holdsRoom;
    }

    public boolean isRevenueBearing() {
        return revenueBearing;
    }
}
