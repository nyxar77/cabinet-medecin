package com.cabinet.dao.interfaces;

import java.util.List;
import java.util.Optional;

public interface GenericDAO<T> {
    boolean create(T entity);
    Optional<T> findById(Long id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(Long id);
}