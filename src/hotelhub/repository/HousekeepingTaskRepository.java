package hotelhub.repository;

import hotelhub.model.housekeeping.HousekeepingTask;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.RoomNumber;

import java.util.Optional;

public interface HousekeepingTaskRepository
        extends Repository<HousekeepingTask, BookingId> {

    Optional<HousekeepingTask> findOpenByRoom(RoomNumber room);

}
