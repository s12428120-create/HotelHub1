package hotelhub.infrastructure;

import hotelhub.exception.InvalidRoomDataException;
import hotelhub.model.room.RoomFactory;
import hotelhub.model.room.RoomFactoryRegistry;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.value.RoomNumber;
import hotelhub.repository.RoomRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class RoomLoader {

    private final RoomFactoryRegistry registry;
    private final RoomRepository roomRepository;

    public RoomLoader(RoomFactoryRegistry registry,
                      RoomRepository roomRepository) {

        this.registry = registry;
        this.roomRepository = roomRepository;
    }

    public int load(Path file) {

        List<String> lines;

        try {
            lines = Files.readAllLines(file);

        } catch (IOException e) {
            throw new InvalidRoomDataException(
                    "Cannot read file: " + file);
        }

        int count = 0;

        for (String line : lines) {

            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";", -1);

            if (parts.length != 2 && parts.length != 3) {
                throw new InvalidRoomDataException(
                        "Invalid room data: " + line);
            }

            String type = parts[0].trim();

            RoomNumber number;
            RoomStatus status = RoomStatus.AVAILABLE;

            try {

                number = RoomNumber.of(
                        Integer.parseInt(parts[1].trim()));

                if (parts.length == 3) {
                    status = RoomStatus.valueOf(
                            parts[2].trim());
                }

            } catch (IllegalArgumentException e) {
                throw new InvalidRoomDataException(
                        "Invalid room data: " + line);
            }

            RoomFactory factory = registry.factoryFor(type);

            Room room = factory.createRoom(number, status);

            roomRepository.save(room);

            count++;
        }

        return count;
    }
}