module CMSC22Project {
    requires javafx.controls;
    requires javafx.fxml;
<<<<<<< HEAD
    requires javafx.graphics;
=======
    requires transitive javafx.graphics; // make Stage accessible
    // packages visible outside the module
>>>>>>> 5c447e269e13749b769e151c1473ba466683ceac
    exports hospital;
    exports ui;
    exports utils;
    opens ui to javafx.fxml;
}
