package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormProject;
import es.angeldam.celestialmanager.model.DAO.ProjectDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.CelestialBody;
import es.angeldam.celestialmanager.model.entity.Project;
import es.angeldam.celestialmanager.model.entity.enums.Office;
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

public class SecondaryControllerProject {


    public TableView<Project> projectTable;
    public TableColumn<Project, String> pObjectiveCol;
    public TableColumn<Project, Office> pOfficeCol;
    public TableColumn<Project, CelestialBody> pCelestialBodyCol;
    public Button searchButton;
    public TextField searchProjectField;
    public Button updateProjectButton;
    public Button removeProjectButton;
    public Button saveProjectButton;
    public RadioButton objectiveRadio;
    public RadioButton officeRadio;
    public RadioButton celestialBodyRadio;
    public ToggleGroup filter;
    ProjectDAO projectDAO = new ProjectDAO();

    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureProjectTable(loadProjects());
        configListeners();
    }

    public void configureProjectTable(List<Project> projects) {
        if( projects == null || projects.isEmpty() || projects.getFirst() == null ){
            projectTable.setPlaceholder(new Label("There isn't projects to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There aren't projects to show");
        }else {
            pObjectiveCol.setCellValueFactory(new PropertyValueFactory<>("objective"));
            pOfficeCol.setCellValueFactory(new PropertyValueFactory<>("office"));
            pCelestialBodyCol.setCellValueFactory(new PropertyValueFactory<>("celestialBody"));

            ObservableList<Project> projectObservableList = FXCollections.observableArrayList(projects);

            projectTable.setItems(projectObservableList);

            updateProjectButton.disableProperty().bind(projectTable.getSelectionModel().selectedItemProperty().isNull());
            removeProjectButton.disableProperty().bind(projectTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the projects to Java from the database
     * @return the list of projects that are stored in the database
     */
    public List<Project> loadProjects() {
        List<Project> projectList = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR,"ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve project data.");
        } else {
            try {
                projectList = projectDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR,"ERROR LOADING PROJECTS", "There was an error loading projects", e.getMessage());
            }
        }
        return projectList;
    }

    @FXML private void configListeners(){
        addListener(objectiveRadio, searchProjectField, searchButton);
        addListener(officeRadio, searchProjectField, searchButton);
        addListener(celestialBodyRadio, searchProjectField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormProject(Project project) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("formProject-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormProject controller = fxmlLoader.getController();
            controller.initialize(project);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(project == null ? "New project" : "Update project");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Project form couldn't be loaded: "+ e.getMessage());
        }
    }

    public void saveProject(ActionEvent actionEvent) {
        openFormProject(null);
        configureProjectTable(loadProjects());
    }

    public void updateProject(ActionEvent actionEvent) {
        Project project = projectTable.getSelectionModel().getSelectedItem();
        if (project == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an project selected", "You must select an project");
            return;
        }
        openFormProject(project);
        configureProjectTable(loadProjects());
        projectTable.getSelectionModel().select(project);
    }

    public void removeProject(ActionEvent actionEvent) {
        Project project = projectTable.getSelectionModel().getSelectedItem();
        if (project == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't an project selected", "You must select an project");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on project", "Are you sure you want to remove: " + project.getIdProject() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                if ( projectDAO.remove(project) ){
                    projectTable.getItems().remove(project);
                    projectTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The project couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchProjects(ActionEvent actionEvent) {
        try {
            List<Project> projectList = getListWithFilter();

            if ( projectList.isEmpty()){
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND PROJECTS", "Couldn't find project specified with name: " + searchProjectField.getText(), "Please try again with another text");

            }else{
                ObservableList<Project> projectObservableList = FXCollections.observableArrayList(projectList);
                projectTable.setItems(projectObservableList);
            }
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND PROJECTS", "Project body with name: " + searchProjectField.getText() + " produced an exception", e.getMessage());
        }
    }

    private List<Project> getListWithFilter() throws SQLException {
        List<Project> projectList = new ArrayList<>();
        if (filter.getSelectedToggle() == null ) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        }else if (filter.getSelectedToggle() == celestialBodyRadio){
            projectList = projectDAO.getCelestialBodyNameLike(searchProjectField.getText());

        } else if (filter.getSelectedToggle() == objectiveRadio){
            projectList = projectDAO.getObjectiveLike(searchProjectField.getText());

        } else if (filter.getSelectedToggle() == officeRadio){
            projectList = projectDAO.getByOffice(searchProjectField.getText());
        }
        return projectList;
    }
}
