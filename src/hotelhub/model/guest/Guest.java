package hotelhub.model.guest;

import hotelhub.exception.InvalidGuestDataException;
import hotelhub.model.value.Email;
import hotelhub.model.value.PhoneNumber;

import java.util.Optional;

public class Guest {

    private final String name;
    private final Email email;
    private final Optional<PhoneNumber> phone;
    private final MembershipLevel membership;

    public Guest(String name, Email email,
                 Optional<PhoneNumber> phone,
                 MembershipLevel membership) {

        if (name == null || name.isBlank()) {
            throw new InvalidGuestDataException(
                    "Guest name is required");
        }

        if (email == null || phone == null || membership == null) {
            throw new InvalidGuestDataException(
                    "Invalid guest data");
        }

        this.name = name.trim();
        this.email = email;
        this.phone = phone;
        this.membership = membership;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public Optional<PhoneNumber> phone() {
        return phone;
    }

    public MembershipLevel membership() {
        return membership;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Guest other = (Guest) obj;

        return email.equals(other.email);
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }
}