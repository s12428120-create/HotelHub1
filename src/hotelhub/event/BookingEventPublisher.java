package hotelhub.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BookingEventPublisher {

    private final Map<BookingEventType, List<BookingObserver>>
            subscribers = new EnumMap<>(BookingEventType.class);

    public void subscribe(BookingObserver observer,
                          Set<BookingEventType> types) {

        for (BookingEventType type : types) {
            subscribers
                    .computeIfAbsent(type, key -> new ArrayList<>())
                    .add(observer);
        }
    }

    public void publish(BookingEvent event) {

        List<BookingObserver> observers =
                subscribers.getOrDefault(event.type(), List.of());

        for (BookingObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
