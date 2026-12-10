package hotelhub.model.booking;

import hotelhub.exception.InvalidBookingException;
import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.model.guest.Guest;
import hotelhub.model.room.Room;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;
import hotelhub.payment.PaymentRecord;
import hotelhub.payment.RefundRecord;
import hotelhub.pricing.ExtraService;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public class Booking {

    private final BookingId id;
    private final Guest guest;
    private final Room room;
    private final DateRange stay;
    private final Money quotedTotal;
    private final Set<ExtraService> extras;
    private final String specialRequests;

    private Optional<PaymentRecord> payment;
    private Optional<RefundRecord> refund;
    private BookingState state;

    Booking(BookingId id,
            Guest guest,
            Room room,
            DateRange stay,
            Money quotedTotal,
            Set<ExtraService> extras,
            String specialRequests) {

        this.id = id;
        this.guest = guest;
        this.room = room;
        this.stay = stay;
        this.quotedTotal = quotedTotal;
        this.extras = Set.copyOf(extras);
        this.specialRequests = specialRequests;

        this.payment = Optional.empty();
        this.refund = Optional.empty();
        this.state = new PendingState();
    }

    public BookingId id() {
        return id;
    }

    public Guest guest() {
        return guest;
    }

    public Room room() {
        return room;
    }

    public DateRange stay() {
        return stay;
    }

    public Money quotedTotal() {
        return quotedTotal;
    }

    public Set<ExtraService> extras() {
        return extras;
    }

    public String specialRequests() {
        return specialRequests;
    }

    public BookingStatus status() {
        return state.status();
    }

    public Optional<PaymentRecord> payment() {
        return payment;
    }

    public Money paidAmount() {
        return payment.map(PaymentRecord::amount)
                .orElse(Money.zero());
    }

    public Optional<RefundRecord> refund() {
        return refund;
    }

    public void requireAllowed(BookingAction action) {

        if (!state.allowedActions().contains(action)) {
            throw new InvalidStateTransitionException(
                    "Action " + action +
                            " is not allowed in state " + status()
            );
        }
    }

    public void pay(PaymentRecord payment) {

        requireAllowed(BookingAction.PAY);

        if (payment == null
                || payment.amount() == null
                || !payment.amount().isPositive()) {

            throw new InvalidBookingException(
                    "Payment amount must be positive"
            );
        }

        state.pay(this, payment);
    }

    public void checkIn(LocalDate today) {

        requireAllowed(BookingAction.CHECK_IN);
        state.checkIn(this, today);
    }

    public void checkOut() {

        requireAllowed(BookingAction.CHECK_OUT);
        state.checkOut(this);
    }

    public void cancel(Optional<RefundRecord> refund) {

        requireAllowed(BookingAction.CANCEL);

        if (refund == null) {
            throw new InvalidBookingException(
                    "Refund Optional cannot be null"
            );
        }

        if (refund.isPresent()) {

            Money amount = refund.get().amount();

            if (amount == null
                    || amount.amount().signum() < 0) {

                throw new InvalidBookingException(
                        "Invalid refund amount"
                );
            }

            if (amount.amount()
                    .compareTo(paidAmount().amount()) > 0) {

                throw new InvalidBookingException(
                        "Refund cannot exceed paid amount"
                );
            }
        }

        state.cancel(this, refund);
    }

    public void markNoShow(LocalDate today) {

        requireAllowed(BookingAction.MARK_NO_SHOW);
        state.markNoShow(this, today);
    }

    public void discard() {

        requireAllowed(BookingAction.DISCARD);
        state.discard(this);
    }

    public void undoCheckIn() {
        state.undoCheckIn(this);
    }

    public void undoCheckOut() {
        state.undoCheckOut(this);
    }

    public void undoCancel() {
        state.undoCancel(this);
    }

    void requireCurrentState(BookingState expected) {

        if (this.state != expected) {

            throw new InvalidStateTransitionException(
                    "Operation must use the current booking state"
            );
        }
    }

    void setState(BookingState state) {
        this.state = state;
    }

    void setPayment(PaymentRecord payment) {
        this.payment = Optional.of(payment);
    }

    void setRefund(Optional<RefundRecord> refund) {
        this.refund = refund;
    }
}