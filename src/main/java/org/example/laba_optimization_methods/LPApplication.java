package org.example.laba_optimization_methods;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.laba_optimization_methods.ui.MainWindowController;

import java.util.Objects;

public class LPApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(LPApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);

        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("styles.css")).toExternalForm());

        MainWindowController controller = loader.getController();
        controller.setStage(primaryStage);

        primaryStage.setTitle("Решение задач линейного программирования");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

