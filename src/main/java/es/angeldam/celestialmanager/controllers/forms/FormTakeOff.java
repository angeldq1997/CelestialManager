package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.ProjectDAO;
import es.angeldam.celestialmanager.model.DAO.RocketDAO;
import es.angeldam.celestialmanager.model.DAO.TakeOffDAO;
import es.angeldam.celestialmanager.model.entity.Project;
import es.angeldam.celestialmanager.model.entity.Rocket;
import es.angeldam.celestialmanager.model.entity.TakeOff;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Arrays;

public class FormTakeOff {

    public Label formTitle;
    public ComboBox<Project> cmbProject;
    public ComboBox<Rocket> cmbRocket;
    public DatePicker dpTakeOffDate;
    public DatePicker dpReturnDate;

    public Button btnCancel;
    public Button btnSave;

    private TakeOff takeOffToUpdate;
    private final TakeOffDAO takeOffDAO = new TakeOffDAO();
    private final RocketDAO rocketDAO = new RocketDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();


    @FXML
    public void initialize(TakeOff takeOff) {
        this.takeOffToUpdate = takeOff;
        try {
            cmbProject.getItems().addAll(projectDAO.getAll());
            cmbRocket.setItems((ObservableList<Rocket>) rocketDAO.getAll());
        } catch (SQLException e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR DATABASE FORM/TAKEOFF", "Error loading database", "There was an error loading data from the database");
        }
        addListeners();
        prepareText(takeOff);
    }

    /**
     * Method that change the text of the form to empty when the take-off is null and with its data when isn't
     * @param takeOff takeOff to edit or null when wants to create a new one
     */
    private void prepareText(TakeOff takeOff) {
        if (takeOff != null){
            cmbProject.setValue(takeOff.getProject());
            cmbRocket.setValue(takeOff.getRocket());
            dpTakeOffDate.setValue(takeOff.getTakeOffDate().toLocalDate());
            dpReturnDate.setValue(takeOff.getReturnDate().toLocalDate());
            formTitle.setText("Update takeOff");

        }else{
            formTitle.setText("Add takeOff");
        }
    }

    /**
     * Method that verify the fields of the take-off
     * @return True when the data is valid (every field isn't empty) or False when they aren't filled up
     */
    public boolean validData(){
        return !( cmbProject.getValue() == null ||
                cmbRocket.getValue() == null ||
                dpTakeOffDate.getValue() == null );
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
        cmbRocket.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbProject.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        dpTakeOffDate.setOnAction(action ->{
            if ( dpTakeOffDate.getValue() != null ){
                updateSaveButton();
            }
        });
    }

    /**
     * Method that stores a take-off with the data took from the form
     * when there isn't a take-off selected it makes a new one
     */
    @FXML
    public void saveTakeOff() {
        try{
            Project project = cmbProject.getValue();
            Rocket rocket = cmbRocket.getValue();
            Date takeOffDate = Date.valueOf( dpTakeOffDate.getValue());
            Date returnDate = Date.valueOf( dpReturnDate.getValue());
            TakeOff takeOff = new TakeOff(0, project, rocket, takeOffDate, returnDate);
            if (this.takeOffToUpdate == null){
                if (takeOffDAO.save(takeOff)){
                    Utils.alert(Alert.AlertType.INFORMATION, "TAKE-OFF ADDED SUCCESSFULLY", "Take-off added to the database", "The takeOff " + takeOff.getIdTakeOff() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING TAKE-OFF", "The take-off couldn't be added to database", "The takeOff "+ takeOff.getIdTakeOff() +" couldn`t be added");
                }
            }else {
                takeOff.setIdTakeOff(takeOffToUpdate.getIdTakeOff());
                if ( takeOffDAO.update(takeOff) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "TAKE-OFF UPDATED", "The take-off was updated to the database", "The takeOff with name: "+ takeOff.getIdTakeOff() +" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING TAKE-OFF", "The take-off couldn't be uploaded to database", "The takeOff "+ takeOff.getIdTakeOff() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing take-off on database", "Details: " + e.getMessage());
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