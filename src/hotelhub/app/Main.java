package hotelhub.app;

import com.thirdparty.PayFastClient;
import com.thirdparty.GlobalPayGateway;

import hotelhub.command.CommandHistory;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;

import hotelhub.exception.InvalidDateRangeException;
import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.InvalidGuestDataException;

import hotelhub.infrastructure.RoomLoader;
import hotelhub.infrastructure.SettableClock;
import hotelhub.infrastructure.TextFileReportWriter;

import hotelhub.model.room.*;
import hotelhub.model.value.*;
import hotelhub.model.guest.Guest;
import hotelhub.model.guest.MembershipLevel;

import hotelhub.notification.*;
import hotelhub.payment.*;
import hotelhub.pricing.*;
import hotelhub.repository.*;
import hotelhub.repository.memory.*;
import hotelhub.service.*;

import hotelhub.ui.ManagerMenu;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        RoomFactoryRegistry registry =
                new RoomFactoryRegistry();

        registry.register(new SingleRoomFactory());
        registry.register(new DoubleRoomFactory());
        registry.register(new SuiteRoomFactory());

        SettableClock clockTest = new SettableClock();

        RoomRepository roomRepository =
                new InMemoryRoomRepository();

        RoomService roomService =
                new RoomService(roomRepository);

        HousekeepingTaskRepository taskRepository =
                new InMemoryHousekeepingTaskRepository();

        HousekeepingService housekeepingService =
                new HousekeepingService(
                        taskRepository,
                        roomService,
                        clockTest
                );

        AuditLogRepository auditLogRepository =
                new InMemoryAuditLogRepository();

        BookingEventPublisher publisher =
                new BookingEventPublisher();

        HousekeepingObserver housekeepingObserver =
                new HousekeepingObserver(
                        housekeepingService
                );

        AuditLogObserver auditLogObserver =
                new AuditLogObserver(
                        auditLogRepository
                );

        EmailNotificationObserver emailObserver =
                new EmailNotificationObserver(
                        new ConsoleEmailSender()
                );

        SmsNotificationObserver smsObserver =
                new SmsNotificationObserver(
                        new ConsoleSmsSender()
                );

        EnumSet<BookingEventType> notificationEvents =
                EnumSet.of(
                        BookingEventType.CREATED,
                        BookingEventType.CONFIRMED,
                        BookingEventType.CHECKED_IN,
                        BookingEventType.CHECKED_OUT,
                        BookingEventType.CANCELLED,
                        BookingEventType.NO_SHOW
                );

        publisher.subscribe(
                emailObserver,
                notificationEvents
        );

        publisher.subscribe(
                smsObserver,
                notificationEvents
        );

        publisher.subscribe(
                housekeepingObserver,
                EnumSet.of(
                        BookingEventType.CHECKED_OUT,
                        BookingEventType.CHECK_OUT_UNDONE
                )
        );

        publisher.subscribe(
                auditLogObserver,
                EnumSet.allOf(BookingEventType.class)
        );

        CommandHistory commandHistory =
                new CommandHistory();

        RoomLoader loader =
                new RoomLoader(registry, roomRepository);

        int count = loader.load(Path.of("rooms.txt"));

        System.out.println("Loaded rooms: " + count);

        for (Room room : roomRepository.findAll()) {

            System.out.println(
                    room.number() + " " +
                            room.typeCode() + " " +
                            room.status() + " " +
                            room.roomCharge(1)
            );
        }

        System.out.println("\n--- DateRange Test ---");

        DateRange d1 = DateRange.of(
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 15)
        );

        DateRange d2 = DateRange.of(
                LocalDate.of(2026, 12, 13),
                LocalDate.of(2026, 12, 18)
        );

        DateRange d3 = DateRange.of(
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 20)
        );

        System.out.println("Nights: " + d1.nights());

        System.out.println("Overlap: " + d1.overlaps(d2));

        System.out.println("Adjacent: " + d1.overlaps(d3));

        System.out.println(
                "Starts on 10: " +
                        d1.startsOn(LocalDate.of(2026, 12, 10))
        );

        DateRange d4 = DateRange.of(
                LocalDate.of(2026, 12, 28),
                LocalDate.of(2027, 1, 4)
        );

        System.out.println(
                "December nights: " +
                        d4.nightsIn(YearMonth.of(2026, 12))
        );

        System.out.println(
                "January nights: " +
                        d4.nightsIn(YearMonth.of(2027, 1))
        );

        try {

            DateRange.of(
                    LocalDate.of(2026, 12, 15),
                    LocalDate.of(2026, 12, 10)
            );

        } catch (InvalidDateRangeException e) {

            System.out.println(e.getMessage());
        }

        System.out.println("\n--- BookingId Test ---");

        BookingId id1 = BookingId.of(1);
        BookingId id2 = BookingId.of(1);

        System.out.println(id1);
        System.out.println(id1.equals(id2));

        System.out.println("\n--- Pricing Strategy Test ---");

        DateRange stay = DateRange.of(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 17)
        );

        PricingContext context = new PricingContext(
                stay,
                MembershipLevel.GOLD
        );

        Money subtotal =
                Money.of(new BigDecimal("350.00"));

        PricingPolicy policy =
                new StandardPricingPolicy();

        System.out.println(policy.name());

        System.out.println(
                policy.applyAdjustments(subtotal, context)
                        .roundedHalfUp()
        );

        policy = new RamadanOfferPolicy();

        System.out.println(policy.name());

        System.out.println(
                policy.applyAdjustments(subtotal, context)
                        .roundedHalfUp()
        );

        System.out.println("\n--- Refund Strategy Test ---");

        RefundPolicy refundPolicy =
                new TieredRefundPolicy(7, 2);

        Money paid = Money.of(new BigDecimal("174.00"));

        System.out.println("Full refund: " +
                refundPolicy.refundFor(
                        paid, 7, MembershipLevel.REGULAR));

        System.out.println("Partial refund: " +
                refundPolicy.refundFor(
                        paid, 4, MembershipLevel.REGULAR));

        System.out.println("No refund: " +
                refundPolicy.refundFor(
                        paid, 1, MembershipLevel.REGULAR));

        System.out.println("Gold refund: " +
                refundPolicy.refundFor(
                        paid, 1, MembershipLevel.GOLD));

        System.out.println("\n--- Guest Service Test ---");

        GuestRepository guestRepository =
                new InMemoryGuestRepository();

        GuestService guestService =
                new GuestService(guestRepository);

        Guest guest = guestService.register(
                "Ahmad",
                Email.of("ahmad@gmail.com"),
                Optional.of(PhoneNumber.of("0591234567")),
                MembershipLevel.GOLD
        );

        System.out.println("Registered: " + guest.name());

        Guest foundGuest = guestService.find(
                Email.of("ahmad@gmail.com")
        );

        System.out.println("Found: " + foundGuest.name());

        System.out.println("Membership: " +
                foundGuest.membership());

        System.out.println("Total guests: " +
                guestRepository.findAll().size());

        try {

            guestService.find(
                    Email.of("unknown@gmail.com")
            );

        } catch (EntityNotFoundException e) {

            System.out.println(e.getMessage());
        }

        try {

            guestService.register(
                    "Ahmad",
                    Email.of("ahmad@gmail.com"),
                    Optional.empty(),
                    MembershipLevel.GOLD
            );

        } catch (InvalidGuestDataException e) {

            System.out.println(e.getMessage());
        }

        System.out.println("\n--- SettableClock Test ---");

        System.out.println("Current date: " +
                LocalDate.now(clockTest));

        clockTest.setDate(LocalDate.of(2026, 3, 10));

        System.out.println("Changed date: " +
                LocalDate.now(clockTest));

        clockTest.setDate(LocalDate.of(2026, 7, 1));

        System.out.println("Changed again: " +
                LocalDate.now(clockTest));

        PricingService pricingService =
                new PricingService(
                        new StandardPricingPolicy(),
                        new BigDecimal("1.16")
                );

        PaymentGatewayRegistry paymentRegistry =
                new PaymentGatewayRegistry();

        paymentRegistry.register(
                new PayFastAdapter(
                        new PayFastClient(),
                        "test-key",
                        "USD"
                )
        );

        paymentRegistry.register(
                new GlobalPayAdapter(
                        new GlobalPayGateway(),
                        "test-token",
                        "USD"
                )
        );

        PaymentService paymentService =
                new PaymentService(
                        paymentRegistry,
                        ProviderId.PAYFAST
                );

        BookingRepository bookingRepository =
                new InMemoryBookingRepository();

        ReportService reportService =
                new ReportService(
                        bookingRepository,
                        roomRepository,
                        clockTest,
                        new TextFileReportWriter()
                );

        System.out.println("\n--- Manager Menu Test ---");

        Scanner scanner = new Scanner(System.in);

        ManagerMenu managerMenu = new ManagerMenu(
                pricingService,
                paymentService,
                reportService,
                clockTest,
                scanner
        );

        managerMenu.run();
    }
}