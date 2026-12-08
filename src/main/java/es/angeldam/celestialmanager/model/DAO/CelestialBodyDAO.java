package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.CelestialBody;
import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CelestialBodyDAO {
    private static final String SQL_GET_ALL = "SELECT * FROM CelestialBody" ;

    private static final String SQL_GET_BY_ID = "SELECT * FROM CelestialBody WHERE celestialBodyName = ?" ;

    private static final String SQL_SAVE = "INSERT INTO CelestialBody VALUES " +
            "(celestialBodyName, mass, radius, category, orbit) = ?, ? , ?, ?, ?" ;

    private static final String SQL_UPDATE = "UPDATE CelestialBody SET celestialBodyName = ?," +
            "mass = ?, radius = ?, category = ?, orbit = ? WHERE celestialBodyName = ?";

    private static final String SQL_DELETE = "DELETE FROM CelestialBody WHERE celestialBodyName = ?";

    private static final String SQL_NAME_LIKE = "SELECT * FROM CelestialBody WHERE celestialBodyName LIKE ?";

    private static final String SQL_MASS_MORE_THAN = "SELECT * FROM CelestialBody WHERE mass > ?";
    private static final String SQL_MASS_LESS_THAN = "SELECT * FROM CelestialBody WHERE mass < ?";

    private static final String SQL_RADIUS_MORE_THAN = "SELECT * FROM CelestialBody WHERE radius > ?";
    private static final String SQL_RADIUS_LESS_THAN = "SELECT * FROM CelestialBody WHERE radius < ?";

    private static final String SQL_ORBIT = "SELECT * FROM CelestialBody WHERE orbit = ?";

    private static final String SQL_CATEGORY = "SELECT * FROM CelestialBody WHERE category = ?";

    public CelestialBody getByID(String celestialBodyName) throws SQLException {
        CelestialBody celestialBody = null;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return celestialBody;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_GET_BY_ID)) {
            ps.setString(1, celestialBodyName);
            ResultSet rs = ps.executeQuery();
            if ( rs.next() ){
                celestialBody = new CelestialBody(
                        rs.getString("celestialBodyName"),
                        rs.getInt("radius"),
                        rs.getInt("mass"),
                        Category.valueOf(rs.getString("category")),
                        Orbit.valueOf(rs.getString("orbit"))
                );
            }
        }
        return celestialBody;
    }

    public List<CelestialBody> getAll() throws SQLException {
        List<CelestialBody> celestialBodies = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return celestialBodies;
        }
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(SQL_GET_ALL);
            while ( rs.next() ){
                CelestialBody celestialBody = new CelestialBody(
                        rs.getString("celestialBodyName"),
                        rs.getInt("mass"),
                        rs.getInt("radius"),
                        Category.valueOf(rs.getString("category")),
                        Orbit.valueOf(rs.getString("orbit"))
                );
                celestialBodies.add(celestialBody);
            }
        }
        return celestialBodies;
    }

    public boolean save(CelestialBody celestialBody) throws SQLException {
        boolean savedSuccessful = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return savedSuccessful;
        }
        try ( PreparedStatement ps = conn.prepareStatement(SQL_SAVE) ) {
            ps.setString(1, celestialBody.getCelestialBodyName());
            ps.setInt(2, celestialBody.getRadius());
            ps.setInt(3, celestialBody.getMass());
            ps.setString(4, celestialBody.getCategory().name());
            ps.setString(5, celestialBody.getOrbit().name());
            if ( ps.executeUpdate() == 0 ){
                return savedSuccessful;
            }
            savedSuccessful = true;
        }
        return savedSuccessful;
    }

    public int update(CelestialBody oldCelestialBody, CelestialBody celestialBody) throws SQLException {
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return 0;
        }
        try ( PreparedStatement ps = conn.prepareStatement(SQL_UPDATE) ) {
            ps.setString(1, celestialBody.getCelestialBodyName());
            ps.setInt(2, celestialBody.getRadius());
            ps.setInt(3, celestialBody.getMass());
            ps.setString(4, celestialBody.getCategory().name());
            ps.setString(5, celestialBody.getOrbit().name());
            ps.setString(6, oldCelestialBody.getCelestialBodyName());
            return ps.executeUpdate();
        }
    }

    public boolean remove(CelestialBody celestialBody) throws SQLException {
        boolean removed = false;
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return removed;
        }
        try ( PreparedStatement ps = conn.prepareStatement(SQL_DELETE) ) {
            ps.setString(1, celestialBody.getCelestialBodyName());
            if ( ps.executeUpdate() == 0 ){
                return removed;
            }
            removed = true;
        }
        return removed;
    }

    public List<CelestialBody> getWithPartialName(String name) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+name+"%");
    }

    public List<CelestialBody> getMassMoreThan(String mass) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+mass+"%");
    }

    public List<CelestialBody> getMassLessThan(String mass) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+mass+"%");
    }

    public List<CelestialBody> getRadiusMoreThan(String radius) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+radius+"%");
    }

    public List<CelestialBody> getRadiusLessThan(String radius) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+radius+"%");
    }

    public List<CelestialBody> getByOrbit(String orbit) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+orbit+"%");
    }

    public List<CelestialBody> getByCategory(String category) throws SQLException {
        return getSpecifiedSQL(SQL_NAME_LIKE, "%"+category+"%");
    }

    public List<CelestialBody> getSpecifiedSQL(String SQL_QUERY, String text) throws SQLException {
        List<CelestialBody> celestialBodies = new ArrayList<>();
        Connection conn = ConnectionBD.getConnection();
        if (conn == null){
            return celestialBodies;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_QUERY)) {
            ps.setString(1, text);
            ResultSet rs = ps.executeQuery();
            while ( rs.next() ){
                CelestialBody celestialBody = new CelestialBody(
                        rs.getString("celestialBodyName"),
                        rs.getInt("mass"),
                        rs.getInt("radius"),
                        Category.valueOf(rs.getString("category")),
                        Orbit.valueOf(rs.getString("orbit"))
                );
                celestialBodies.add(celestialBody);
            }
        }
        return celestialBodies;
    }
}