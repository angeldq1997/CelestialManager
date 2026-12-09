package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.AstronautDAO;
import es.angeldam.celestialmanager.model.entity.Astronaut;
import es.angeldam.celestialmanager.model.entity.enums.Nationality;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Arrays;

public class FormAstronaut {
    @FXML public Label formTitle;
    @FXML public TextField txtName;
    @FXML public ComboBox<Nationality> cmbNationality;
    @FXML public ComboBox<Boolean> cmbTrainingComplete;
    @FXML public ComboBox<Boolean> cmbOnActive;
    @FXML public Button btnCancel;
    @FXML public Button btnSave;

    private Astronaut astronautToUpdate;
    private final AstronautDAO astronautDAO = new AstronautDAO();


    @FXML
    public void initialize(Astronaut astronaut) {
        this.astronautToUpdate = astronaut;
        cmbNationality.getItems().addAll(Nationality.values());
        cmbOnActive.getItems().addAll(true, false);
        cmbTrainingComplete.getItems().addAll(true, false);
        addListeners();
        prepareText(astronaut);
    }

    /**
     * Method that change the text of the form to empty when the astronaut is null and with its data when isn't
     * @param astronaut astronaut to edit or null when wants to create a new one
     */
    private void prepareText(Astronaut astronaut) {
        if (astronaut != null){
            txtName.setText(astronaut.getName());
            cmbNationality.setValue(astronaut.getNationality());
            cmbOnActive.setValue(astronaut.isOnActive());
            cmbTrainingComplete.setValue(astronaut.isTraining_complete());
            formTitle.setText("Update astronaut");

        }else{
            txtName.setText("");
            formTitle.setText("Add astronaut");
        }
    }

    /**
     * Method that verify the fields of the astronaut
     * @return True when the data is valid (every field isn't empty) or False when they aren't filled up
     */
    public boolean validData(){
        return !(txtName.getText().isBlank() ||
                cmbNationality.getValue() == null );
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
        txtName.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
        cmbTrainingComplete.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbOnActive.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbNationality.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
    }

    /**
     * Method that stores an astronaut with the data took from the form
     * when there isn't an astronaut selected it makes a new one
     */
    @FXML
    public void saveAstronaut() {
        try{
            Astronaut astronaut = getAstronaut();
            if (this.astronautToUpdate == null){
                if (astronautDAO.save(astronaut)){
                    Utils.alert(Alert.AlertType.INFORMATION, "ASTRONAUT ADDED SUCCESSFULLY", "Astronaut added to the database", "The astronaut " + astronaut.getName() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ASTRONAUT", "The astronaut couldn't be added to database", "The astronaut "+ astronaut.getName() +" couldn`t be added");
                }
            }else {
                astronaut.setIdAstronaut(astronautToUpdate.getIdAstronaut());
                if ( astronautDAO.update(astronaut) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "ASTRONAUT UPDATED", "The astronaut was updated to the database", "The astronaut with name: "+ astronaut.getName() +" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ASTRONAUT", "The astronaut couldn't be uploaded to database", "The astronaut "+ astronaut.getName() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing astronaut on database", "Details: " + e.getMessage());
            System.out.println(Arrays.toString(e.getStackTrace()));
        }
    }

    private Astronaut getAstronaut() {
        String name = txtName.getText();
        Nationality nationality = cmbNationality.getValue();
        boolean onActive = false;
        boolean training_complete = false;
        if ( cmbOnActive.getValue() != null){
            onActive = cmbOnActive.getValue();
        }
        if ( cmbTrainingComplete.getValue() != null){
            training_complete = cmbTrainingComplete.getValue();
        }
        Astronaut astronaut = new Astronaut(0, name, nationality, onActive, training_complete);
        return astronaut;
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