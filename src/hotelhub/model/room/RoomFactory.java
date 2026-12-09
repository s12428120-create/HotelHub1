package hotelhub.model.room;

import hotelhub.model.value.RoomNumber;

public interface RoomFactory {

    String typeCode();

    Room createRoom(RoomNumber number, RoomStatus status);
}