package hotelhub.app;

import hotelhub.command.CommandHistory;
import hotelhub.infrastructure.SettableClock;
import hotelhub.repository.AuditLogRepository;
import hotelhub.repository.HousekeepingTaskRepository;
import hotelhub.service.*;

public final class ApplicationContext {

    private final BookingService bookingService;
    private final BookingLifecycleService lifecycleService;
    private final GuestService guestService;
    private final RoomService roomService;
    private final PricingService pricingService;
    private final PaymentService paymentService;
    private final HousekeepingService housekeepingService;
    private final ReportService reportService;
    private final CommandHistory commandHistory;
    private final SettableClock clock;
    private final AuditLogRepository auditLogRepository;
    private final HousekeepingTaskRepository taskRepository;

    public ApplicationContext(
            BookingService bookingService,
            BookingLifecycleService lifecycleService,
            GuestService guestService,
            RoomService roomService,
            PricingService pricingService,
            PaymentService paymentService,
            HousekeepingService housekeepingService,
            ReportService reportService,
            CommandHistory commandHistory,
            SettableClock clock,
            AuditLogRepository auditLogRepository,
            HousekeepingTaskRepository taskRepository) {

        this.bookingService = bookingService;
        this.lifecycleService = lifecycleService;
        this.guestService = guestService;
        this.roomService = roomService;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.housekeepingService = housekeepingService;
        this.reportService = reportService;
        this.commandHistory = commandHistory;
        this.clock = clock;
        this.auditLogRepository = auditLogRepository;
        this.taskRepository = taskRepository;
    }

    public BookingService bookingService() {
        return bookingService;
    }

    public BookingLifecycleService lifecycleService() {
        return lifecycleService;
    }

    public GuestService guestService() {
        return guestService;
    }

    public RoomService roomService() {
        return roomService;
    }

    public PricingService pricingService() {
        return pricingService;
    }

    public PaymentService paymentService() {
        return paymentService;
    }

    public HousekeepingService housekeepingService() {
        return housekeepingService;
    }

    public ReportService reportService() {
        return reportService;
    }

    public CommandHistory commandHistory() {
        return commandHistory;
    }

    public SettableClock clock() {
        return clock;
    }

    public AuditLogRepository auditLogRepository() {
        return auditLogRepository;
    }

    public HousekeepingTaskRepository taskRepository() {
        return taskRepository;
    }
}
