package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.CelestialBodyDAO;
import es.angeldam.celestialmanager.model.DAO.ProjectDAO;
import es.angeldam.celestialmanager.model.entity.CelestialBody;
import es.angeldam.celestialmanager.model.entity.Project;
import es.angeldam.celestialmanager.model.entity.enums.Office;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Arrays;

public class FormProject {

    public Label formTitle;
    public TextField txtObjective;
    public ComboBox<Office> cmbOffice;
    public ComboBox<CelestialBody> cmbCelestialBody;
    public Button btnCancel;
    public Button btnSave;
    private Project projectToUpdate;

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();

    @FXML
    public void initialize(Project project) {
        this.projectToUpdate = project;
        cmbOffice.getItems().addAll(Office.values());
        try {
            cmbCelestialBody.getItems().addAll(celestialBodyDAO.getAll());
        } catch (SQLException e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR DATABASE FORM/PROJECT", "Error loading database", "There was an error loading data from the database");
        }
        addListeners();
        prepareText(project);
    }

    /**
     * Method that change the text of the form to empty when the project is null and with its data when isn't
     * @param project project to edit or null when wants to create a new one
     */
    private void prepareText(Project project) {
        if (project != null){
            txtObjective.setText(project.getObjective());
            cmbOffice.setValue(project.getOffice());
            cmbCelestialBody.setValue(project.getCelestialBody());

        }else{
            txtObjective.setText("");
            formTitle.setText("Add project");
        }
    }

    /**
     * Method that verify the fields of the project
     * @return True when the data is valid (every field isn't empty) or False when they aren't filled up
     */
    public boolean validData(){
        return !(txtObjective.getText().isBlank() ||
                cmbOffice.getValue() == null ||
                cmbCelestialBody.getValue() == null);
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
        txtObjective.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
        cmbCelestialBody.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbOffice.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
    }

    /**
     * Method that stores a project with the data took from the form
     * when there isn't a project selected it makes a new one
     */
    @FXML
    public void saveProject() {
        try{
            String objective = txtObjective.getText();
            Office office = cmbOffice.getValue();
            CelestialBody celestialBody = cmbCelestialBody.getValue();
            Project project = new Project(0, objective, office, celestialBody);
            if (this.projectToUpdate == null){
                if (projectDAO.save(project)){
                    Utils.alert(Alert.AlertType.INFORMATION, "PROJECT ADDED SUCCESSFULLY", "Project added to the database", "The project " + project.getIdProject() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING PROJECT", "The project couldn't be added to database", "The project "+ project.getIdProject() +" couldn`t be added");
                }
            }else {
                project.setIdProject(projectToUpdate.getIdProject());
                if ( projectDAO.update(project) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "PROJECT UPDATED", "The project was updated to the database", "The project with name: "+ project.getIdProject() +" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING PROJECT", "The project couldn't be uploaded to database", "The project "+ project.getIdProject() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing project on database", "Details: " + e.getMessage());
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
