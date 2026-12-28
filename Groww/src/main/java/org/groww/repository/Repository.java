package org.groww.repository;

import java.util.Optional;

public interface Repository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    T delete(T entity);
}
