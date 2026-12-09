package hotelhub.model.room;

import hotelhub.model.value.RoomNumber;

public class SuiteRoomFactory implements RoomFactory {

    @Override
    public String typeCode() {
        return "SUITE";
    }

    @Override
    public Room createRoom(RoomNumber number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}