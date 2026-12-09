package hotelhub.model.value;

import hotelhub.exception.InvalidGuestDataException;

public final class PhoneNumber {

    private final String value;

    private PhoneNumber(String value) {
        this.value = value;
    }

    public static PhoneNumber of(String raw) {

        if (raw == null || raw.isBlank()) {
            throw new InvalidGuestDataException("Invalid phone number");
        }

        return new PhoneNumber(raw.trim());
    }

    public String value() {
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

        PhoneNumber other = (PhoneNumber) obj;

        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}