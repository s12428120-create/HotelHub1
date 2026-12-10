package hotelhub.service;

import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.model.room.Room;
import hotelhub.model.value.RoomNumber;
import hotelhub.repository.RoomRepository;

import java.util.List;

public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room find(RoomNumber number) {
        return roomRepository.findById(number)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + number));
    }

    public List<Room> listAll() {
        return roomRepository.findAll();
    }

    public void assertBookable(Room room) {
        if (!room.isBookable()) {
            throw new RoomNotAvailableException("Room is not available for booking");
        }
    }

    public void occupy(Room room) {
        room.occupy();
        roomRepository.save(room);
    }

    public void releaseOccupancy(Room room) {
        room.releaseOccupancy();
        roomRepository.save(room);
    }

    public void checkOut(Room room) {
        room.checkOut();
        roomRepository.save(room);
    }

    public void restoreOccupancy(Room room) {
        room.restoreOccupancy();
        roomRepository.save(room);
    }

    public void markCleaned(Room room) {
        room.markCleaned();
        roomRepository.save(room);
    }
}