package es.angeldam.celestialmanager.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Principal controller of the app, it initializes when the principal window of the program is opened
 */
public class PrincipalController {
    @FXML public TabPane tabPane;
    @FXML public Tab illustratorTab;
    public Tab celestialBodyTab;
    public Tab astronautTab;
    public Tab assignmentTab;

    /**
     * Method that will initiate by default when the view is called, it hides the tabs to the normal user
     */
    @FXML
    public void initialize() {

    }
}