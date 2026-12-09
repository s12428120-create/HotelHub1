package hotelhub.model.room;
import hotelhub.exception.UnknownRoomTypeException;

import java.util.HashMap;
import java.util.Map;

public class RoomFactoryRegistry {

    private final Map<String, RoomFactory> factories =
            new HashMap<>();

    public void register(RoomFactory factory) {
        factories.put(factory.typeCode(), factory);
    }

    public RoomFactory factoryFor(String typeCode) {

        RoomFactory factory = factories.get(typeCode);

        if (factory == null) {
            throw new UnknownRoomTypeException(
                    "Unknown room type: " + typeCode);
        }

        return factory;
    }
}