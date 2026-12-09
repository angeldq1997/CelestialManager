package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Assignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM assign";

    private static final String SQL_GET_BY_ID = "SELECT * FROM assign WHERE idAssignment = ?";

    private static final String SQL_SAVE = "INSERT INTO assign " +
            "(idAstronaut, idRocket, plannedDate, leaderId) VALUES (? , ?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE assign SET name = ?," +
            "nationality = ?, onActive = ?, training_complete = ? WHERE idAssignment = ?";

    private static final String SQL_DELETE = "DELETE FROM assign WHERE idAssignment = ?";

    private static final String SQL_GET_ALL_WITH_DATE = "Select * FROM assign WHERE plannedDate = ?";

    private static final String SQL_GET_ALL_ROCKET = "SELECT assign.* " +
            "FROM assign INNER JOIN Rocket r ON r.idRocket = assign.idRocket WHERE r.name LIKE ?";

    private static final String SQL_GET_ALL_ASTRONAUT = "SELECT assign.* " +
            "FROM assign INNER JOIN Astronaut a ON a.idAstronaut = assign.idAstronaut WHERE a.name LIKE ?";

    private static final String SQL_GET_ALL_WITH_LEADER = "SELECT assign.* " +
            "FROM assign INNER JOIN Astronaut lead ON lead.idAstronaut = assign.leaderID WHERE lead.name LIKE ?";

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
        return getSpecifiedSQLStatement(SQL_GET_ALL);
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

    public List<Assignment> getAllRocket(String rocketName) throws SQLException {
        return getSpecifiedSQL(SQL_GET_ALL_ROCKET, "%"+rocketName+"%");
    }

    public List<Assignment> getAllAstronaut(String astronautName) throws SQLException {
        return getSpecifiedSQL(SQL_GET_ALL_ASTRONAUT, "%"+astronautName+"%");
    }

    public List<Assignment> getAllByLeader(String leaderName) throws SQLException {
        return getSpecifiedSQL(SQL_GET_ALL_WITH_LEADER, "%"+leaderName+"%");
    }

    public List<Assignment> getAllWithDate(Date date) throws SQLException {
        return getSpecifiedSQLWithDate(SQL_GET_ALL_WITH_DATE, date);
    }

    private List<Assignment> getSpecifiedSQLWithInt(String SQL_QUERY , int id) throws SQLException {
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

    private List<Assignment> getSpecifiedSQL(String SQL_QUERY , String text) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignments;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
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

    private List<Assignment> getSpecifiedSQLWithDate(String SQL_QUERY , Date date) throws SQLException {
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

    private List<Assignment> getSpecifiedSQLStatement(String SQL_QUERY_WITHOUT_Q_MARKS) throws SQLException {
        List<Assignment> assignments = new ArrayList<>();
        AstronautDAO astronautDAO = new AstronautDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return assignments;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_QUERY_WITHOUT_Q_MARKS);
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