package hotelhub.model.housekeeping;

import hotelhub.model.value.BookingId;
import hotelhub.model.value.RoomNumber;
import hotelhub.model.value.TaskStatus;

import java.time.Instant;
import java.util.Objects;

public class HousekeepingTask {

    private final BookingId bookingId;
    private final RoomNumber roomNumber;
    private TaskStatus status;
    private final Instant createdAt;

    public HousekeepingTask(
            BookingId bookingId,
            RoomNumber roomNumber,
            Instant createdAt) {

        this.bookingId = Objects.requireNonNull(bookingId);
        this.roomNumber = Objects.requireNonNull(roomNumber);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.status = TaskStatus.OPEN;
    }

    public void complete() {
        this.status = TaskStatus.COMPLETED;
    }

    public boolean isOpen() {
        return this.status == TaskStatus.OPEN;
    }

    public BookingId bookingId() {
        return bookingId;
    }

    public RoomNumber roomNumber() {
        return roomNumber;
    }

    public TaskStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
