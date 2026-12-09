package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormAssignment;
import es.angeldam.celestialmanager.model.DAO.AssignmentDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.Assignment;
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

public class SecondaryControllerAssignment {
    @FXML public TableView<Assignment> assignmentTable;
    @FXML public TableColumn<Assignment, String> assignAstronautCol;
    @FXML public TableColumn<Assignment, String> assignRocketCol;
    @FXML public TableColumn<Assignment, Date> assignPlannedDateCol;
    @FXML public TableColumn<Assignment, String> assignLeaderIdCol;
    @FXML public Button searchButton;
    @FXML public TextField searchAssignmentField;
    @FXML public Button updateAssignmentButton;
    @FXML public Button removeAssignmentButton;
    @FXML public Button saveAssignmentButton;
    @FXML public RadioButton astronautRadio;
    @FXML public RadioButton rocketRadio;
    @FXML public RadioButton plannedDateRadio;
    @FXML public RadioButton leaderRadio;
    @FXML public ToggleGroup filter;

    AssignmentDAO assignmentDAO = new AssignmentDAO();

    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureAssignmentTable(loadAssignments());
        configListeners();
    }

    public void configureAssignmentTable(List<Assignment> assignments) {
        if( assignments == null || assignments.isEmpty() || assignments.getFirst() == null ){
            assignmentTable.setPlaceholder(new Label("There aren't assignments to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There aren't assignments to show");
        }else {
            assignAstronautCol.setCellValueFactory(new PropertyValueFactory<>("astronaut"));
            assignRocketCol.setCellValueFactory(new PropertyValueFactory<>("rocket"));
            assignPlannedDateCol.setCellValueFactory(new PropertyValueFactory<>("plannedDate"));
            assignLeaderIdCol.setCellValueFactory(new PropertyValueFactory<>("leader"));

            ObservableList<Assignment> assignmentObservableList = FXCollections.observableArrayList(assignments);

            assignmentTable.setItems(assignmentObservableList);

            updateAssignmentButton.disableProperty().bind(assignmentTable.getSelectionModel().selectedItemProperty().isNull());
            removeAssignmentButton.disableProperty().bind(assignmentTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the assignments to Java from the database
     * @return the list of assignments that are stored in the database
     */
    public List<Assignment> loadAssignments() {
        List<Assignment> assignmentList = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR,"ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve assignments data.");
        } else {
            try {
                assignmentList = assignmentDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR,"ERROR LOADING ASSIGNMENTS", "There was an error loading assignments", e.getMessage());
            }
        }
        return assignmentList;
    }

    @FXML private void configListeners(){
        addListener(astronautRadio, searchAssignmentField, searchButton);
        addListener(rocketRadio, searchAssignmentField, searchButton);
        addListener(plannedDateRadio, searchAssignmentField, searchButton);
        addListener(leaderRadio, searchAssignmentField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormAstronaut(Assignment assignment) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("formAssignment-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormAssignment controller = fxmlLoader.getController();
            controller.initialize(assignment);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(assignment == null ? "New assignment" : "Update assignment");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Assignment form couldn't be loaded: "+ e.getMessage());
        }
    }

    public void saveAssignment(ActionEvent actionEvent) {
        openFormAstronaut(null);
        configureAssignmentTable(loadAssignments());
    }

    public void updateAssignment(ActionEvent actionEvent) {
        Assignment assignment = assignmentTable.getSelectionModel().getSelectedItem();
        if (assignment == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an assignment selected", "You must select an assignment");
            return;
        }
        openFormAstronaut(assignment);
        configureAssignmentTable(loadAssignments());
        assignmentTable.getSelectionModel().select(assignment);
    }

    public void removeAssignment(ActionEvent actionEvent) {
        Assignment assignment = assignmentTable.getSelectionModel().getSelectedItem();
        if (assignment == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an assignment selected", "You must select an assignment");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on assignment", "Are you sure you want to remove: " + assignment.getIdAssignment() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                if ( assignmentDAO.remove(assignment) ){
                    assignmentTable.getItems().remove(assignment);
                    assignmentTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The astronaut couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchAssignments(ActionEvent actionEvent) {
        try {
            List<Assignment> assignmentList = getListWithFilter();

            if (assignmentList.isEmpty()) {
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND DATA", "Couldn't find data specified with text: " + searchAssignmentField.getText(), "Please try again with another text");
            } else {
                ObservableList<Assignment> astronautObservableList = FXCollections.observableArrayList(assignmentList);
                assignmentTable.setItems(astronautObservableList);
            }
        }catch (InputMismatchException e) {
            if ( e.getMessage().equals("Not valid date") ){
                Utils.alert(Alert.AlertType.ERROR, "ERROR, EMPTY SEARCH", "You have to enter a search with format YYYY-MM-DD: ", "Please try again entering a date");
            }
        } catch (SQLException e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND SEARCH", "You entered: " + searchAssignmentField.getText() + " it produced an exception", e.getMessage());
        }
    }

    private List<Assignment> getListWithFilter() throws SQLException, InputMismatchException {
        List<Assignment> assignmentList = new ArrayList<>();

        if (filter.getSelectedToggle() == null ) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        }else if (filter.getSelectedToggle() == astronautRadio){
            assignmentList = assignmentDAO.getAllAstronaut(searchAssignmentField.getText());

        } else if (filter.getSelectedToggle() == rocketRadio){
            assignmentList = assignmentDAO.getAllRocket(searchAssignmentField.getText());

        } else if (filter.getSelectedToggle() == leaderRadio){
            assignmentList = assignmentDAO.getAllByLeader();

        } else if (filter.getSelectedToggle() == plannedDateRadio){
            if (searchAssignmentField.getText().isEmpty() || ! searchAssignmentField.getText().matches("^\\d{4}\\-(0[1-9]|1[012])\\-(0[1-9]|[12][0-9]|3[01])$")){
                throw new InputMismatchException("Not valid date");
            } else {
                assignmentList = assignmentDAO.getAllWithDate(Date.valueOf(searchAssignmentField.getText()));
            }
        }
        return assignmentList;
    }
}