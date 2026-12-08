package es.angeldam.celestialmanager.controllers.secondaries;

import es.angeldam.celestialmanager.CelestialManagerApplication;
import es.angeldam.celestialmanager.controllers.forms.FormCelestialBody;
import es.angeldam.celestialmanager.model.DAO.CelestialBodyDAO;
import es.angeldam.celestialmanager.model.connection.ConnectionBD;
import es.angeldam.celestialmanager.model.entity.CelestialBody;
import es.angeldam.celestialmanager.model.entity.TakeOff;
import es.angeldam.celestialmanager.model.entity.enums.Category;
import es.angeldam.celestialmanager.model.entity.enums.Orbit;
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

public class SecondaryControllerCelestialBody {

    @FXML
    public TableView<CelestialBody> celestialBodyTable;
    @FXML
    public TableColumn<CelestialBody, String> cBNameCol;
    @FXML
    public TableColumn<CelestialBody, Double> cBMassCol;
    @FXML
    public TableColumn<CelestialBody, Double> cBRadiusCol;
    @FXML
    public TableColumn<CelestialBody, Orbit> cBOrbitCol;
    @FXML
    public TableColumn<CelestialBody, Category> cBCategoryCol;

    @FXML
    public RadioButton nameRadio;
    @FXML
    public ToggleGroup filter;
    @FXML
    public RadioButton massRadio;
    @FXML
    public RadioButton radiusRadio;
    @FXML
    public RadioButton orbitRadio;
    @FXML
    public RadioButton categoryRadio;
    @FXML
    public Button searchButton;

    @FXML
    public TextField searchCelestialBodyField;
    @FXML
    public Button updateCelestialBodyButton;
    @FXML
    public Button removeCelestialBodyButton;
    @FXML
    public Button saveCelestialBodyButton;

    private final CelestialBodyDAO celestialBodyDAO = new CelestialBodyDAO();

    /**
     * Method that executes by default when the controller is called
     */
    @FXML
    public void initialize() {
        configureCelestialBodyTable(loadCelestialBodies());
        configListeners();
    }

    public void configureCelestialBodyTable(List<CelestialBody> celestialBodies) {
        if (celestialBodies == null || celestialBodies.isEmpty() || celestialBodies.getFirst() == null) {
            celestialBodyTable.setPlaceholder(new Label("There isn't celestial bodies to show"));
            Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "The astronomy database couldn't get any results", "There isn't celestial bodies to show");
        } else {
            cBNameCol.setCellValueFactory(new PropertyValueFactory<>("celestialBodyName"));
            cBMassCol.setCellValueFactory(new PropertyValueFactory<>("mass"));
            cBRadiusCol.setCellValueFactory(new PropertyValueFactory<>("radius"));
            cBCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
            cBOrbitCol.setCellValueFactory(new PropertyValueFactory<>("orbit"));

            ObservableList<CelestialBody> celestialBodyObservableList = FXCollections.observableArrayList(celestialBodies);

            celestialBodyTable.setItems(celestialBodyObservableList);

            updateCelestialBodyButton.disableProperty().bind(celestialBodyTable.getSelectionModel().selectedItemProperty().isNull());
            removeCelestialBodyButton.disableProperty().bind(celestialBodyTable.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /**
     * Method that load the celestial bodies to Java from the database
     *
     * @return the list of celestial bodies that are stored in the database
     */
    public List<CelestialBody> loadCelestialBodies() {
        List<CelestialBody> celestialBodies = null;
        if (ConnectionBD.getConnection() == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR CONNECTING DATABASE", "There was an error loading database", "The database couldn't connect and retrieve celestial bodies data.");
        } else {
            try {
                celestialBodies = celestialBodyDAO.getAll();
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "ERROR LOADING CELESTIAL BODIES", "There was an error loading celestial bodies", e.getMessage());
            }
        }
        return celestialBodies;
    }

    @FXML
    private void configListeners() {
        addListener(nameRadio, searchCelestialBodyField, searchButton);
        addListener(massRadio, searchCelestialBodyField, searchButton);
        addListener(radiusRadio, searchCelestialBodyField, searchButton);
        addListener(orbitRadio, searchCelestialBodyField, searchButton);
        addListener(categoryRadio, searchCelestialBodyField, searchButton);
    }

    private void addListener(RadioButton radioButton, TextField textField, Button button) {
        radioButton.pressedProperty().addListener(observable -> {
            textField.setDisable(false);
            button.setDisable(false);
        });
    }

    private void openFormCelestialBody(CelestialBody celestialBody) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CelestialManagerApplication.class.getResource("formCelestialBody-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            FormCelestialBody controller = fxmlLoader.getController();
            controller.initialize(celestialBody);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(celestialBody == null ? "New celestial body" : "Update celestial body");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR", "Error loading form", "Celestial body form couldn't be loaded: " + e.getMessage());
        }
    }

    public void saveCelestialBody(ActionEvent actionEvent) {
        openFormCelestialBody(null);
        configureCelestialBodyTable(loadCelestialBodies());
    }

    public void updateCelestialBody(ActionEvent actionEvent) {
        CelestialBody celestialBody = celestialBodyTable.getSelectionModel().getSelectedItem();
        if (celestialBody == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't a celestial body selected", "You must select a celestial body");
            return;
        }
        openFormCelestialBody(celestialBody);
        configureCelestialBodyTable(loadCelestialBodies());
        celestialBodyTable.getSelectionModel().select(celestialBody);
    }

    public void removeCelestialBody(ActionEvent actionEvent) {
        CelestialBody celestialBody = celestialBodyTable.getSelectionModel().getSelectedItem();
        if (celestialBody == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR SELECTION", "There isn't a celestial body selected", "You must select a celestial body");
            return;
        }
        Optional<ButtonType> answer = Utils.alert(Alert.AlertType.CONFIRMATION, "Confirm Delete", "Confirm Delete on celestial body", "Are you sure you want to remove: " + celestialBody.getCelestialBodyName() + "?");
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                if (celestialBodyDAO.remove(celestialBody)) {
                    celestialBodyTable.getItems().remove(celestialBody);
                    celestialBodyTable.getSelectionModel().clearSelection();
                }
            } catch (SQLException e) {
                Utils.alert(Alert.AlertType.ERROR, "DATABASE ERROR", "Error with database", "The celestial body couldn't be removed: " + e.getMessage());
            }
        }
    }

    public void searchCelestialBodies(ActionEvent actionEvent) {
        try {
            List<CelestialBody> celestialBodies = getListWithFilter();

            if (celestialBodies.isEmpty()) {
                Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND CELESTIAL BODY", "Couldn't find celestial body specified with name: " + searchCelestialBodyField.getText(), "Please try again with another text");

            } else {
                ObservableList<CelestialBody> celestialBodyObservableList = FXCollections.observableArrayList(celestialBodies);
                celestialBodyTable.setItems(celestialBodyObservableList);
            }
        } catch (Exception e) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR COULDN'T FIND CELESTIAL BODY", "Celestial body with name: " + searchCelestialBodyField.getText() + " produced an exception", e.getMessage());
        }
    }

    private List<CelestialBody> getListWithFilter() throws SQLException {
        List<CelestialBody> celestialBodyList = new ArrayList<>();
        if (filter.getSelectedToggle() == null) {
            Utils.alert(Alert.AlertType.ERROR, "ERROR, RADIO NOT SELECTED", "You have to select a radio: ", "Please try again selecting one");

        } else if (filter.getSelectedToggle() == nameRadio) {
            celestialBodyList = celestialBodyDAO.getWithPartialName(searchCelestialBodyField.getText());

        } else if (filter.getSelectedToggle() == massRadio) {
            celestialBodyList = celestialBodyDAO.getMassMoreThan(searchCelestialBodyField.getText());

        } else if (filter.getSelectedToggle() == radiusRadio) {
            celestialBodyList = celestialBodyDAO.getRadiusMoreThan(searchCelestialBodyField.getText());

        } else if (filter.getSelectedToggle() == categoryRadio) {
            celestialBodyList = celestialBodyDAO.getByCategory(searchCelestialBodyField.getText());

        } else if (filter.getSelectedToggle() == orbitRadio) {
            celestialBodyList = celestialBodyDAO.getByOrbit(searchCelestialBodyField.getText());
        }
        return celestialBodyList;
    }
}