package org.example.laba_optimization_methods.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.laba_optimization_methods.types.Fraction;
import org.example.laba_optimization_methods.types.TaskLP;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Диалог для создания новой задачи линейного программирования.
 * Позволяет пользователю:
 * - Выбрать тип оптимизации (максимизация/минимизация)
 * - Задать размерность задачи
 * - Ввести коэффициенты целевой функции
 * - Ввести матрицу ограничений
 */
public class TaskInputDialog extends Dialog<TaskLP> {

    private TaskInputDialogController controller;

    /**
     * Конструктор диалога.
     * Загружает FXML интерфейс и настраивает обработчики событий.
     */
    public TaskInputDialog() {
        setTitle("Создание новой задачи");
        setHeaderText("Введите параметры задачи");

        // Загрузка FXML
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/laba_optimization_methods/task-input-view.fxml"));
            VBox content = loader.load();
            controller = loader.getController();
            controller.setParentDialog(this);
            
            getDialogPane().setContent(content);
        } catch (IOException e) {
            e.printStackTrace();
            // Fallback на простое сообщение об ошибке
            getDialogPane().setContent(new Label("Ошибка загрузки интерфейса"));
        }

        // Настройка кнопок
        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(createButtonType, cancelButtonType);

        // Валидация
        Button createButton = (Button) getDialogPane().lookupButton(createButtonType);
        createButton.setOnAction(e -> {
            if (validateInput()) {
                setResult(createProblem());
            } else {
                e.consume();
            }
        });
    }



    /**
     * Валидирует введенные данные.
     * Проверяет корректность формата всех введенных чисел.
     * @return true если все данные корректны, false в противном случае
     */
    private boolean validateInput() {
        if (controller == null) {
            return false;
        }
        
        // Проверяем, что таблица была создана
        if (controller.getObjectiveFields() == null || controller.getConstraintFields() == null) {
            ErrorDialog.showError("Ошибка ввода", "Сначала нажмите 'Обновить поля'");
            return false;
        }
        
        try {
            int numVars = controller.getNumVariables();
            int numCons = controller.getNumConstraints();
            TextField[] objFields = controller.getObjectiveFields();
            TextField[][] constFields = controller.getConstraintFields();
            
            // Проверяем коэффициенты целевой функции
            for (int i = 0; i < numVars; i++) {
                String text = objFields[i].getText().trim();
                if (text.isEmpty()) {
                    text = "0";
                }
                new Fraction(text);
            }

            // Проверяем коэффициенты ограничений
            for (int i = 0; i < numCons; i++) {
                for (int j = 0; j < numVars; j++) {
                    String text = constFields[i][j].getText().trim();
                    if (text.isEmpty()) {
                        text = "0";
                    }
                    new Fraction(text);
                }
            }

            return true;
        } catch (NumberFormatException e) {
            ErrorDialog.showError("Ошибка ввода", "Неверный формат числа");
            return false;
        }
    }

    /**
     * Создает задачу из введенных данных.
     * @return объект TaskLP с данными задачи
     */
    private TaskLP createProblem() {
        if (controller == null) {
            return null;
        }
        
        int numVars = controller.getNumVariables();
        int numCons = controller.getNumConstraints();
        TextField[] objFields = controller.getObjectiveFields();
        TextField[][] constFields = controller.getConstraintFields();
        TextField[] rhsFields = controller.getRhsFields();
        
        // Создаем коэффициенты целевой функции
        List<Fraction> targetFunction = new ArrayList<>();
        for (int i = 0; i < numVars; i++) {
            String text = objFields[i].getText().trim();
            if (text.isEmpty()) {
                text = "0";
            }
            targetFunction.add(new Fraction(text));
        }

        // Создаем матрицу ограничений + правая часть
        List<List<Fraction>> constraintMatrix = new ArrayList<>();
        for (int i = 0; i < numCons; i++) {
            List<Fraction> row = new ArrayList<>();
            for (int j = 0; j <= numVars; j++) {
                String text;
                if (j != numVars){
                    text = constFields[i][j].getText().trim();
                } else {
                    text = rhsFields[i].getText().trim();
                }
                if (text.isEmpty()) {
                    text = "0";
                }
                row.add(new Fraction(text));
            }
            constraintMatrix.add(row);
        }

        return new TaskLP(
                targetFunction,
                controller.getOptimizationType(),
                constraintMatrix
        );
    }

    /**
     * Статический метод для создания и показа диалога
     */
    public static TaskLP showDialog() {
        TaskInputDialog dialog = new TaskInputDialog();
        return dialog.showAndWait().orElse(null);
    }
}


