package es.angeldam.celestialmanager.model.DAO;

import java.util.ArrayList;

public interface GenericDAO {
    public <T> T getByID(int id);

    public <T> ArrayList<T> getAll();

    public <T> boolean save(T t);

    public <T> int update(T t);

    public <T> boolean remove(T t);
}