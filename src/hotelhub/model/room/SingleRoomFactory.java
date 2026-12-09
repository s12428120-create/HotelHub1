package hotelhub.model.room;

import hotelhub.model.value.RoomNumber;

public class SingleRoomFactory implements RoomFactory {

    @Override
    public String typeCode() {
        return "SINGLE";
    }

    @Override
    public Room createRoom(RoomNumber number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}