package hotelhub.repository.memory;

import hotelhub.model.guest.Guest;
import hotelhub.model.value.Email;
import hotelhub.repository.GuestRepository;

public class InMemoryGuestRepository
        extends InMemoryRepository<Guest, Email>
        implements GuestRepository {

    @Override
    protected Email getId(Guest entity) {
        return entity.email();
    }
}