

module CMSC22Project {
    requires javafx.controls;
    // maybe FXML
    requires javafx.fxml;
    requires transitive javafx.graphics; // make Stage accessible
    // packages visible outside the module
    exports hospital;
    exports ui;
    exports utils;
    // needed only if we load FXML files whose controllers are in ui
    opens ui to javafx.fxml;
}
