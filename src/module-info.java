module CMSC22Project {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
	requires javafx.base;
    exports hospital;
    exports ui;
    exports utils;
    opens ui to javafx.fxml;
    
}
