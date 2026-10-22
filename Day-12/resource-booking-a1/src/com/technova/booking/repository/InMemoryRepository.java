package com.technova.booking.repository;

import com.technova.booking.model.BaseEntity;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic in-memory repository implementation utilizing HashMap for O(1) key lookups.
 *
 * @param <T>  entity type extending BaseEntity
 * @param <ID> entity identifier type
 */
public class InMemoryRepository<T extends BaseEntity<ID>, ID> implements Repository<T, ID> {

    protected final Map<ID, T> storage = new HashMap<>();

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null");
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void saveAll(Collection<? extends T> entities) {
        Objects.requireNonNull(entities, "Entities collection cannot be null");
        for (T entity : entities) {
            save(entity);
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<T> findMatching(Predicate<? super T> filter) {
        Objects.requireNonNull(filter, "Filter predicate cannot be null");
        return storage.values().stream()
                .filter(filter)
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) return false;
        return storage.remove(id) != null;
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) return false;
        return storage.containsKey(id);
    }

    @Override
    public int count() {
        return storage.size();
    }
}
