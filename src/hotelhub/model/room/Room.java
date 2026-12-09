package hotelhub.model.room;

import hotelhub.exception.RoomNotReadyException;
import hotelhub.model.value.Money;
import hotelhub.model.value.RoomNumber;

import java.util.Objects;

public abstract class Room {

    private final RoomNumber number;
    private RoomStatus status;

    protected Room(RoomNumber number, RoomStatus status) {
        this.number = Objects.requireNonNull(number);
        this.status = Objects.requireNonNull(status);
    }

    public RoomNumber number() {
        return number;
    }

    public RoomStatus status() {
        return status;
    }

    public boolean isBookable() {
        return status != RoomStatus.MAINTENANCE;
    }

    public abstract String typeCode();

    public abstract Money roomCharge(int nights);

    public void occupy() {
        if (status != RoomStatus.AVAILABLE) {
            throw new RoomNotReadyException(
                    "Room is not available");
        }

        status = RoomStatus.OCCUPIED;
    }

    public void checkOut() {
        if (status != RoomStatus.OCCUPIED) {
            throw new RoomNotReadyException(
                    "Room is not occupied");
        }

        status = RoomStatus.DIRTY;
    }

    public void markCleaned() {
        if (status != RoomStatus.DIRTY) {
            throw new RoomNotReadyException(
                    "Room is not dirty");
        }

        status = RoomStatus.AVAILABLE;
    }

    public void releaseOccupancy() {
        if (status != RoomStatus.OCCUPIED) {
            throw new RoomNotReadyException(
                    "Room is not occupied");
        }

        status = RoomStatus.AVAILABLE;
    }

    public void restoreOccupancy() {
        if (status != RoomStatus.DIRTY) {
            throw new RoomNotReadyException(
                    "Room is not dirty");
        }

        status = RoomStatus.OCCUPIED;
    }
}