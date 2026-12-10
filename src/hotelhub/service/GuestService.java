package hotelhub.service;

import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.InvalidGuestDataException;
import hotelhub.model.guest.Guest;
import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.value.Email;
import hotelhub.model.value.PhoneNumber;
import hotelhub.repository.GuestRepository;

import java.util.Optional;

public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public Guest register(String name, Email email, Optional<PhoneNumber> phone, MembershipLevel membership) {

        if (guestRepository.findById(email).isPresent()) {
            throw new InvalidGuestDataException("Guest already exists: " + email);
        }

        Guest guest = new Guest(name, email, phone, membership);

        guestRepository.save(guest);

        return guest;
    }

    public Guest find(Email email) {

        return guestRepository.findById(email)
                .orElseThrow(() -> new EntityNotFoundException("Guest not found: " + email));
    }
}