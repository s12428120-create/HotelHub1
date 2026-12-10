package hotelhub.event;

public interface BookingObserver {

    void onEvent(BookingEvent event);

}
