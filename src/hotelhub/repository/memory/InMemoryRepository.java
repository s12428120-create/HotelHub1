package hotelhub.repository.memory;

import hotelhub.repository.Repository;

import java.util.*;

public abstract class InMemoryRepository<T, ID>
        implements Repository<T, ID> {

    private final Map<ID, T> store = new LinkedHashMap<>();

    protected abstract ID getId(T entity);

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void save(T entity) {
        store.put(getId(entity), entity);
    }

    @Override
    public void delete(ID id) {
        store.remove(id);
    }
}