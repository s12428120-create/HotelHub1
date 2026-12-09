package hotelhub.repository.memory;

import hotelhub.model.value.RoomNumber;
import hotelhub.repository.RoomRepository;
import hotelhub.model.room.Room;

public class InMemoryRoomRepository
        extends InMemoryRepository<Room, RoomNumber>
        implements RoomRepository {

    @Override
    protected RoomNumber getId(Room entity) {
        return entity.number();
    }
}