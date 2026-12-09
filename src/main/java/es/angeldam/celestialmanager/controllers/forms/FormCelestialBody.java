package es.angeldam.celestialmanager.controllers.forms;

import es.angeldam.celestialmanager.model.DAO.CelestialBodyDAO;
import es.angeldam.celestialmanager.model.entity.CelestialBody;
import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Arrays;

public class FormCelestialBody {
    @FXML public Label formTitle;
    @FXML public TextField txtName;
    @FXML public TextField txtMass;
    @FXML public TextField txtRadius;
    @FXML public ComboBox<Category> cmbCategory;
    @FXML public ComboBox<Orbit> cmbOrbit;
    @FXML public Button btnCancel;
    @FXML public Button btnSave;

    private CelestialBody celestialBodyToUpdate;
    private final CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();


    @FXML
    public void initialize(CelestialBody celestialBody) {
        this.celestialBodyToUpdate = celestialBody;

        cmbCategory.getItems().addAll(Category.values());
        cmbOrbit.getItems().addAll(Orbit.values());
        addListeners();
        prepareText(celestialBody);
    }

    /**
     * Method that change the text of the form to empty when the celestial body is null and with its data when isn't
     * @param celestialBody celestialBody to edit or null when wants to create a new one
     */
    private void prepareText(CelestialBody celestialBody) {
        if (celestialBody != null){
            txtName.setText(celestialBody.getCelestialBodyName());
            txtMass.setText(String.valueOf( celestialBody.getMass() ));
            txtRadius.setText(String.valueOf( celestialBody.getRadius() ));
            cmbCategory.setValue(celestialBody.getCategory());
            cmbOrbit.setValue(celestialBody.getOrbit());

            formTitle.setText("Update celestial body");

        }else{
            txtName.setText("");
            txtMass.setText("");
            txtRadius.setText("");

            formTitle.setText("Add celestial body");
        }
    }

    /**
     * Method that verify the fields of the celestial body
     * @return True when the data is valid (every field isn't empty) or False when they aren't filled up
     */
    public boolean validData(){
        return !(txtName.getText().isBlank() ||
                cmbCategory.getValue() == null ||
                cmbOrbit.getValue() == null);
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
        txtMass.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
        txtRadius.textProperty().addListener((observable, oldValue, newValue) -> updateSaveButton());
        cmbCategory.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
        cmbOrbit.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if ( options.getValue() != null ){
                updateSaveButton();
            }
        });
    }

    /**
     * Method that stores a celestial body with the data took from the form
     * when there isn't a celestial body selected it makes a new one
     */
    @FXML
    public void saveCelestialBody() {
        try{
            CelestialBody celestialBody = getCelestialBody();

            if (this.celestialBodyToUpdate == null){
                if (celestialBodyDAO.save(celestialBody)){
                    Utils.alert(Alert.AlertType.INFORMATION, "CELESTIAL BODY ADDED SUCCESSFULLY", "Celestial body added to the database", "The celestial body " + celestialBody.getCelestialBodyName() + " was added without errors to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING CELESTIAL BODY", "The celestial body couldn't be added to database", "The celestial body "+ celestialBody.getCelestialBodyName() +" couldn`t be added");
                }
            }else {
                if ( celestialBodyDAO.update(celestialBodyToUpdate, celestialBody) != 0 ){
                    Utils.alert(Alert.AlertType.INFORMATION, "CELESTIAL BODY UPDATED", "The celestial body was updated to the database", "The celestial body with name: "+celestialBody.getCelestialBodyName()+" was updated to the database");
                    closeWindow();
                }else{
                    Utils.alert(Alert.AlertType.ERROR, "ERROR UPDATING CELESTIAL BODY", "The celestial body couldn't be uploaded to database", "The celestial body "+ celestialBody.getCelestialBodyName() +" couldn`t be updated");
                }
            }
        }catch (Exception e){
            Utils.alert(Alert.AlertType.ERROR,"ERROR", "There was an error while storing celestial body on database", "Details: " + e.getMessage());
            System.out.println(Arrays.toString(e.getStackTrace()));
        }
    }

    private CelestialBody getCelestialBody() {
        String name = txtName.getText();
        int mass = 0;
        int radius = 0;
        if ( ! txtMass.getText().isEmpty() ){
            mass = Integer.parseInt(txtMass.getText());
        }
        if ( ! txtMass.getText().isEmpty() ){
            radius = Integer.parseInt(txtRadius.getText());
        }
        Category category = cmbCategory.getValue();
        Orbit orbit = cmbOrbit.getValue();
        return new CelestialBody(name, mass, radius, category, orbit);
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
