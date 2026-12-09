package hotelhub.model.room;

import hotelhub.model.value.RoomNumber;

public class DoubleRoomFactory implements RoomFactory {

    @Override
    public String typeCode() {
        return "DOUBLE";
    }

    @Override
    public Room createRoom(RoomNumber number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}