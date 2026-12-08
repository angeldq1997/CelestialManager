package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormAstronaut;
import es.angeldam.celestialmanager.model.DAO.AstronautDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Astronaut;
import es.angeldam.celestialmanager.model.entity.enums.Nationality;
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

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SecondaryControllerAstronaut {

    @FXML public TableView<Astronaut> astronautTable;
    @FXML public TableColumn<Astronaut, String> aNameCol;
    @FXML public TableColumn<Astronaut, Nationality> aNationalityCol;
    @FXML public TableColumn<Astronaut, Boolean> aOnActiveCol;
    @FXML public TableColumn<Astronaut, Boolean> aTrainingCompleteCol;

    @FXML public Button searchButton;
    @FXML public TextField searchAstronautField;
    @FXML public Button updateAstronautButton;
    @FXML public Button removeAstronautButton;
    @FXML public Button saveAstronautButton;

    @FXML public RadioButton nameRadio;
    @FXML public RadioButton nationalityRadio;
    @FXML public RadioButton onActiveRadio;
    @FXML public RadioButton trainingCompleteRadio;
    @FXML public RadioButton allowedNotLeaderSpecifiedOrbitRadio;
    @FXML public RadioButton noRocketsRadio;
    public ToggleGroup filter;

    AstronautDAO astronautDAO = new AstronautDAO();

    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureAstronautTable(loadAstronauts());
        configListeners();
    }

    public void configureAstronautTable(List<Astronaut> astronauts) {
        if( astronauts == null || astronauts.isEmpty() || astronauts.getFirst() == null ){
            astronautTable.setPlaceholder(new Label("There isn't astronauts to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There aren't astronauts to show");
        }else {
            aNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            aNationalityCol.setCellValueFactory(new PropertyValueFactory<>("nationality"));
            aOnActiveCol.setCellValueFactory(new PropertyValueFactory<>("onActive"));
            aTrainingCompleteCol.setCellValueFactory(new PropertyValueFactory<>("training_complete"));

            ObservableList<Astronaut> astronautObservableList = FXCollections.observableArrayList(astronauts);

            astronautTable.setItems(astronautObservableList);

            updateAstronautButton.disableProperty().bind(astronautTable.getSelectionModel().selectedItemProperty().isNull());
            removeAstronautButton.disableProperty().bind(astronautTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the astronauts to Java from the database
     * @return the list of astronauts that are stored in the database
     */
    public List<Astronaut> loadAstronauts() {
        List<Astronaut> astronautList = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR,"ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve astronaut data.");
        } else {
            try {
                astronautList = astronautDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR,"ERROR LOADING ASTRONAUTS", "There was an error loading astronauts", e.getMessage());
            }
        }
        return astronautList;
    }

    @FXML private void configListeners(){
        addListener(nameRadio, searchAstronautField, searchButton);
        addListener(nationalityRadio, searchAstronautField, searchButton);
        addListener(onActiveRadio, searchAstronautField, searchButton);
        addListener(trainingCompleteRadio, searchAstronautField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormAstronaut(Astronaut astronaut) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("formAstronaut-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormAstronaut controller = fxmlLoader.getController();
            controller.initialize(astronaut);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(astronaut == null ? "New astronaut" : "Update astronaut");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Astronaut form couldn't be loaded: "+ e.getMessage());
        }
    }

    public void saveAstronaut(ActionEvent actionEvent) {
        openFormAstronaut(null);
        configureAstronautTable(loadAstronauts());
    }

    public void updateAstronaut(ActionEvent actionEvent) {
        Astronaut astronaut = astronautTable.getSelectionModel().getSelectedItem();
        if (astronaut == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an astronaut selected", "You must select an astronaut");
            return;
        }
        openFormAstronaut(astronaut);
        configureAstronautTable(loadAstronauts());
        astronautTable.getSelectionModel().select(astronaut);
    }

    public void removeAstronaut(ActionEvent actionEvent) {
        Astronaut astronaut = astronautTable.getSelectionModel().getSelectedItem();
        if (astronaut == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an astronaut selected", "You must select an astronaut");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on astronaut", "Are you sure you want to remove: " + astronaut.getName() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                int idAstronaut = astronautTable.getSelectionModel().getSelectedItem().getIdAstronaut();

                if ( astronautDAO.remove(astronaut) ){
                    astronautTable.getItems().remove(astronaut);
                    astronautTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The astronaut couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchAstronauts(ActionEvent actionEvent) {
        try {
            List<Astronaut> astronautList = getListWithFilter();

            if ( astronautList.isEmpty() ){
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND DATA", "Couldn't find data specified with text: " + searchAstronautField.getText(), "Please try again with another text");
            } else {
                ObservableList<Astronaut> astronautObservableList = FXCollections.observableArrayList(astronautList);
                astronautTable.setItems(astronautObservableList);
            }
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND SEARCH", "You entered: " + searchAstronautField.getText() + " it produced an exception", e.getMessage());
        }
    }

    private List<Astronaut> getListWithFilter() throws SQLException {
        List<Astronaut> astronautList = new ArrayList<>();
        if (filter.getSelectedToggle() == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        } else if (filter.getSelectedToggle() == nameRadio) {
            astronautList = astronautDAO.getWithPartialName(searchAstronautField.getText());

        } else if (filter.getSelectedToggle() == nationalityRadio) {
            astronautList = astronautDAO.getWithNationality(String.valueOf(searchAstronautField.getText()));

        } else if (filter.getSelectedToggle() == allowedNotLeaderSpecifiedOrbitRadio) {
            astronautList = astronautDAO.getAllowedNotLeaderSpecifiedOrbit(searchAstronautField.getText());

        } else if (filter.getSelectedToggle() == noRocketsRadio){
            astronautList = astronautDAO.getWithoutRocketAssigned();

        }else if (filter.getSelectedToggle() == onActiveRadio){
            if (searchAstronautField.getText().isEmpty()){
                Utils.alert(Alert.AlertType.ERROR, "ERROR, EMPTY SEARCH", "You have to enter if training is complete: ", "Please try again entering a response");
            } else {
                astronautList = astronautDAO.getOnActive(checkBoolean(searchAstronautField.getText()));
            }

        } else if (filter.getSelectedToggle() == trainingCompleteRadio){
            if (searchAstronautField.getText().isEmpty()){
                Utils.alert(Alert.AlertType.ERROR, "ERROR, EMPTY SEARCH", "You have to enter if astronaut is active: ", "Please try again entering a response");
            } else {
                astronautList = astronautDAO.getTrainingComplete(checkBoolean(searchAstronautField.getText()));
            }
        }
        return astronautList;
    }

    private boolean checkBoolean(String text){
        return text.equalsIgnoreCase("yes")
                || text.equalsIgnoreCase("t")
                || text.equalsIgnoreCase("true");
    }
}