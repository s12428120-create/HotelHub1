package hotelhub.ui;

import hotelhub.app.ApplicationContext;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CancelBookingCommand;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.booking.Booking;
import hotelhub.model.booking.BookingStatus;
import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;
import hotelhub.model.value.*;
import hotelhub.model.housekeeping.HousekeepingTask;
import hotelhub.model.value.TaskStatus;
import hotelhub.event.BookingEventType;
import hotelhub.notification.*;
import hotelhub.pricing.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class AcceptanceScenarioRunner {

    private final Supplier<ApplicationContext> contextFactory;

    public AcceptanceScenarioRunner(
            Supplier<ApplicationContext> contextFactory) {
        this.contextFactory = contextFactory;
    }

    public List<ScenarioResult> runAll() {

        List<ScenarioResult> results = new ArrayList<>();

        // PRICING

        results.add(run("P1", "174.00",
                c -> price(c, MembershipLevel.REGULAR,
                        "50.00", "2027-03-10", "2027-03-13",
                        Set.of()),
                "174.00"::equals));

        results.add(run("P2", "231.42",
                c -> price(c, MembershipLevel.SILVER,
                        "90.00", "2027-11-05", "2027-11-07",
                        Set.of(ExtraService.EXTRA_BED)),
                "231.42"::equals));

        results.add(run("P3", "1702.56",
                c -> price(c, MembershipLevel.GOLD,
                        "205.00", "2027-07-01", "2027-07-09",
                        Set.of(
                                ExtraService.AIRPORT_PICKUP,
                                ExtraService.LATE_CHECKOUT)),
                "1702.56"::equals));

        results.add(run("P4", "266.22", c -> {
            c.pricingService().switchPolicy(
                    new RamadanOfferPolicy());

            return price(c, MembershipLevel.REGULAR,
                    "90.00", "2027-02-15", "2027-02-18",
                    Set.of());
        }, "266.22"::equals));

        results.add(run("P5", "231.42 unchanged", c -> {
            Booking booking = createBooking(
                    c, MembershipLevel.SILVER, "90.00",
                    "2027-11-05", "2027-11-07",
                    Set.of(ExtraService.EXTRA_BED), true);

            String before = money(booking.quotedTotal());

            c.pricingService().switchPolicy(
                    new RamadanOfferPolicy());

            String after = money(booking.quotedTotal());

            return before.equals(after)
                    ? after + " unchanged"
                    : before + " changed to " + after;
        }, "231.42 unchanged"::equals));

        // PAYMENTS: Y1

        results.add(run("Y1", "CONFIRMED", c -> {
            Booking booking = createP1(c);

            c.paymentService().switchProvider(
                    hotelhub.payment.ProviderId.PAYFAST);

            c.lifecycleService().pay(booking.id());

            return booking.status().name();
        }, "CONFIRMED"::equals));

        // Y2 AND Y3 SHARE THE SAME BOOKING

        ApplicationContext paymentContext = contextFactory.get();

        Booking y2 = createBooking(
                paymentContext,
                MembershipLevel.REGULAR,
                "205.00",
                "2027-11-01",
                "2027-11-21",
                Set.of(),
                true);

        paymentContext.paymentService().switchProvider(
                hotelhub.payment.ProviderId.GLOBALPAY);

        results.add(runOn("Y2", "DECLINED; PENDING",
                paymentContext, c -> {
                    try {
                        c.lifecycleService().pay(y2.id());
                        return "NOT DECLINED; " + y2.status();
                    } catch (PaymentDeclinedException e) {
                        return "DECLINED; " + y2.status();
                    }
                }, "DECLINED; PENDING"::equals));

        results.add(runOn("Y3", "CONFIRMED",
                paymentContext, c -> {
                    c.paymentService().switchProvider(
                            hotelhub.payment.ProviderId.PAYFAST);

                    c.lifecycleService().pay(y2.id());

                    return y2.status().name();
                }, "CONFIRMED"::equals));

        // REFUNDS

        results.add(refundScenario("R1", "174.00",
                "2027-03-01", false));

        results.add(refundScenario("R2", "87.00",
                "2027-03-06", false));

        results.add(refundScenario("R3", "0.00",
                "2027-03-09", false));

        results.add(refundScenario("R4", "1702.56",
                "2027-06-30", true));

        results.add(run("R5", "CANCELLED; NO REFUND", c -> {
            c.clock().setDate(
                    LocalDate.of(2027, 3, 1));

            Booking booking = createP1(c);

            c.lifecycleService().cancel(booking.id());

            return booking.status() == BookingStatus.CANCELLED
                    && booking.refund().isEmpty()
                    ? "CANCELLED; NO REFUND"
                    : "INCORRECT";
        }, "CANCELLED; NO REFUND"::equals));

        // ROOM AND LIFECYCLE

        results.add(run("L1", "REJECTED", c -> {
            register(c, MembershipLevel.REGULAR, true);

            createInRoom(c, 201,
                    "2027-03-10", "2027-03-13");

            try {
                createInRoom(c, 201,
                        "2027-03-12", "2027-03-14");

                return "ACCEPTED";
            } catch (RuntimeException e) {
                return "REJECTED";
            }
        }, "REJECTED"::equals));

        results.add(run("L2", "ACCEPTED", c -> {
            register(c, MembershipLevel.REGULAR, true);

            createInRoom(c, 201,
                    "2027-03-10", "2027-03-13");

            createInRoom(c, 201,
                    "2027-03-13", "2027-03-15");

            return "ACCEPTED";
        }, "ACCEPTED"::equals));

        results.add(run("L3", "REJECTED", c -> {
            register(c, MembershipLevel.REGULAR, true);

            try {
                createInRoom(c, 302,
                        "2027-03-10", "2027-03-13");

                return "ACCEPTED";
            } catch (RuntimeException e) {
                return "REJECTED";
            }
        }, "REJECTED"::equals));

        results.add(run("L4", "INVALID STATE", c -> {
            c.clock().setDate(
                    LocalDate.of(2027, 3, 10));

            Booking booking = createP1(c);

            try {
                c.lifecycleService().checkIn(booking.id());
                return "ACCEPTED";
            } catch (InvalidStateTransitionException e) {
                return "INVALID STATE";
            }
        }, "INVALID STATE"::equals));

        results.add(run("L5", "FULL FLOW PASSED", c -> {
            c.clock().setDate(
                    LocalDate.of(2027, 3, 10));

            register(c, MembershipLevel.REGULAR, true);

            Booking booking = createInRoom(
                    c, 201, "2027-03-10", "2027-03-11");

            String output = capture(() -> {
                c.lifecycleService().pay(booking.id());
                c.lifecycleService().checkIn(booking.id());
                c.lifecycleService().checkOut(booking.id());
            });

            Set<BookingEventType> events =
                    new HashSet<>();

            for (AuditEntry entry :
                    c.auditLogRepository().findAll()) {
                events.add(entry.type());
            }

            boolean correct =
                    booking.status() == BookingStatus.CHECKED_OUT
                            && booking.room().status() == RoomStatus.DIRTY
                            && c.housekeepingService().listOpenTasks()
                            .stream()
                            .anyMatch(t ->
                                    t.bookingId().equals(booking.id()))
                            && events.containsAll(EnumSet.of(
                            BookingEventType.CREATED,
                            BookingEventType.CONFIRMED,
                            BookingEventType.CHECKED_IN,
                            BookingEventType.CHECKED_OUT))
                            && output.contains("EMAIL")
                            && output.contains("SMS");

            return correct ? "FULL FLOW PASSED" : "FAILED";
        }, "FULL FLOW PASSED"::equals));

        results.add(run("L6", "AVAILABLE; COMPLETED", c -> {
            c.clock().setDate(
                    LocalDate.of(2027, 3, 10));

            register(c, MembershipLevel.REGULAR, true);

            Booking booking = createInRoom(
                    c, 201, "2027-03-10", "2027-03-11");

            c.lifecycleService().pay(booking.id());
            c.lifecycleService().checkIn(booking.id());
            c.lifecycleService().checkOut(booking.id());

            c.housekeepingService().completeTask(
                    booking.room().number());

            HousekeepingTask task =
                    c.taskRepository().findById(booking.id())
                            .orElseThrow();

            return booking.room().status() == RoomStatus.AVAILABLE
                    && task.status() == TaskStatus.COMPLETED
                    ? "AVAILABLE; COMPLETED"
                    : "FAILED";
        }, "AVAILABLE; COMPLETED"::equals));

        results.add(run("L7", "EMAIL ONLY", c -> {

            Booking booking = createBooking(
                    c,
                    MembershipLevel.REGULAR,
                    "50.00",
                    "2027-03-10",
                    "2027-03-13",
                    Set.of(),
                    false
            );

            String output = capture(
                    () -> c.lifecycleService().pay(booking.id()));

            return output.contains("EMAIL")
                    && !output.contains("SMS")
                    ? "EMAIL ONLY"
                    : "INCORRECT NOTIFICATION";

        }, "EMAIL ONLY"::equals));

        results.add(run("L8", "REJECTED", c -> {
            try {
                Email.of("ahmad.mail.com");
                return "ACCEPTED";
            } catch (RuntimeException e) {
                return "REJECTED";
            }
        }, "REJECTED"::equals));

        // UNDO AND REDO: SAME CONTEXT

        ApplicationContext undoContext = contextFactory.get();

        Booking undoBooking = prepareUndoFlow(undoContext);

        results.add(runOn("U1", "CHECKED_IN; OCCUPIED; NO TASK",
                undoContext, c -> {
                    c.commandHistory().undo();

                    boolean noTask =
                            c.taskRepository()
                                    .findById(undoBooking.id())
                                    .isEmpty();

                    return undoBooking.status()
                            == BookingStatus.CHECKED_IN
                            && undoBooking.room().status()
                            == RoomStatus.OCCUPIED
                            && noTask
                            ? "CHECKED_IN; OCCUPIED; NO TASK"
                            : "FAILED";
                }, "CHECKED_IN; OCCUPIED; NO TASK"::equals));

        results.add(runOn("U2", "CHECKED_OUT; DIRTY; TASK",
                undoContext, c -> {
                    c.commandHistory().redo();

                    boolean hasTask =
                            c.taskRepository()
                                    .findById(undoBooking.id())
                                    .filter(HousekeepingTask::isOpen)
                                    .isPresent();

                    return undoBooking.status()
                            == BookingStatus.CHECKED_OUT
                            && undoBooking.room().status()
                            == RoomStatus.DIRTY
                            && hasTask
                            ? "CHECKED_OUT; DIRTY; TASK"
                            : "FAILED";
                }, "CHECKED_OUT; DIRTY; TASK"::equals));

        results.add(run("U3", "BLOCKED; CANCELLED", c -> {
            c.clock().setDate(
                    LocalDate.of(2027, 3, 1));

            Booking booking = createP1(c);

            c.lifecycleService().pay(booking.id());

            c.commandHistory().execute(
                    new CancelBookingCommand(
                            c.lifecycleService(),
                            booking.id()));

            try {
                c.commandHistory().undo();
                return "UNDO ALLOWED";
            } catch (UndoNotAllowedException e) {
                return booking.status() == BookingStatus.CANCELLED
                        ? "BLOCKED; CANCELLED"
                        : "INCORRECT STATUS";
            }
        }, "BLOCKED; CANCELLED"::equals));

        return List.copyOf(results);
    }

    private ScenarioResult run(
            String id,
            String expected,
            Function<ApplicationContext, String> action,
            Predicate<String> check) {

        return runOn(id, expected, contextFactory.get(),
                action, check);
    }

    private ScenarioResult runOn(
            String id,
            String expected,
            ApplicationContext context,
            Function<ApplicationContext, String> action,
            Predicate<String> check) {

        try {
            String actual = action.apply(context);

            return new ScenarioResult(
                    id, expected, actual, check.test(actual));

        } catch (Exception e) {
            return new ScenarioResult(
                    id,
                    expected,
                    e.getClass().getSimpleName()
                            + ": " + e.getMessage(),
                    false);
        }
    }

    private String price(
            ApplicationContext c,
            MembershipLevel membership,
            String nightlyCharge,
            String checkIn,
            String checkOut,
            Set<ExtraService> extras) {

        Booking booking = createBooking(
                c, membership, nightlyCharge,
                checkIn, checkOut, extras, true);

        return money(booking.quotedTotal());
    }

    private Booking createP1(ApplicationContext c) {
        return createBooking(
                c,
                MembershipLevel.REGULAR,
                "50.00",
                "2027-03-10",
                "2027-03-13",
                Set.of(),
                true);
    }

    private Booking createBooking(
            ApplicationContext c,
            MembershipLevel membership,
            String roomCharge,
            String checkIn,
            String checkOut,
            Set<ExtraService> extras,
            boolean withPhone) {

        Email email = register(c, membership, withPhone);

        Room room = findRoom(c, roomCharge);

        return c.bookingService().create(
                new BookingRequest(
                        email,
                        room.number(),
                        LocalDate.parse(checkIn),
                        LocalDate.parse(checkOut),
                        extras,
                        "Acceptance test"
                ));
    }

    private Email register(
            ApplicationContext c,
            MembershipLevel membership,
            boolean withPhone) {

        Email email = Email.of("acceptance@example.com");

        c.guestService().register(
                "Acceptance Guest",
                email,
                withPhone
                        ? Optional.of(PhoneNumber.of("0599000000"))
                        : Optional.empty(),
                membership
        );

        return email;
    }

    private Room findRoom(
            ApplicationContext c,
            String charge) {

        BigDecimal expected = new BigDecimal(charge);

        return c.roomService().listAll()
                .stream()
                .filter(room -> room.status() == RoomStatus.AVAILABLE)
                .filter(room ->
                        room.roomCharge(1).amount()
                                .compareTo(expected) == 0)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No available room with charge " + charge));
    }

    private Booking createInRoom(
            ApplicationContext c,
            int roomNumber,
            String checkIn,
            String checkOut) {

        Email email = Email.of("acceptance@example.com");

        return c.bookingService().create(
                new BookingRequest(
                        email,
                        RoomNumber.of(roomNumber),
                        LocalDate.parse(checkIn),
                        LocalDate.parse(checkOut),
                        Set.of(),
                        "Acceptance test"
                ));
    }

    private ScenarioResult refundScenario(
            String id,
            String expected,
            String today,
            boolean gold) {

        return run(id, expected, c -> {
            c.clock().setDate(LocalDate.parse(today));

            Booking booking = gold
                    ? createBooking(
                    c,
                    MembershipLevel.GOLD,
                    "205.00",
                    "2027-07-01",
                    "2027-07-09",
                    Set.of(
                            ExtraService.AIRPORT_PICKUP,
                            ExtraService.LATE_CHECKOUT),
                    true)
                    : createP1(c);

            c.lifecycleService().pay(booking.id());
            c.lifecycleService().cancel(booking.id());

            return booking.refund()
                    .map(refund -> money(refund.amount()))
                    .orElse("0.00");
        }, expected::equals);
    }

    private Booking prepareUndoFlow(ApplicationContext c) {

        c.clock().setDate(
                LocalDate.of(2027, 3, 10));

        register(c, MembershipLevel.REGULAR, true);

        Booking booking = createInRoom(
                c, 201, "2027-03-10", "2027-03-11");

        c.lifecycleService().pay(booking.id());

        c.commandHistory().execute(
                new CheckInCommand(
                        c.lifecycleService(), booking.id()));

        c.commandHistory().execute(
                new CheckOutCommand(
                        c.lifecycleService(), booking.id()));

        return booking;
    }

    private String money(Money value) {
        return value.amount()
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String capture(Runnable action) {

        PrintStream original = System.out;

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        try (PrintStream temporary =
                     new PrintStream(buffer)) {

            System.setOut(temporary);
            action.run();

        } finally {
            System.setOut(original);
        }

        return buffer.toString();
    }
}
