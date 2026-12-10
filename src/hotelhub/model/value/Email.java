package hotelhub.model.value;

import hotelhub.exception.InvalidEmailException;

public final class Email {

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Email of(String raw) {

        if (raw == null ||
                !raw.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new InvalidEmailException(
                    "Invalid email: " + raw);
        }

        return new Email(raw.trim());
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

        Email other = (Email) obj;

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