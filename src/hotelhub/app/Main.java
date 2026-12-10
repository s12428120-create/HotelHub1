
package hotelhub.app;

import com.thirdparty.PayFastClient;
import com.thirdparty.GlobalPayGateway;

import hotelhub.command.CommandHistory;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;

import hotelhub.infrastructure.RoomLoader;
import hotelhub.infrastructure.SettableClock;
import hotelhub.infrastructure.TextFileReportWriter;

import hotelhub.model.room.*;

import hotelhub.notification.*;
import hotelhub.payment.*;
import hotelhub.pricing.*;
import hotelhub.repository.*;
import hotelhub.repository.memory.*;
import hotelhub.service.*;

import hotelhub.ui.AcceptanceScenarioRunner;
import hotelhub.ui.ConsoleApp;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        AppConfig config =
                AppConfig.load(Path.of("hotelhub.properties"));

        SettableClock clock = new SettableClock();

        ApplicationContext context =
                buildContext(config, clock);

        AcceptanceScenarioRunner scenarios =
                new AcceptanceScenarioRunner(
                        () -> buildContext(
                                config,
                                new SettableClock()
                        )
                );

        ConsoleApp app = new ConsoleApp(
                context,
                scenarios,
                new Scanner(System.in)
        );

        app.run();
    }

    private static ApplicationContext buildContext(
            AppConfig config,
            SettableClock clock) {

        // ROOM FACTORIES

        RoomFactoryRegistry roomRegistry =
                new RoomFactoryRegistry();

        roomRegistry.register(new SingleRoomFactory());
        roomRegistry.register(new DoubleRoomFactory());
        roomRegistry.register(new SuiteRoomFactory());

        // REPOSITORIES

        RoomRepository roomRepository =
                new InMemoryRoomRepository();

        GuestRepository guestRepository =
                new InMemoryGuestRepository();

        BookingRepository bookingRepository =
                new InMemoryBookingRepository();

        HousekeepingTaskRepository taskRepository =
                new InMemoryHousekeepingTaskRepository();

        AuditLogRepository auditLogRepository =
                new InMemoryAuditLogRepository();

        // SERVICES

        RoomService roomService =
                new RoomService(roomRepository);

        GuestService guestService =
                new GuestService(guestRepository);

        PricingService pricingService =
                new PricingService(
                        new StandardPricingPolicy(),
                        config.vatMultiplier()
                );

        HousekeepingService housekeepingService =
                new HousekeepingService(
                        taskRepository,
                        roomService,
                        clock
                );

        // PAYMENT GATEWAYS

        PaymentGatewayRegistry paymentRegistry =
                new PaymentGatewayRegistry();

        paymentRegistry.register(
                new PayFastAdapter(
                        new PayFastClient(),
                        config.merchantKey(),
                        "USD"
                )
        );

        paymentRegistry.register(
                new GlobalPayAdapter(
                        new GlobalPayGateway(),
                        config.apiToken(),
                        "USD"
                )
        );

        PaymentService paymentService =
                new PaymentService(
                        paymentRegistry,
                        config.paymentProvider()
                );

        // EVENT PUBLISHER

        BookingEventPublisher publisher =
                new BookingEventPublisher();

        EmailNotificationObserver emailObserver =
                new EmailNotificationObserver(
                        new ConsoleEmailSender()
                );

        SmsNotificationObserver smsObserver =
                new SmsNotificationObserver(
                        new ConsoleSmsSender()
                );

        HousekeepingObserver housekeepingObserver =
                new HousekeepingObserver(
                        housekeepingService
                );

        AuditLogObserver auditLogObserver =
                new AuditLogObserver(
                        auditLogRepository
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

        // BOOKING SERVICES

        BookingService bookingService =
                new BookingService(
                        bookingRepository,
                        guestRepository,
                        roomService,
                        pricingService,
                        publisher,
                        clock
                );

        BookingLifecycleService lifecycleService =
                new BookingLifecycleService(
                        bookingRepository,
                        roomService,
                        paymentService,
                        new TieredRefundPolicy(7, 2),
                        publisher,
                        clock,
                        taskRepository
                );

        // REPORT SERVICE

        ReportService reportService =
                new ReportService(
                        bookingRepository,
                        roomRepository,
                        clock,
                        new TextFileReportWriter()
                );

        // COMMAND HISTORY

        CommandHistory commandHistory =
                new CommandHistory();

        // LOAD ROOMS

        RoomLoader loader =
                new RoomLoader(
                        roomRegistry,
                        roomRepository
                );

        int loadedRooms =
                loader.load(config.roomsFile());

        System.out.println("Loaded rooms: " + loadedRooms);

        // APPLICATION CONTEXT

        return new ApplicationContext(
                bookingService,
                lifecycleService,
                guestService,
                roomService,
                pricingService,
                paymentService,
                housekeepingService,
                reportService,
                commandHistory,
                clock,
                auditLogRepository,
                taskRepository
        );
    }
}
