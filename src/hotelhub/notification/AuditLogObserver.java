package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingObserver;
import hotelhub.model.value.AuditEntry;
import hotelhub.repository.AuditLogRepository;

public class AuditLogObserver implements BookingObserver {

    private final AuditLogRepository auditLog;

    public AuditLogObserver(AuditLogRepository auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void onEvent(BookingEvent event) {

        AuditEntry entry = new AuditEntry(
                event.booking().id(),
                event.occurredAt(),
                event.type(),
                event.origin()
        );

        auditLog.append(entry);
    }
}
