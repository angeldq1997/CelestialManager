package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Assignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM assign";

    private static final String SQL_GET_BY_ID = "SELECT * FROM assign WHERE idAssignment = ?";

    private static final String SQL_SAVE = "INSERT INTO assign VALUES " +
            "(idAstronaut, idRocket, plannedDate, leaderId) = ? , ?, ?, ?";

    private static final String SQL_UPDATE = "UPDATE assign SET name = ?," +
            "nationality = ?, onActive = ?, training_complete = ? WHERE idAssignment = ?";

    private static final String SQL_DELETE = "DELETE FROM assign WHERE idAssignment = '?'";

    private static final String SQL_GET_ALL_ROCKET = "SELECT * FROM assign WHERE idRocket = ?";

    private static final String SQL_GET_ALL_ASTRONAUT = "SELECT * FROM assign WHERE idAstronaut = ?";

    private static final String SQL_GET_ALL_WITH_LEADER = "SELECT * FROM assign WHERE leaderID = ?";

    public Assignment getByID(int idAssignment) throws SQLException {
        Assignment assignment = null;
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignment;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idAssignment);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                assignment = new Assignment(
                        rs.getInt("idAssignment"),
                        astronautDAO.getByID ( rs.getInt("idAstronaut")),
                        rocketDAO.getByID ( rs.getInt("idRocket")),
                        rs.getDate("plannedDate"),
                        astronautDAO.getByID( rs.getInt("leaderID"))
                        );
            }
        }
        return assignment;
    }

    public List<Assignment> getAll() throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignments;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_GET_ALL);
            while (rs.next()) {
                Assignment assignment = new Assignment(
                        rs.getInt("idAssignment"),
                        astronautDAO.getByID ( rs.getInt("idAstronaut")),
                        rocketDAO.getByID ( rs.getInt("idRocket")),
                        rs.getDate("plannedDate"),
                        astronautDAO.getByID( rs.getInt("leaderID"))
                );
                assignments.add(assignment);
            }
        }
        return assignments;
    }

    public boolean save(Assignment assignment) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return savedSuccessful;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setInt(1, assignment.getAstronaut().getIdAstronaut());
            ps.setInt(2, assignment.getRocket().getIdRocket());
            ps.setDate(3, assignment.getPlannedDate());
            ps.setInt(4, assignment.getLeader().getIdAstronaut());
            if (ps.executeUpdate() == 0) {
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(Assignment assignment) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return 0;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setInt(1, assignment.getAstronaut().getIdAstronaut());
            ps.setInt(2, assignment.getRocket().getIdRocket());
            ps.setDate(3, assignment.getPlannedDate());
            ps.setInt(4, assignment.getLeader().getIdAstronaut());
            ps.setInt(5, assignment.getIdAssignment());
            return ps.executeUpdate();
        }
    }

    public boolean remove(Assignment assignment) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return removed;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, assignment.getIdAssignment());
            if (ps.executeUpdate() == 0) {
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<Assignment> getAllRocket(int idRocket) throws SQLException {
        return getSpecifiedSQLWithInt(SQL_GET_ALL_ROCKET, idRocket);
    }

    public List<Assignment> getAllAstronaut(int idAstronaut) throws SQLException {
        return getSpecifiedSQLWithInt(SQL_GET_ALL_ASTRONAUT, idAstronaut);
    }

    public List<Assignment> getAllByLeader(int leaderID) throws SQLException {
        return getSpecifiedSQLWithInt(SQL_GET_ALL_WITH_LEADER, leaderID);
    }

    public List<Assignment> getSpecifiedSQLWithInt(String SQL_QUERY , int id) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignments;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Assignment assignment = new Assignment(
                        rs.getInt("idAssignment"),
                        astronautDAO.getByID ( rs.getInt("idAstronaut")),
                        rocketDAO.getByID ( rs.getInt("idRocket")),
                        rs.getDate("plannedDate"),
                        astronautDAO.getByID( rs.getInt("leaderID"))
                );
                assignments.add(assignment);
            }
        }
        return assignments;
    }

    public List<Assignment> getSpecifiedSQLWithDate(String SQL_QUERY , Date date) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignments;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setDate(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Assignment assignment = new Assignment(
                        rs.getInt("idAssignment"),
                        astronautDAO.getByID ( rs.getInt("idAstronaut")),
                        rocketDAO.getByID ( rs.getInt("idRocket")),
                        rs.getDate("plannedDate"),
                        astronautDAO.getByID( rs.getInt("leaderID"))
                );
                assignments.add(assignment);
            }
        }
        return assignments;
    }
}