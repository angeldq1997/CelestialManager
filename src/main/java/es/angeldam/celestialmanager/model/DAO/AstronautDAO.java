package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Astronaut;
import es.angeldam.celestialmanager.model.entity.enums.Nationality;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AstronautDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Astronaut";

    private static final String SQL_GET_BY_ID = "SELECT * FROM Astronaut WHERE idAstronaut = ?";

    private static final String SQL_SAVE = "INSERT INTO Astronaut " +
            "(name, nationality, onActive, training_complete) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE Astronaut SET name = ?," +
            "nationality = ?, onActive = ?, training_complete = ? WHERE idAstronaut = ?";

    private static final String SQL_DELETE = "DELETE FROM Astronaut WHERE idAstronaut = ?";

    private static final String SQL_GET_LIKE = "SELECT * FROM Astronaut WHERE name LIKE ?";

    private static final String SQL_GET_TRAINING_COMPLETE_STATE = "SELECT * FROM Astronaut WHERE training_complete = ?";

    private static final String SQL_GET_ON_ACTIVE_STATE = "SELECT * FROM Astronaut WHERE onActive = ?";

    private static final String SQL_ASTRONAUTS_WITHOUT_ROCKET = "SELECT a.* FROM astronaut a " +
            "LEFT JOIN assign ON assign.idAstronaut = a.idAstronaut WHERE assign.idRocket IS NULL";

    private static final String SQL_ASTRONAUTS_WITH_NATIONALITY = "SELECT * FROM Astronaut WHERE nationality LIKE ?";

    private static final String SQL_SPECIFIED_ORBIT_NOT_LEADER_ALLOWED_IN_SPACE = "SELECT DISTINCT a.* FROM Astronaut a " +
            "INNER JOIN assign ON assign.idAstronaut = a.idAstronaut " +
            "INNER JOIN Rocket r ON assign.idRocket = r.idRocket " +
            "INNER JOIN TakeOff t ON t.idRocket = r.idRocket " +
            "INNER JOIN Project p ON p.idProject = t.idProject " +
            "INNER JOIN CelestialBody cb ON p.celestialBodyName = cb.celestialBodyName " +
            "WHERE assign.leaderID != a.idAstronaut AND a.training_complete = TRUE AND a.onActive = true AND cb.orbit LIKE ?";

    public List<Astronaut> getAll() throws SQLException {
        return getSpecifiedSQLQueryStatement(SQL_GET_ALL);
    }

    public Astronaut getByID(int idAstronaut) throws SQLException {
        Astronaut astronaut = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return astronaut;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idAstronaut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                astronaut = new Astronaut(
                        rs.getInt("idAstronaut"),
                        rs.getString("name"),
                        Nationality.valueOf(rs.getString("nationality")),
                        rs.getBoolean("onActive"),
                        rs.getBoolean("training_complete")
                );
            }
        }
        return astronaut;
    }

    public boolean save(Astronaut astronaut) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return savedSuccessful;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, astronaut.getName());
            ps.setString(2, astronaut.getNationality().toString());
            ps.setBoolean(3, astronaut.isOnActive());
            ps.setBoolean(4, astronaut.isTraining_complete());
            if (ps.executeUpdate() == 0) {
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(Astronaut astronaut) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return 0;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, astronaut.getName());
            ps.setString(2, astronaut.getNationality().toString());
            ps.setBoolean(3, astronaut.isOnActive());
            ps.setBoolean(4, astronaut.isTraining_complete());
            ps.setInt(5, astronaut.getIdAstronaut());
            return ps.executeUpdate();
        }
    }

    public boolean remove(Astronaut astronaut) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return removed;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, astronaut.getIdAstronaut());
            if (ps.executeUpdate() == 0) {
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<Astronaut> getWithPartialName(String name) throws SQLException {
        return getSpecifiedSQL(SQL_GET_LIKE, "%"+name+"%");
    }

    public List<Astronaut> getOnActive(boolean state) throws SQLException {
        return getSpecifiedSQLWithBoolean(SQL_GET_ON_ACTIVE_STATE, state);
    }

    public List<Astronaut> getTrainingComplete(boolean state) throws SQLException {
        return getSpecifiedSQLWithBoolean(SQL_GET_TRAINING_COMPLETE_STATE, state);
    }

    public List<Astronaut> getWithNationality(String nationality) throws SQLException {
        return getSpecifiedSQL(SQL_ASTRONAUTS_WITH_NATIONALITY, "%"+nationality+"%");
    }

    public List<Astronaut> getWithoutRocketAssigned() throws SQLException {
        return getSpecifiedSQLQueryStatement(SQL_ASTRONAUTS_WITHOUT_ROCKET);
    }

    public List<Astronaut> getAllowedNotLeaderSpecifiedOrbit(String orbit) throws SQLException {
        return getSpecifiedSQL(SQL_SPECIFIED_ORBIT_NOT_LEADER_ALLOWED_IN_SPACE, "%"+orbit+"%");
    }

    private List<Astronaut> getSpecifiedSQL(String SQL_QUERY, String text) throws SQLException {
        List<Astronaut> astronauts = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return astronauts;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Astronaut astronaut = new Astronaut(
                        rs.getInt("idAstronaut"),
                        rs.getString("name"),
                        Nationality.valueOf(rs.getString("nationality")),
                        rs.getBoolean("onActive"),
                        rs.getBoolean("training_complete")
                );
                astronauts.add(astronaut);
            }
        }
        return astronauts;
    }

    private List<Astronaut> getSpecifiedSQLWithBoolean(String SQL_QUERY, boolean state) throws SQLException {
        List<Astronaut> astronauts = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return astronauts;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setBoolean(1, state);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Astronaut astronaut = new Astronaut(
                        rs.getInt("idAstronaut"),
                        rs.getString("name"),
                        Nationality.valueOf(rs.getString("nationality")),
                        rs.getBoolean("onActive"),
                        rs.getBoolean("training_complete")
                );
                astronauts.add(astronaut);
            }
        }
        return astronauts;
    }

    private List<Astronaut> getSpecifiedSQLQueryStatement(String SQL_QUERY_WITHOUT_Q_MARKS) throws SQLException {
        List<Astronaut> astronauts = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return astronauts;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_QUERY_WITHOUT_Q_MARKS);
            while (rs.next()) {
                Astronaut astronaut = new Astronaut(
                        rs.getInt("idAstronaut"),
                        rs.getString("name"),
                        Nationality.valueOf(rs.getString("nationality")),
                        rs.getBoolean("onActive"),
                        rs.getBoolean("training_complete")
                );
                astronauts.add(astronaut);
            }
        }
        return astronauts;
    }
}