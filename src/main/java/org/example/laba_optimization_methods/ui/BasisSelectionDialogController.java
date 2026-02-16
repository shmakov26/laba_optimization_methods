package org.example.laba_optimization_methods.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Контроллер для диалогового окна выбора базиса
 */
public class BasisSelectionDialogController {
    @FXML
    private FlowPane variablesFlowPane;
    
    @FXML
    private Button continueButton;
    
    private int numberOfVariables;
    private Set<Integer> selectedBasisVariables;
    private boolean result = false;
    
    /**
     * Инициализация контроллера
     */
    @FXML
    private void initialize() {
        selectedBasisVariables = new HashSet<>();
        
        // Обработчик кнопки "Продолжить"
        continueButton.setOnAction(e -> {
            result = true;
            Stage stage = (Stage) continueButton.getScene().getWindow();
            stage.close();
        });
    }
    
    /**
     * Устанавливает количество переменных и создает кнопки
     * @param numberOfVariables количество переменных
     */
    public void setNumberOfVariables(int numberOfVariables) {
        this.numberOfVariables = numberOfVariables;
        createVariableButtons();
    }
    
    /**
     * Создает кнопки для каждой переменной
     */
    private void createVariableButtons() {
        variablesFlowPane.getChildren().clear();
        
        for (int i = 0; i < numberOfVariables; i++) {
            final int variableIndex = i;
            Button varButton = new Button("x" + (i + 1));
            varButton.setPrefWidth(80);
            varButton.setPrefHeight(40);
            varButton.setStyle("-fx-background-color: #ffffff; -fx-border-color: #c7c7c7; -fx-border-width: 1px;");
            
            // Обработчик клика на кнопку переменной
            varButton.setOnAction(e -> toggleVariable(variableIndex, varButton));
            
            variablesFlowPane.getChildren().add(varButton);
        }
    }
    
    /**
     * Переключает состояние переменной (добавляет/убирает из базиса)
     * @param variableIndex индекс переменной
     * @param button кнопка переменной
     */
    private void toggleVariable(int variableIndex, Button button) {
        if (selectedBasisVariables.contains(variableIndex)) {
            // Убираем из базиса
            selectedBasisVariables.remove(variableIndex);
            button.setStyle("-fx-background-color: #ffffff; -fx-border-color: #c7c7c7; -fx-border-width: 1px;");
        } else {
            // Добавляем в базис
            selectedBasisVariables.add(variableIndex);
            button.setStyle("-fx-background-color: #90EE90; -fx-border-color: #2E7D32; -fx-border-width: 2px;");
        }
    }
    
    /**
     * Получить список выбранных базисных переменных
     * @return список индексов базисных переменных
     */
    public ArrayList<Integer> getSelectedBasisVariables() {
        return new ArrayList<>(selectedBasisVariables);
    }
    
    /**
     * Проверяет, был ли нажат результат (кнопка "Продолжить")
     * @return true если пользователь нажал "Продолжить"
     */
    public boolean isResult() {
        return result;
    }
    
    /**
     * Показывает диалоговое окно выбора базиса
     * @param numberOfVariables количество переменных
     * @return список выбранных базисных переменных (индексы), или null если диалог отменен
     */
    public static ArrayList<Integer> showDialog(int numberOfVariables) {
        try {
            FXMLLoader loader = new FXMLLoader(
                BasisSelectionDialogController.class.getResource(
                    "/org/example/laba_optimization_methods/basis-selection-view.fxml"
                )
            );
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Выбор базиса");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setResizable(false);
            
            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);
            
            BasisSelectionDialogController controller = loader.getController();
            controller.setNumberOfVariables(numberOfVariables);
            
            dialogStage.showAndWait();
            
            if (controller.isResult()) {
                return controller.getSelectedBasisVariables();
            } else {
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            ErrorDialog.showError("Ошибка", "Не удалось загрузить окно выбора базиса");
            return null;
        }
    }
}

