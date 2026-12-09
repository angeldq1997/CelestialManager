package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.AssignmentDAO;
import es.angeldam.celestialmanager.model.DAO.AstronautDAO;
import es.angeldam.celestialmanager.model.DAO.RocketDAO;
import es.angeldam.celestialmanager.model.entity.Assignment;
import es.angeldam.celestialmanager.model.entity.Astronaut;
import es.angeldam.celestialmanager.model.entity.Rocket;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FormAssignment {
    public Label formTitle;

    public Button btnCancel;
    public Button btnSave;

    public ComboBox<Astronaut> cmbAstronaut;
    public ComboBox<Rocket> cmbRocket;
    public DatePicker dpPlannedDate;
    public ComboBox<Astronaut> cmbLeader;
    private Assignment assignmentToUpdate;
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final AstronautDAO astronautDAO = new AstronautDAO();
    private final RocketDAO rocketDAO = new RocketDAO();

    @FXML
    public void initialize(Assignment assignment) {
        this.assignmentToUpdate = assignment;
        List<Astronaut> astronautList = new ArrayList<>();
        List<Rocket> rocketList = new ArrayList<>();
        try{
            astronautList = astronautDAO.getAll();
            rocketList = rocketDAO.getAll();
        } catch (SQLException e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR DATABASE FORM/ASSIGNMENT", "Error loading database", "There was an error loading data from the database");
        }
        cmbAstronaut.getItems().addAll(astronautList);
        cmbRocket.getItems().addAll(rocketList);
        cmbLeader.getItems().addAll(astronautList);
        addListeners();
        prepareText(assignment);
    }

    /**
     * Method that change the text of the form to empty when the assignment is null and with its data when isn't
     * @param assignment assignment to edit or null when wants to create a new one
     */
    private void prepareText(Assignment assignment) {
        if (assignment != null){
            cmbAstronaut.setValue(assignment.getAstronaut());
            cmbRocket.setValue(assignment.getRocket());
            dpPlannedDate.setValue(assignment.getPlannedDate().toLocalDate());
            cmbLeader.setValue(assignment.getLeader());
            formTitle.setText("Update astronaut");

        }else{
            formTitle.setText("Add astronaut");
        }
    }

    /**
     * Method that verify the fields of the assignment
     * @return True when the data is valid (every field is set) or False when they are null
     */
    public boolean validData(){
        return !(cmbAstronaut.getValue() == null ||
                cmbRocket.getValue() == null ||
                dpPlannedDate.getValue() == null);
    }

    /**
     * Method that updates the save button to enable it when the condition is met
     */
    private void updateSaveButton() {
        btnSave.setDisable(!validData());
    }

    /**
     * Method that adds listener to multiples fields
     */
    private void addListeners(){
        cmbAstronaut.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbRocket.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        dpPlannedDate.setOnAction(action ->{
            if ( dpPlannedDate.getValue() != null ){
                updateSaveButton();
            }
        });
    }

    /**
     * Method that stores an astronaut with the data took from the form
     * when there isn't an astronaut selected it makes a new one
     */
    @FXML
    public void saveAssignment() {
        try{
            Astronaut astronaut = cmbAstronaut.getValue();
            Rocket rocket = cmbRocket.getValue();
            Date plannedDate = Date.valueOf(dpPlannedDate.getValue());
            Astronaut leader = cmbLeader.getValue();
            Assignment assignment = new Assignment(0, astronaut, rocket, plannedDate, leader);
            if (this.assignmentToUpdate == null){
                if (assignmentDAO.save(assignment)){
                    Utils.alert(Alert.AlertType.INFORMATION, "ASSIGNMENT ADDED SUCCESSFULLY", "Assignment added to the database", "The assignment " + assignment.getIdAssignment() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ASSIGNMENT", "The assignment couldn't be added to database", "The assignment "+ assignment.getIdAssignment() +" couldn`t be added");
                }
            }else {
                assignment.setIdAssignment(assignmentToUpdate.getIdAssignment());
                if ( assignmentDAO.update(assignment) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "ASSIGNMENT UPDATED", "The assignment was updated to the database", "The assignment with name: "+ assignment.getIdAssignment() +" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ASSIGNMENT", "The assignment couldn't be uploaded to database", "The assignment "+ assignment.getIdAssignment() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing assignment on database", "Details: " + e.getMessage());
            System.out.println(Arrays.toString(e.getStackTrace()));
        }
    }

    /**
     * Method to close the form window
     */
    @FXML
    public void closeWindow() {
        Stage stage = (Stage) formTitle.getScene().getWindow();
        stage.close();
    }
}
