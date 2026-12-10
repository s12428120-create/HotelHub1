package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventType;
import hotelhub.event.BookingObserver;
import hotelhub.service.HousekeepingService;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class HousekeepingObserver implements BookingObserver {

    private final HousekeepingService housekeepingService;

    private final Map<BookingEventType, Consumer<BookingEvent>> actions =
            new EnumMap<>(BookingEventType.class);

    public HousekeepingObserver(HousekeepingService housekeepingService) {

        this.housekeepingService =
                java.util.Objects.requireNonNull(housekeepingService);

        actions.put(
                BookingEventType.CHECKED_OUT,
                event -> housekeepingService.createTask(event.booking())
        );

        actions.put(
                BookingEventType.CHECK_OUT_UNDONE,
                event -> housekeepingService.removeTask(event.booking().id())
        );
    }

    @Override
    public void onEvent(BookingEvent event) {

        Consumer<BookingEvent> action = actions.get(event.type());

        if (action != null) {
            action.accept(event);
        }
    }
}
