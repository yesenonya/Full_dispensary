package com.dispensary.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Common CRUD contract shared by all DAOs.
 *
 * <p>Programming to this interface (abstraction) lets the service layer treat
 * every entity uniformly, while each implementation provides its own SQL.
 *
 * @param <T> the entity type managed by the DAO
 */
public interface GenericDAO<T> {

    /** Inserts the entity and returns it with its generated id populated. */
    T create(T entity) throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;
}
