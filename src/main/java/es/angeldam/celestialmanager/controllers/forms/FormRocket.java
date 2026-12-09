package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.RocketDAO;
import es.angeldam.celestialmanager.model.entity.Rocket;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Arrays;

public class FormRocket {

    public Label formTitle;
    public TextField txtName;
    public TextField txtFuelTank;
    public TextField txtModuleList;
    public Button btnCancel;
    public Button btnSave;

    Rocket rocketToUpdate;
    RocketDAO rocketDAO = new RocketDAO();

    @FXML
    public void initialize(Rocket rocket) {
        this.rocketToUpdate = rocket;
        addListeners();
        prepareText(rocket);
    }

    /**
     * Method that change the text of the form to empty when the rocket is null and with its data when isn't
     * @param rocket rocket to edit or null when wants to create a new one
     */
    private void prepareText(Rocket rocket) {
        if (rocket != null){
            txtName.setText(rocket.getName());
            txtFuelTank.setText(String.valueOf(rocket.getFuelTank()));
            txtModuleList.setText(rocket.getModuleList());
            formTitle.setText("Update rocket");

        }else{
            txtName.setText("");
            formTitle.setText("Add rocket");
        }
    }

    /**
     * Method that verify the fields of the rocket
     * @return True when the data is valid (every field isn't empty) or False when they aren't filled up
     */
    public boolean validData(){
        return !(txtName.getText().isBlank() ||
                txtFuelTank.getText().isBlank() ||
                txtModuleList.getText().isBlank());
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
        txtFuelTank.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
        txtModuleList.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
    }

    /**
     * Method that stores a rocket with the data took from the form
     * when there isn't a rocket selected it makes a new one
     */
    @FXML
    public void saveRocket() {
        try{
            String name = txtName.getText();
            int fuelTank = Integer.parseInt(txtFuelTank.getText());
            String moduleList = txtModuleList.getText();
            Rocket rocket = new Rocket(0, name, fuelTank, moduleList);
            if (this.rocketToUpdate == null){
                if (rocketDAO.save(rocket)){
                    Utils.alert(Alert.AlertType.INFORMATION, "ROCKET ADDED SUCCESSFULLY", "Rocket added to the database", "The rocket " + rocket.getName() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ROCKET", "The ROCKET couldn't be added to database", "The rocket "+ rocket.getName() +" couldn`t be added");
                }
            }else {
                rocket.setIdRocket(rocketToUpdate.getIdRocket());
                if ( rocketDAO.update(rocket) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "ROCKET UPDATED", "The rocket was updated to the database", "The rocket with name: "+ rocket.getName() +" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING ROCKET", "The rocket couldn't be uploaded to database", "The rocket "+ rocket.getName() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing rocket on database", "Details: " + e.getMessage());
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