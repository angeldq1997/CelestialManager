package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Project;
import es.angeldam.celestialmanager.model.entity.enums.Office;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM Project";

    private static final String SQL_GET_BY_ID = "SELECT * FROM Project WHERE idProject = ?";

    private static final String SQL_SAVE = "INSERT INTO Project " +
            "(objective, office, celestialBodyName) VALUES (? , ?, ?)";

    private static final String SQL_UPDATE = "UPDATE Project SET objective = ?," +
            "office = ?, celestialBodyName = ? WHERE idProject = ?";

    private static final String SQL_DELETE = "DELETE FROM Project WHERE idProject = ?";

    private static final String SQL_OBJECTIVE_LIKE = "SELECT * FROM Project WHERE objective LIKE ?";

    private static final String SQL_CB_NAME_LIKE = "SELECT * FROM Project WHERE celestialBodyName LIKE ?";

    private static final String SQL_BY_OFFICE = "SELECT * FROM Project WHERE office LIKE ?";

    public Project getByID(int idProject) throws SQLException {
        Project project = null;
        CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return project;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, idProject);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                project = new Project(
                        rs.getInt("idProject"),
                        rs.getString("objective"),
                        Office.valueOf(rs.getString("office")),
                        celestialBodyDAO.getByID(rs.getString("celestialBodyName"))
                );
            }
        }
        return project;
    }

    public List<Project> getAll() throws SQLException {
        List<Project> projects = new ArrayList<>();
        CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return projects;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_GET_ALL);
            while (rs.next()) {
                Project project = new Project(
                        rs.getInt("idProject"),
                        rs.getString("objective"),
                        Office.valueOf(rs.getString("office")),
                        celestialBodyDAO.getByID(rs.getString("celestialBodyName"))
                );
                projects.add(project);
            }
        }
        return projects;
    }

    public boolean save(Project project) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return savedSuccessful;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setString(1, project.getObjective());
            ps.setString(2, project.getOffice().toString());
            ps.setString(3, project.getCelestialBody().getCelestialBodyName());
            if (ps.executeUpdate() == 0) {
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(Project project) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return 0;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, project.getObjective());
            ps.setString(2, project.getOffice().toString());
            ps.setString(3, project.getCelestialBody().getCelestialBodyName());
            ps.setInt(4, project.getIdProject());
            return ps.executeUpdate();
        }
    }

    public boolean remove(Project project) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return removed;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, project.getIdProject());
            if (ps.executeUpdate() == 0) {
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<Project> getObjectiveLike(String word) throws SQLException {
        return getSpecifiedSQL(SQL_OBJECTIVE_LIKE, "%"+word+"%");
    }

    public List<Project> getCelestialBodyNameLike(String name) throws SQLException {
        return getSpecifiedSQL(SQL_CB_NAME_LIKE, "%"+name+"%");
    }

    public List<Project> getByOffice(String office) throws SQLException {
        return getSpecifiedSQL(SQL_BY_OFFICE, "%"+office+"%");
    }

    public List<Project> getSpecifiedSQL(String SQL_QUERY, String text) throws SQLException {
        List<Project> projects = new ArrayList<>();
        CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null) {
            return projects;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Project project = new Project(
                        rs.getInt("idProject"),
                        rs.getString("objective"),
                        Office.valueOf(rs.getString("office")),
                        celestialBodyDAO.getByID(rs.getString("celestialBodyName"))
                );
                projects.add(project);
            }
        }
        return projects;
    }
}