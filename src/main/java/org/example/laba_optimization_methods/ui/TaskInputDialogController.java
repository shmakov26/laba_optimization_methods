package org.example.laba_optimization_methods.ui;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.laba_optimization_methods.types.TypeOptimization;

/**
 * Контроллер для диалога ввода задачи линейного программирования.
 * Управляет интерфейсом создания задачи и валидацией введенных данных.
 */
public class TaskInputDialogController {
    
    @FXML private ComboBox<TypeOptimization> optimizationComboBox;
    @FXML private Spinner<Integer> variablesSpinner;
    @FXML private Spinner<Integer> constraintsSpinner;
    @FXML private Button updateButton;
    @FXML private ScrollPane tableScrollPane;
    @FXML private GridPane tableGrid;
    
    private int numVariables;
    private int numConstraints;
    private TextField[][] constraintFields;
    private TextField[] objectiveFields;
    private TextField[] rhsFields;
    
    private TaskInputDialog parentDialog;
    
    /**
     * Инициализирует контроллер после загрузки FXML.
     * Настраивает значения по умолчанию для элементов интерфейса.
     */
    @FXML
    private void initialize() {
        // Инициализация ComboBox для типа оптимизации
        optimizationComboBox.getItems().addAll(
            TypeOptimization.MAXIMIZE,
            TypeOptimization.MINIMIZE
        );
        optimizationComboBox.setValue(TypeOptimization.MINIMIZE);
        
        // Spinner уже инициализированы в FXML, но можно обновить значения если нужно
        
        // Обработчик кнопки обновления
        updateButton.setOnAction(e -> updateConstraintFields());
    }
    
    /**
     * Устанавливает ссылку на родительский диалог.
     * @param dialog родительский диалог
     */
    public void setParentDialog(TaskInputDialog dialog) {
        this.parentDialog = dialog;
    }
    
    /**
     * Обновляет поля для ввода ограничений на основе выбранных параметров.
     * Создает таблицу для ввода коэффициентов целевой функции и ограничений.
     */
    @FXML
    private void updateConstraintFields() {
        numVariables = variablesSpinner.getValue();
        numConstraints = constraintsSpinner.getValue();
        
        // Очищаем таблицу
        tableGrid.getChildren().clear();
        tableGrid.setHgap(1);
        tableGrid.setVgap(1);
        tableGrid.setPadding(new Insets(5));
        
        // Инициализируем массивы полей
        objectiveFields = new TextField[numVariables];
        constraintFields = new TextField[numConstraints][numVariables];
        rhsFields = new TextField[numConstraints];
        
        // Создаем стили для ячеек
        String cellStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #ffffff;";
        String headerStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #e6e6e6; -fx-font-weight: bold;";
        String basisHeaderStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #e6e6e6; -fx-font-weight: bold;";
        
        // Первая строка - заголовки переменных
        Label emptyHeader = new Label();
        emptyHeader.setMinWidth(80);
        emptyHeader.setPrefWidth(80);
        emptyHeader.setStyle(basisHeaderStyle);
        tableGrid.add(emptyHeader, 0, 0);
        
        for (int j = 0; j < numVariables; j++) {
            Label varHeader = new Label("x" + (j + 1));
            varHeader.setMinWidth(100);
            varHeader.setPrefWidth(100);
            varHeader.setStyle(headerStyle);
            tableGrid.add(varHeader, j + 1, 0);
        }
        
        // Заголовок столбца b
        Label bHeader = new Label("b");
        bHeader.setMinWidth(100);
        bHeader.setPrefWidth(100);
        bHeader.setStyle(headerStyle);
        tableGrid.add(bHeader, numVariables + 1, 0);
        
        // Вторая строка - целевая функция
        Label fLabel = new Label("F");
        fLabel.setMinWidth(80);
        fLabel.setPrefWidth(80);
        fLabel.setStyle(basisHeaderStyle);
        tableGrid.add(fLabel, 0, 1);
        
        for (int j = 0; j < numVariables; j++) {
            TextField field = new TextField();
            field.setPromptText("0");
            field.setMinWidth(100);
            field.setPrefWidth(100);
            field.setStyle(cellStyle);
            objectiveFields[j] = field;
            tableGrid.add(field, j + 1, 1);
        }
        
        // Пустая ячейка для столбца b в строке целевой функции
        Label emptyB = new Label();
        emptyB.setMinWidth(100);
        emptyB.setPrefWidth(100);
        emptyB.setStyle(cellStyle);
        tableGrid.add(emptyB, numVariables + 1, 1);
        
        // Следующие строки - ограничения
        for (int i = 0; i < numConstraints; i++) {
            int rowIndex = i + 2; // +2 потому что первая строка - заголовки, вторая - целевая функция
            
            Label constraintLabel = new Label("Огр. " + (i + 1));
            constraintLabel.setMinWidth(80);
            constraintLabel.setPrefWidth(80);
            constraintLabel.setStyle(basisHeaderStyle);
            tableGrid.add(constraintLabel, 0, rowIndex);
            
            for (int j = 0; j < numVariables; j++) {
                TextField field = new TextField();
                field.setPromptText("0");
                field.setMinWidth(100);
                field.setPrefWidth(100);
                field.setStyle(cellStyle);
                constraintFields[i][j] = field;
                tableGrid.add(field, j + 1, rowIndex);
            }
            
            // Поле для правой части (столбец b)
            TextField rhsField = new TextField();
            rhsField.setPromptText("0");
            rhsField.setMinWidth(100);
            rhsField.setPrefWidth(100);
            rhsField.setStyle(cellStyle);
            rhsFields[i] = rhsField;
            tableGrid.add(rhsField, numVariables + 1, rowIndex);
        }
    }
    
    /**
     * Получает выбранный тип оптимизации.
     * @return тип оптимизации
     */
    public TypeOptimization getOptimizationType() {
        return optimizationComboBox.getValue();
    }
    
    /**
     * Получает количество переменных.
     * @return количество переменных
     */
    public int getNumVariables() {
        return numVariables;
    }
    
    /**
     * Получает количество ограничений.
     * @return количество ограничений
     */
    public int getNumConstraints() {
        return numConstraints;
    }
    
    /**
     * Получает массив полей для коэффициентов целевой функции.
     * @return массив текстовых полей
     */
    public TextField[] getObjectiveFields() {
        return objectiveFields;
    }
    
    /**
     * Получает двумерный массив полей для коэффициентов ограничений.
     * @return двумерный массив текстовых полей
     */
    public TextField[][] getConstraintFields() {
        return constraintFields;
    }
    
    /**
     * Получает массив полей для правых частей ограничений.
     * @return массив текстовых полей
     */
    public TextField[] getRhsFields() {
        return rhsFields;
    }
}

