module es.angeldam.celestialmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.xml.bind;
    requires java.sql;
    requires mysql.connector.j;

    opens es.angeldam.celestialmanager.model.connection to java.xml.bind;
    exports es.angeldam.celestialmanager.model.connection;

    opens es.angeldam.celestialmanager.model.entity to java.xml.bind;
    exports es.angeldam.celestialmanager.model.entity;

    opens es.angeldam.celestialmanager to javafx.fxml;
    exports es.angeldam.celestialmanager;

    exports es.angeldam.celestialmanager.controllers;
    opens es.angeldam.celestialmanager.controllers to javafx.fxml;

    exports es.angeldam.celestialmanager.utils;
}