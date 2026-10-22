package com.technova.booking.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Generic abstract base entity providing identifier and timestamp audit fields.
 *
 * @param <ID> the entity identifier type
 */
public abstract class BaseEntity<ID> {

    private final ID id;
    private final LocalDateTime createdAt;

    protected BaseEntity(ID id) {
        this.id = Objects.requireNonNull(id, "Entity ID cannot be null");
        this.createdAt = LocalDateTime.now();
    }

    public ID getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity<?> that = (BaseEntity<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
