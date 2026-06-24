module org.example.laba_optimization_methods {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires com.fasterxml.jackson.databind;
    requires javafx.graphics;
    opens org.example.laba_optimization_methods to javafx.fxml;
    exports org.example.laba_optimization_methods;
    exports org.example.laba_optimization_methods.method;
    opens org.example.laba_optimization_methods.method to javafx.fxml;
    exports org.example.laba_optimization_methods.ui;
    opens org.example.laba_optimization_methods.ui to javafx.fxml;
    exports org.example.laba_optimization_methods.types;
    opens org.example.laba_optimization_methods.types to javafx.fxml, com.fasterxml.jackson.databind;
    exports org.example.laba_optimization_methods.file_managment;
    opens org.example.laba_optimization_methods.file_managment to javafx.fxml;
}