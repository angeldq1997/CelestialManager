package es.angeldam.celestialmanager.model.DAO;

import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Class that manages the data access of a user (as an object), this has the objective to do the operations to get the data from the database and bring it to Java.
 * This makes it usable for the methods and systems that requires it.
 */
public class UserDAO {
    private final static String SQL_GET_BY_ID = "SELECT * FROM user where idUser =?";
    private final static String SQL_GET_BY_NAME = "SELECT * FROM user where username =?";
    private final static String SQL_INSERT = "INSERT INTO user (username, password) VALUES (?,?)";
    private final static String SQL_UPDATE = "UPDATE user SET username =?, password =? WHERE idUser = ?";
    private final static String SQL_DELETE = "DELETE FROM user WHERE idUser = ?";


    /**
     * Static method that retrieve the user which code is received by the method
     * @param userCodeToSearch the user code, which will be searched on the database
     * @return the user found with his/her password, type and username or NULL if it couldn't find it
     * @throws SQLException if the columnLabel is not valid; if a database access error occurs or this method is called on a closed result set
     */
    public static User getById(int userCodeToSearch) throws SQLException {
        User user = null;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_GET_BY_ID)) {
            ps.setInt(1, userCodeToSearch);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user = new User(
                        rs.getString("username"),
                        rs.getString("password")
                );
            }
        }
        return user;
    }

    /**
     * Static method that retrieve the user which name is received by the method
     * @param userNameToSearch the username, which will be searched on the database
     * @return the user found with his/her password, type and username or NULL if it couldn't find it
     * @throws SQLException if the columnLabel is not valid; if a database access error occurs or this method is called on a closed result set
     */
    public static User getByName(String userNameToSearch) throws SQLException {
        User user = null;
        try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_GET_BY_NAME)) {
            ps.setString(1, userNameToSearch);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user = new User(
                        rs.getInt("idUser"),
                        rs.getString("username"),
                        rs.getString("password")
                );
            }
        }
        return user;
    }

    /**
     * Static method that send the user data to the database to be stored
     * @param user the user which data will be stored on the database
     * @return True if the user was added to the database or False it couldn't be added
     * @throws SQLException if the columnLabel is not valid; if a database access error occurs or this method is called on a closed result set
     */
    public static boolean save(User user) throws SQLException {
        boolean added = false;
        if ((user != null) && getById(user.getUserCode()) == null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_INSERT)) {
                ps.setString(1, user.getUserName());
                ps.setString(2, user.getPassword());
                ps.executeUpdate();
                added = true;
            }
        }
        return added;
    }

    /**
     * Static method that send the user data to the database to be stored
     * @param user the user which data will be replaced on the database
     * @return True if the user was updated to the database or False it couldn't be updated
     * @throws SQLException if the columnLabel is not valid; if a database access error occurs or this method is called on a closed result set
     */
    public static boolean update(User user) throws SQLException {
        boolean updated = false;
        if (user != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_UPDATE)) {
                ps.setString(1, user.getUserName());
                ps.setString(2, user.getPassword());
                ps.setInt(3, user.getUserCode());
                ps.executeUpdate();
                updated = true;
            }
        }
        return updated;
    }

    /**
     * Static method that send the user data to the database to be erased
     * @param userCodeToSearch the user code for identifying the user
     * @return True if the user was erased from the database or False it couldn't be erased
     * @throws SQLException if the columnLabel is not valid; if a database access error occurs or this method is called on a closed result set
     */
    public static boolean remove(int userCodeToSearch) throws SQLException {
        boolean deleted = false;
        if (getById(userCodeToSearch) != null) {
            try (PreparedStatement ps = ConnectionBD.getConnection().prepareStatement(SQL_DELETE)) {
                ps.setInt(1, userCodeToSearch);
                ps.executeUpdate();
                deleted = true;
            }
        }
        return deleted;
    }
}