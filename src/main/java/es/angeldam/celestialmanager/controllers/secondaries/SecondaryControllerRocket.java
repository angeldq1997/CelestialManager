package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormRocket;
import es.angeldam.celestialmanager.model.DAO.RocketDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Rocket;
import es.angeldam.celestialmanager.model.entity.TakeOff;
import es.angeldam.celestialmanager.utils.Utils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SecondaryControllerRocket {
    public TableView<Rocket> rocketTable;
    public TableColumn<Rocket, String> rNameCol;
    public TableColumn<Rocket, Integer> rFuelTankCol;
    public TableColumn<Rocket, String> rModuleListCol;

    public Button searchButton;
    public TextField searchRocketField;
    public Button updateRocketButton;
    public Button removeRocketButton;
    public Button saveRocketButton;

    public RadioButton nameRadio;
    public RadioButton fuelTankRadio;
    public RadioButton moduleListRadio;

    public ToggleGroup filter;

    RocketDAO rocketDAO = new RocketDAO();
    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureRocketTable(loadRockets());
        configListeners();
    }

    public void configureRocketTable(List<Rocket> rockets) {
        if( rockets == null || rockets.isEmpty() || rockets.getFirst() == null ){
            rocketTable.setPlaceholder(new Label("There isn't rockets to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There aren't rockets to show");
        }else {
            rNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            rFuelTankCol.setCellValueFactory(new PropertyValueFactory<>("fuelTank"));
            rModuleListCol.setCellValueFactory(new PropertyValueFactory<>("moduleList"));

            ObservableList<Rocket> rocketObservableList = FXCollections.observableArrayList(rockets);

            rocketTable.setItems(rocketObservableList);

            updateRocketButton.disableProperty().bind(rocketTable.getSelectionModel().selectedItemProperty().isNull());
            removeRocketButton.disableProperty().bind(rocketTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the rockets to Java from the database
     * @return the list of rockets that are stored in the database
     */
    public List<Rocket> loadRockets() {
        List<Rocket> rocketList = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR,"ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve rocket data.");
        } else {
            try {
                rocketList = rocketDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR,"ERROR LOADING ROCKETS", "There was an error loading rockets", e.getMessage());
            }
        }
        return rocketList;
    }

    @FXML private void configListeners(){
        addListener(nameRadio, searchRocketField, searchButton);
        addListener(fuelTankRadio, searchRocketField, searchButton);
        addListener(moduleListRadio, searchRocketField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormRocket(Rocket rocket) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("formRocket-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormRocket controller = fxmlLoader.getController();
            controller.initialize(rocket);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(rocket == null ? "New rocket" : "Update rocket");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Rocket form couldn't be loaded: "+ e.getMessage());
        }
    }

    public void saveRocket(ActionEvent actionEvent) {
        openFormRocket(null);
        configureRocketTable(loadRockets());
    }

    public void updateRocket(ActionEvent actionEvent) {
        Rocket rocket = rocketTable.getSelectionModel().getSelectedItem();
        if (rocket == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an rocket selected", "You must select an rocket");
            return;
        }
        openFormRocket(rocket);
        configureRocketTable(loadRockets());
        rocketTable.getSelectionModel().select(rocket);
    }

    public void removeRocket(ActionEvent actionEvent) {
        Rocket rocket = rocketTable.getSelectionModel().getSelectedItem();
        if (rocket == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an rocket selected", "You must select an rocket");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on rocket", "Are you sure you want to remove: " + rocket.getName() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                if ( rocketDAO.remove(rocket) ){
                    rocketTable.getItems().remove(rocket);
                    rocketTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The rocket couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchRockets(ActionEvent actionEvent) {
        try {
            List<Rocket> rocketList = getListWithFilter();
                    rocketDAO.getWithPartialName(searchRocketField.getText());
            if ( rocketList.isEmpty()){
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND ROCKET", "Couldn't find rocket specified with name: " + searchRocketField.getText(), "Please try again with another text");

            }else{
                ObservableList<Rocket> rocketObservableList = FXCollections.observableArrayList(rocketList);
                rocketTable.setItems(rocketObservableList);
            }
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND ROCKET", "Rocket with name: " + searchRocketField.getText() + " produced an exception", e.getMessage());
        }
    }

    private List<Rocket> getListWithFilter() throws SQLException {
        List<Rocket> rocketList = new ArrayList<>();
        if (filter.getSelectedToggle() == null ) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        }else if (filter.getSelectedToggle() == nameRadio){
            rocketList = rocketDAO.getWithPartialName(searchRocketField.getText());

        } else if (filter.getSelectedToggle() == fuelTankRadio){
            rocketList = rocketDAO.getFuelTankMoreThan(Integer.parseInt(searchRocketField.getText()));

        } else if (filter.getSelectedToggle() == moduleListRadio){
            rocketList = rocketDAO.getContainsModule(searchRocketField.getText());

        }
        return rocketList;
    }
}