
package hotelhub.service;

import hotelhub.exception.EntityNotFoundException;
import hotelhub.model.booking.Booking;
import hotelhub.model.housekeeping.HousekeepingTask;
import hotelhub.model.room.Room;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.RoomNumber;
import hotelhub.repository.HousekeepingTaskRepository;

import java.time.Clock;
import java.util.List;

public class HousekeepingService {

    private final HousekeepingTaskRepository taskRepository;
    private final RoomService roomService;
    private final Clock clock;

    public HousekeepingService(
            HousekeepingTaskRepository taskRepository,
            RoomService roomService,
            Clock clock) {

        this.taskRepository = taskRepository;
        this.roomService = roomService;
        this.clock = clock;
    }

    public void createTask(Booking booking) {

        HousekeepingTask task = new HousekeepingTask(
                booking.id(),
                booking.room().number(),
                clock.instant()
        );

        taskRepository.save(task);
    }

    public void removeTask(BookingId bookingId) {
        taskRepository.delete(bookingId);
    }

    public List<HousekeepingTask> listOpenTasks() {

        return taskRepository.findAll()
                .stream()
                .filter(HousekeepingTask::isOpen)
                .toList();
    }

    public void completeTask(RoomNumber roomNumber) {

        HousekeepingTask task = taskRepository
                .findOpenByRoom(roomNumber)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No open housekeeping task for room: "
                                        + roomNumber
                        )
                );

        Room room = roomService.find(roomNumber);

        roomService.markCleaned(room);

        task.complete();

        taskRepository.save(task);
    }
}
