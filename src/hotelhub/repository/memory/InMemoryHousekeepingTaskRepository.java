
package hotelhub.repository.memory;

import hotelhub.model.housekeeping.HousekeepingTask;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.RoomNumber;
import hotelhub.repository.HousekeepingTaskRepository;

import java.util.Optional;

public class InMemoryHousekeepingTaskRepository
        extends InMemoryRepository<HousekeepingTask, BookingId>
        implements HousekeepingTaskRepository {

    @Override
    protected BookingId getId(HousekeepingTask entity) {
        return entity.bookingId();
    }

    @Override
    public Optional<HousekeepingTask> findOpenByRoom(RoomNumber room) {

        return findAll().stream()
                .filter(HousekeepingTask::isOpen)
                .filter(task -> task.roomNumber().equals(room))
                .findFirst();
    }
}
