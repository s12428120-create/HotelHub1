
package hotelhub.model.booking;

import java.util.Set;

public class NoShowState extends BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.NO_SHOW;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of();
    }
}
