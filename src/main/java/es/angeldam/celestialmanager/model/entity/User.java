package es.angeldam.celestialmanager.model.entity;

/**
 * Class that store the information structure of a User, it follows a singleton pattern
 */
public class User {
    private static User instance;

    private int userCode;
    private String password;
    private String userName;

    /**
     * Full-equip constructor of a User object
     * @param userCode code of the user that relates its position to the database
     * @param userName username which allows a user to have a nick for the database
     * @param password password that a user uses to enter to the app
     */
    public User(int userCode, String userName, String password) {
        this.userCode = userCode;
        this.userName = userName;
        this.password = password;
    }

    /**
     * Constructor of User
     * @param userName username which allows a user to have a nick for the database
     * @param password password that a user uses to enter to the app
     */
    public User(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    /**
     * Method to the get the singleton
     * @return the instance of the user
     */
    public static User getInstance() {
        return instance;
    }

    /**
     * Method that updates the singleton with a new User
     * @param userName username which allows a user to have a nick for the database
     * @param password password that a user uses to enter to the app
     * @return the instance of the user with the new data
     */
    public static User redefineInstance(String userName, String password) {
        instance = new User(userName, password);
        return instance;
    }

    /**
     * Getter of the user code
     * @return the code of the concrete user
     */
    public int getUserCode() {
        return userCode;
    }

    /**
     * Getter of the username
     * @return the username of the concrete user
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Getter of the password
     * @return the password of the concrete user
     */
    public String getPassword() {
        return password;
    }
}