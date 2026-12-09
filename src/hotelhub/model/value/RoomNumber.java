package hotelhub.model.value;

import hotelhub.exception.InvalidRoomDataException;

public final class RoomNumber {

    private final int value;

    private RoomNumber(int value) {
        this.value = value;
    }

    public static RoomNumber of(int value) {

        if (value <= 0) {
            throw new InvalidRoomDataException(
                    "Invalid room number: " + value);
        }

        return new RoomNumber(value);
    }

    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        RoomNumber other = (RoomNumber) obj;

        return value == other.value;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}