package hotelhub.repository.memory;

import hotelhub.model.value.AuditEntry;
import hotelhub.repository.AuditLogRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryAuditLogRepository
        implements AuditLogRepository {

    private final List<AuditEntry> entries = new ArrayList<>();

    @Override
    public void append(AuditEntry entry) {
        entries.add(Objects.requireNonNull(entry));
    }

    @Override
    public List<AuditEntry> findAll() {
        return List.copyOf(entries);
    }
}
