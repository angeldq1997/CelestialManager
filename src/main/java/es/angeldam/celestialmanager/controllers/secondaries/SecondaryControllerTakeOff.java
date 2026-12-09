package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormTakeOff;
import es.angeldam.celestialmanager.model.DAO.TakeOffDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Astronaut;
import es.angeldam.celestialmanager.model.entity.Project;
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
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;

public class SecondaryControllerTakeOff {

    public TableView<TakeOff> takeOffTable;
    public TableColumn<TakeOff, Project> tProjectCol;
    public TableColumn<TakeOff, Rocket> tRocketCol;
    public TableColumn<TakeOff, Date> tTakeOffDateCol;
    public TableColumn<TakeOff, Date> tReturnDateCol;

    public Button searchButton;
    public TextField searchTakeOffField;
    public Button updateTakeOffButton;
    public Button removeTakeOffButton;
    public Button saveTakeOffButton;

    public RadioButton projectRadio;
    public RadioButton rocketRadio;
    public RadioButton takeOffRadio;
    public RadioButton returnRadio;
    public ToggleGroup filter;

    TakeOffDAO takeOffDAO = new TakeOffDAO();

    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureTakeOffTable(loadTakeOffs());
        configureTakeOffTable(loadTakeOffs());
        configListeners();
    }

    public void configureTakeOffTable(List<TakeOff> takeOffs) {
        if( takeOffs == null || takeOffs.isEmpty() || takeOffs.getFirst() == null ){
            takeOffTable.setPlaceholder(new Label("There aren't take-offs to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There aren't take-offs to show");
        }else {
            tProjectCol.setCellValueFactory(new PropertyValueFactory<>("project"));
            tRocketCol.setCellValueFactory(new PropertyValueFactory<>("rocket"));
            tTakeOffDateCol.setCellValueFactory(new PropertyValueFactory<>("takeOffDate"));
            tReturnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

            ObservableList<TakeOff> takeOffObservableList = FXCollections.observableArrayList(takeOffs);

            takeOffTable.setItems(takeOffObservableList);

            updateTakeOffButton.disableProperty().bind(takeOffTable.getSelectionModel().selectedItemProperty().isNull());
            removeTakeOffButton.disableProperty().bind(takeOffTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the take-offs to Java from the database
     * @return the list of take-offs that are stored in the database
     */
    public List<TakeOff> loadTakeOffs() {
        List<TakeOff> takeOffList = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR,"ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve take-off data.");
        } else {
            try {
                takeOffList = takeOffDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR,"ERROR LOADING TAKE-OFFS", "There was an error loading take-offs", e.getMessage());
            }
        }
        return takeOffList;
    }

    @FXML private void configListeners(){
        addListener(projectRadio, searchTakeOffField, searchButton);
        addListener(rocketRadio, searchTakeOffField, searchButton);
        addListener(takeOffRadio, searchTakeOffField, searchButton);
        addListener(returnRadio, searchTakeOffField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormTakeOff(TakeOff takeOff) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("takeOff-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormTakeOff controller = fxmlLoader.getController();
            controller.initialize(takeOff);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(takeOff == null ? "New take-off" : "Update take-off");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Take-off form couldn't be loaded: "+ e.getMessage());
        }
    }

    public void saveTakeOff(ActionEvent actionEvent) {
        openFormTakeOff(null);
        configureTakeOffTable(loadTakeOffs());
    }

    public void updateTakeOff(ActionEvent actionEvent) {
        TakeOff takeOff = takeOffTable.getSelectionModel().getSelectedItem();
        if (takeOff == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an take-off selected", "You must select an take-off");
            return;
        }
        openFormTakeOff(takeOff);
        configureTakeOffTable(loadTakeOffs());
        takeOffTable.getSelectionModel().select(takeOff);
    }

    public void removeTakeOff(ActionEvent actionEvent) {
        TakeOff takeOff = takeOffTable.getSelectionModel().getSelectedItem();
        if (takeOff == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an take-off selected", "You must select an take-off");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on take-off", "Are you sure you want to remove: " + takeOff.getIdTakeOff() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                if ( takeOffDAO.remove(takeOff) ){
                    takeOffTable.getItems().remove(takeOff);
                    takeOffTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The takeOff couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchTakeOffs(ActionEvent actionEvent) {
        try {
            List<TakeOff> takeOffList = getListWithFilter();

            if ( takeOffList.isEmpty()){
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND TAKE-OFF", "Couldn't find take-off specified with name: " + searchTakeOffField.getText(), "Please try again with another text");
            }else{
                ObservableList<TakeOff> takeOffObservableList = FXCollections.observableArrayList(takeOffList);
                takeOffTable.setItems(takeOffObservableList);
            }
        }catch ( InputMismatchException e ) {
            if ( e.getMessage().equals("Not valid date")) {
                Utils.alert(Alert.AlertType.ERROR, "ERROR, EMPTY SEARCH", "You have to enter a search with format YYYY-MM-DD: ", "Please try again entering a date");
            }
        }catch ( SQLException e ) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND TAKE-OFF", "Take-off with name: " + searchTakeOffField.getText() + " produced an exception", e.getMessage());
        }
    }

    private List<TakeOff> getListWithFilter() throws SQLException {
        List<TakeOff> takeOffList = new ArrayList<>();
        if (filter.getSelectedToggle() == null ) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        }else if (filter.getSelectedToggle() == rocketRadio){
            takeOffList = takeOffDAO.getRocketLike(searchTakeOffField.getText());

        } else if (filter.getSelectedToggle() == projectRadio){
            takeOffList = takeOffDAO.getProjectObjectiveLike(searchTakeOffField.getText());

        } else if (filter.getSelectedToggle() == takeOffRadio){
            if (searchTakeOffField.getText().isEmpty() || ! searchTakeOffField.getText().matches("^\\d{4}\\-(0[1-9]|1[012])\\-(0[1-9]|[12][0-9]|3[01])$")){
                throw new InputMismatchException("Not valid date");
            } else {
                takeOffList = takeOffDAO.getWithTakeOffDate(Date.valueOf(searchTakeOffField.getText()));
            }

        } else if (filter.getSelectedToggle() == returnRadio || ! searchTakeOffField.getText().matches("^\\d{4}\\-(0[1-9]|1[012])\\-(0[1-9]|[12][0-9]|3[01])$")){
            if (searchTakeOffField.getText().isEmpty()){
                throw new InputMismatchException("Not valid date");
            } else {
                takeOffList = takeOffDAO.getWithReturnDate(Date.valueOf(searchTakeOffField.getText()));
            }
        }
        return takeOffList;
    }
}