package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormAssignment;
import es.angeldam.celestialmanager.model.DAO.AssignmentDAO;
import es.angeldam.celestialmanager.model.DAO.AstronautDAO;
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
import java.util.List;
import java.util.Optional;

public class SecondaryControllerAssignment {
    public TableView<Assignment> assignmentTable;
    public TableColumn<Assignment, String> assignAstronautCol;
    public TableColumn<Assignment, String> assignRocketCol;
    public TableColumn<Assignment, Date> assignPlannedDateCol;
    public TableColumn<Assignment, String> assignLeaderIdCol;
    public Button searchButton;
    public TextField searchAssignmentField;
    public Button updateAssignmentButton;
    public Button removeAssignmentButton;
    public Button saveAssignmentButton;
    public RadioButton astronautRadio;
    public RadioButton rocketRadio;
    public RadioButton plannedDateRadio;
    public RadioButton leaderRadio;
    public ToggleGroup filter;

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
                int idAssignment = assignmentTable.getSelectionModel().getSelectedItem().getIdAssignment();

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
            AstronautDAO astronautDAO = new AstronautDAO();
            List<Assignment> assignmentList = assignmentDAO.getAllAstronaut(astronautDAO.getWithPartialName( searchAssignmentField.getText()).getFirst().getIdAstronaut());
            if (! assignmentList.isEmpty()){
                ObservableList<Assignment> astronautObservableList = FXCollections.observableArrayList(assignmentList);
                assignmentTable.setItems(astronautObservableList);
            }else{
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND ASTRONAUT", "Couldn't find astronaut specified with name: " + searchAssignmentField.getText(), "Please try again with another text");
            }
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND ASTRONAUT", "Astronaut body with name: " + searchAssignmentField.getText() + " produced an exception", e.getMessage());
        }
    }
}