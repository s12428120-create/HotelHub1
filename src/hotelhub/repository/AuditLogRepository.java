package hotelhub.repository;

import hotelhub.model.value.AuditEntry;

import java.util.List;

public interface AuditLogRepository {

    void append(AuditEntry entry);

    List<AuditEntry> findAll();

}
