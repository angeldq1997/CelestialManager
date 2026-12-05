package es.angeldam.celestialmanager.model.DAO;

import java.sql.SQLException;
import java.util.List;

public interface GenericDAO {
    public Object getByID(int id) throws SQLException;

    public <T> List<T> getAll() throws SQLException;

    public boolean save(Object o) throws SQLException;

    public int update(Object o) throws SQLException;

    public boolean remove(Object o) throws SQLException;
}