package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;

import es.angeldam.celestialmanager.model.entity.TakeOff;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TakeOffDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM takeOff";

    private static final String SQL_GET_BY_ID = "SELECT * FROM takeOff WHERE idTakeOff = ?";

    private static final String SQL_SAVE = "INSERT INTO takeOff " +
            "(idProject, idRocket, takeOffDate, returnDate) VALUES (? , ?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE takeOff SET idProject = ?," +
            "idRocket = ?, takeOffDate = ?, returnDate = ? WHERE idTakeOff = ?";

    private static final String SQL_DELETE = "DELETE FROM takeOff WHERE idTakeOff = ?";

    private static final String SQL_TAKE_OFF_DATE = "SELECT * FROM takeOff WHERE takeOffDate = ?";

    private static final String SQL_RETURN_DATE = "SELECT * FROM takeOff WHERE returnDate = ?";

    private static final String SQL_ROCKET_LIKE = "SELECT * FROM takeOff t " +
            "INNER JOIN Rocket r ON t.idRocket = r.idRocket WHERE r.name LIKE ?";

    private static final String SQL_PROJECT_OBJECTIVE_LIKE = "SELECT * FROM takeOff t " +
            "INNER JOIN Project p ON t.idProject = p.idProject WHERE p.objective LIKE  ?";

    private static final String SQL_PROJECT_OFFICE = "SELECT * FROM takeOff t " +
            "INNER JOIN Project p ON t.idProject = p.idProject WHERE p.office LIKE ?";

    public TakeOff getByID(int idTakeOff) throws SQLException {
        TakeOff project = null;
        ProjectDAO projectDAO = new ProjectDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return project;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idTakeOff);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                project = new TakeOff(
                        rs.getInt("idTakeOff"),
                        projectDAO.getByID( rs.getInt("idProject") ),
                        rocketDAO.getByID( rs.getInt("idRocket") ),
                        rs.getDate("takeOffDate"),
                        rs.getDate("returnDate")
                );
            }
        }
        return project;
    }

    public List<TakeOff> getAll() throws SQLException {
        List<TakeOff> projects = new ArrayList<>();
        ProjectDAO projectDAO = new ProjectDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return projects;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_GET_ALL);
            while (rs.next()) {
                TakeOff project = new TakeOff(
                        rs.getInt("idTakeOff"),
                        projectDAO.getByID( rs.getInt("idProject") ),
                        rocketDAO.getByID( rs.getInt("idRocket") ),
                        rs.getDate("takeOffDate"),
                        rs.getDate("returnDate")
                );
                projects.add(project);
            }
        }
        return projects;
    }

    public boolean save(TakeOff takeOff) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return savedSuccessful;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setInt(1, takeOff.getRocket().getIdRocket());
            ps.setInt(2, takeOff.getProject().getIdProject());
            ps.setDate(3, takeOff.getTakeOffDate());
            ps.setDate(4, takeOff.getReturnDate());
            if (ps.executeUpdate() == 0) {
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(TakeOff takeOff) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return 0;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setInt(1, takeOff.getRocket().getIdRocket());
            ps.setInt(2, takeOff.getProject().getIdProject());
            ps.setDate(3, takeOff.getTakeOffDate());
            ps.setDate(4, takeOff.getReturnDate());
            ps.setInt(5, takeOff.getIdTakeOff());
            return ps.executeUpdate();
        }
    }

    public boolean remove(TakeOff takeOff) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return removed;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, takeOff.getIdTakeOff());
            if (ps.executeUpdate() == 0) {
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<TakeOff> getWithReturnDate(Date date) throws SQLException {
        return getSpecifiedSQLWithDate(SQL_RETURN_DATE, date);
    }

    public List<TakeOff> getWithTakeOffDate(Date date) throws SQLException {
        return getSpecifiedSQLWithDate(SQL_TAKE_OFF_DATE, date);
    }

    public List<TakeOff> getRocketLike(String name) throws SQLException {
        return getSpecifiedSQL(SQL_ROCKET_LIKE, "%"+name+"%");
    }

    public List<TakeOff> getProjectObjectiveLike(String content) throws SQLException {
        return getSpecifiedSQL(SQL_PROJECT_OBJECTIVE_LIKE, "%"+content+"%");
    }

    public List<TakeOff> getProjectOffice(String office) throws SQLException {
        return getSpecifiedSQL(SQL_PROJECT_OFFICE, "%"+office+"%");
    }

    public List<TakeOff> getSpecifiedSQL(String SQL_QUERY, String text) throws SQLException {
        List<TakeOff> projects = new ArrayList<>();
        ProjectDAO projectDAO = new ProjectDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return projects;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TakeOff project = new TakeOff(
                        rs.getInt("idTakeOff"),
                        projectDAO.getByID( rs.getInt("idProject") ),
                        rocketDAO.getByID( rs.getInt("idRocket") ),
                        rs.getDate("takeOffDate"),
                        rs.getDate("returnDate")
                );
                projects.add(project);
            }
        }
        return projects;
    }

    public List<TakeOff> getSpecifiedSQLWithDate(String SQL_QUERY, Date date) throws SQLException {
        List<TakeOff> projects = new ArrayList<>();
        ProjectDAO projectDAO = new ProjectDAO();
        RocketDAO rocketDAO = new RocketDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return projects;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setDate(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TakeOff project = new TakeOff(
                        rs.getInt("idTakeOff"),
                        projectDAO.getByID( rs.getInt("idProject") ),
                        rocketDAO.getByID( rs.getInt("idRocket") ),
                        rs.getDate("takeOffDate"),
                        rs.getDate("returnDate")
                );
                projects.add(project);
            }
        }
        return projects;
    }
}