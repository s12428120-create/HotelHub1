package hotelhub.app;

import hotelhub.model.room.*;
import hotelhub.infrastructure.RoomLoader;
import hotelhub.repository.RoomRepository;
import hotelhub.repository.memory.InMemoryRoomRepository;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {

        RoomFactoryRegistry registry =
                new RoomFactoryRegistry();

        registry.register(new SingleRoomFactory());
        registry.register(new DoubleRoomFactory());
        registry.register(new SuiteRoomFactory());

        RoomRepository roomRepository =
                new InMemoryRoomRepository();

        RoomLoader loader =
                new RoomLoader(registry, roomRepository);

        int count = loader.load(Path.of("rooms.txt"));

        System.out.println("Loaded rooms: " + count);

        for (Room room : roomRepository.findAll()) {

            System.out.println(
                    room.number() + " " +
                            room.typeCode() + " " +
                            room.status() + " " +
                            room.roomCharge(1)
            );
        }
    }
}