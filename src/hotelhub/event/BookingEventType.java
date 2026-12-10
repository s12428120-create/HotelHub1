package hotelhub.event;

public enum BookingEventType {

    CREATED,
    CONFIRMED,
    CHECKED_IN,
    CHECKED_OUT,
    CANCELLED,
    NO_SHOW,

    CREATION_UNDONE,
    CHECK_IN_UNDONE,
    CHECK_OUT_UNDONE,
    CANCELLATION_UNDONE
}
