
package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingObserver;
import hotelhub.model.value.AuditEntry;
import hotelhub.repository.AuditLogRepository;

import java.util.Objects;

public class AuditLogObserver implements BookingObserver {

    private final AuditLogRepository auditLog;

    public AuditLogObserver(AuditLogRepository auditLog) {
        this.auditLog = Objects.requireNonNull(auditLog);
    }

    @Override
    public void onEvent(BookingEvent event) {

        AuditEntry entry = AuditEntry.of(
                event.booking().id(),
                event.occurredAt(),
                event.type(),
                event.origin()
        );

        auditLog.append(entry);
    }
}
