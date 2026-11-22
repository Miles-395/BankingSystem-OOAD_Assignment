package database;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface for the CRUD operations (Create, Read, Update, Delete)
 * that every DAO class must have. T is the class being saved, e.g. Customer.
 */
public interface DataAccessObject<T> {

    void save(T item) throws SQLException;              // Create

    T findById(String id) throws SQLException;          // Read one (null if not found)

    List<T> findAll() throws SQLException;              // Read all

    void update(T item) throws SQLException;            // Update

    boolean delete(String id) throws SQLException;      // Delete
}

