module CMSC22Project {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    exports hospital;
    exports ui;
    exports utils;
    opens ui to javafx.fxml;
    
}
