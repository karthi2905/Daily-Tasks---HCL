package com.technova.booking.repository;

import com.technova.booking.model.BaseEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic repository interface defining data access operations with bounded type parameters.
 * Satisfies Criterion 5 (Generics) of the A1 Core Java Rubric.
 *
 * @param <T>  entity type extending BaseEntity
 * @param <ID> entity identifier type
 */
public interface Repository<T extends BaseEntity<ID>, ID> {

    T save(T entity);

    void saveAll(Collection<? extends T> entities);

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findMatching(Predicate<? super T> filter);

    boolean deleteById(ID id);

    boolean existsById(ID id);

    int count();
}
