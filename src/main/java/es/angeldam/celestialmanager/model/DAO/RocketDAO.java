package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Rocket;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RocketDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Rocket";

    private static final String SQL_GET_BY_ID = "SELECT * FROM Rocket WHERE idRocket = ?";

    private static final String SQL_SAVE = "INSERT INTO Rocket  " +
            "(name, fuelTank, moduleList) VALUES (? , ?, ?)";

    private static final String SQL_UPDATE = "UPDATE Rocket SET name = ?," +
            "fuelTank = ?, moduleList = ? WHERE idRocket = ?";

    private static final String SQL_DELETE = "DELETE FROM Rocket WHERE idRocket = ?";

    private static final String SQL_GET_LIKE = "SELECT * FROM Rocket WHERE name LIKE ?";

    private static final String SQL_GET_LESS_THAN_X_FUEL = "SELECT * FROM Rocket WHERE fuelTank < ?";

    private static final String SQL_GET_MORE_THAN_X_FUEL = "SELECT * FROM Rocket WHERE fuelTank > ?";

    private static final String SQL_GET_CONTAINS_MODULE = "SELECT * FROM Rocket WHERE moduleList LIKE ?";

    public Rocket getByID(int idRocket) throws SQLException {
        Rocket rocket = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return rocket;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idRocket);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                rocket = new Rocket(
                        rs.getInt("idRocket"),
                        rs.getString("name"),
                        rs.getInt("fuelTank"),
                        rs.getString("moduleList")
                );
            }
        }
        return rocket;
    }

    public List<Rocket> getAll() throws SQLException {
        List<Rocket> rockets = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return rockets;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_GET_ALL);
            while (rs.next()) {
                Rocket rocket = new Rocket(
                        rs.getInt("idRocket"),
                        rs.getString("name"),
                        rs.getInt("fuelTank"),
                        rs.getString("moduleList")
                );
                rockets.add(rocket);
            }
        }
        return rockets;
    }

    public boolean save(Rocket rocket) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return savedSuccessful;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, rocket.getName());
            ps.setInt(2, rocket.getFuelTank());
            ps.setString(3, rocket.getModuleList());
            if (ps.executeUpdate() == 0) {
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(Rocket rocket) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return 0;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, rocket.getName());
            ps.setInt(2, rocket.getFuelTank());
            ps.setString(3, rocket.getModuleList());
            ps.setInt(4, rocket.getIdRocket());
            return ps.executeUpdate();
        }
    }

    public boolean remove(Rocket rocket) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return removed;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, rocket.getIdRocket());
            if (ps.executeUpdate() == 0) {
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<Rocket> getWithPartialName(String text) throws SQLException {
        return getSpecifiedSQL(SQL_GET_LIKE, "%"+text+"%");
    }

    public List<Rocket> getFuelTankLessThan(int fuel) throws SQLException {
        return getSpecifiedSQLWithInt(SQL_GET_LESS_THAN_X_FUEL, fuel);
    }

    public List<Rocket> getFuelTankMoreThan(int fuel) throws SQLException {
        return getSpecifiedSQLWithInt(SQL_GET_MORE_THAN_X_FUEL, fuel);
    }

    public List<Rocket> getContainsModule(String text) throws SQLException {
        return getSpecifiedSQL(SQL_GET_CONTAINS_MODULE, "%"+text+"%");
    }

    public List<Rocket> getSpecifiedSQLWithInt(String SQL_QUERY, int number) throws SQLException {
        List<Rocket> rockets = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return rockets;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setInt(1, number);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Rocket rocket = new Rocket(
                        rs.getInt("idRocket"),
                        rs.getString("name"),
                        rs.getInt("fuelTank"),
                        rs.getString("moduleList")
                );
                rockets.add(rocket);
            }
        }
        return rockets;
    }

    public List<Rocket> getSpecifiedSQL(String SQL_QUERY, String text) throws SQLException {
        List<Rocket> rockets = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return rockets;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Rocket rocket = new Rocket(
                        rs.getInt("idRocket"),
                        rs.getString("name"),
                        rs.getInt("fuelTank"),
                        rs.getString("moduleList")
                );
                rockets.add(rocket);
            }
        }
        return rockets;
    }
}