package hotelhub.room;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        this.number = number;
        this.status = Objects.requireNonNull(status);
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public abstract BigDecimal calculatePrice(int nights);

    public void markOccupied() {
        if (status != RoomStatus.AVAILABLE) {
            throw new IllegalStateException("Room is not available");
        }
        status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        if (status != RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Room is not occupied");
        }
        status = RoomStatus.DIRTY;
    }

    public void markCleaned() {
        if (status != RoomStatus.DIRTY) {
            throw new IllegalStateException("Room is not dirty");
        }
        status = RoomStatus.AVAILABLE;
    }
}
