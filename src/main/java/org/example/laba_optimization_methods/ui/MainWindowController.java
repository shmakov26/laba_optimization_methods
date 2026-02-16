package org.example.laba_optimization_methods.ui;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.controlsfx.control.StatusBar;
import org.example.laba_optimization_methods.file_managment.JsonPars;
import org.example.laba_optimization_methods.method.Solver;
import org.example.laba_optimization_methods.types.Fraction;
import org.example.laba_optimization_methods.types.TaskLP;
import org.example.laba_optimization_methods.types.TypeOptimization;

import java.util.ArrayList;
import java.util.List;
/**
 * Контроллер главного окна приложения для решения задач линейного программирования.
 * Управляет интерфейсом пользователя, обработкой событий и координацией работы
 * между компонентами интерфейса и логикой решения задач.
 */
public class MainWindowController {
    private Stage stage;

    // UI элементы
    @FXML private MenuItem newItem, exampleItem, saveItem, exitItem;
    @FXML private MenuItem helpItem, aboutItem;
    @FXML private Button newProblemButton, loadProblemButton, saveProblemButton;
    @FXML private Button solveSimplexButton, solveGraphicalButton, stepBackwardButton, stepForwardButton, resetButton;
    @FXML private TextArea problemDisplayArea;
    @FXML private GridPane simplexTableGrid;
    @FXML private Label stepDescriptionLabel, objectiveValueLabel;
    @FXML private ComboBox<String> methodComboBox;
    @FXML private ComboBox<String> fractionTypeComboBox;
    @FXML private ComboBox<String> modeComboBox;
    @FXML private ComboBox<String> optimizationTypeComboBox;
    @FXML private Button solveButton;
    @FXML private StatusBar statusBar;

    // Логика
    private TaskLP task;
    private Solver solver;
    private Integer selectedPivotRow = null; // Выбранный пользователем опорный элемент (строка)
    private Integer selectedPivotCol = null; // Выбранный пользователем опорный элемент (столбец)
    private Solver.SimplexStep currentDisplayedStep = null; // Текущий отображаемый шаг для обработки кликов

    /**
     * Инициализирует контроллер после загрузки FXML.
     * Настраивает значения по умолчанию для ComboBox и устанавливает обработчики событий.
     */
    @FXML
    private void initialize() {
        // Инициализация ComboBox для метода решения
        ObservableList<String> methodOptions = FXCollections.observableArrayList(
            "Симплекс метод",
            "Метод искусственного базиса"
        );
        methodComboBox.setItems(methodOptions);
        methodComboBox.setValue("Симплекс метод");
        
        // Инициализация ComboBox для вида дробей
        ObservableList<String> fractionOptions = FXCollections.observableArrayList(
            "Обычные",
            "Десятичные"
        );
        fractionTypeComboBox.setItems(fractionOptions);
        fractionTypeComboBox.setValue("Обычные");
        
        // Инициализация ComboBox для режима решения
        ObservableList<String> modeOptions = FXCollections.observableArrayList(
            "Автоматический",
            "Пошаговый"
        );
        modeComboBox.setItems(modeOptions);
        modeComboBox.setValue("Автоматический");
        
        // Инициализация ComboBox для типа оптимизации
        ObservableList<String> optimizationOptions = FXCollections.observableArrayList(
            "MAXIMIZE",
            "MINIMIZE"
        );
        optimizationTypeComboBox.setItems(optimizationOptions);
        optimizationTypeComboBox.setValue("MINIMIZE");
        
        setupEvents();
        updateButtonsState();
        updateStatus("Приложение готово к работе");
    }

    /**
     * Устанавливает ссылку на главное окно приложения.
     * @param primaryStage главное окно приложения
     */
    public void setStage(Stage primaryStage) {
        this.stage = primaryStage;
    }

    /**
     * Настраивает обработчики событий для всех элементов интерфейса.
     * Связывает действия пользователя с соответствующими методами контроллера.
     */
    private void setupEvents() {
        newItem.setOnAction(e -> createNewProblem());
        exampleItem.setOnAction(e -> loadProblem());
        saveItem.setOnAction(e -> saveProblem());
        exitItem.setOnAction(e -> System.exit(0));

        newProblemButton.setOnAction(e -> createNewProblem());
        loadProblemButton.setOnAction(e -> loadProblem());
        saveProblemButton.setOnAction(e -> saveProblem());

        solveSimplexButton.setOnAction(e -> {
            // Пока без функционала - для переключения между окнами
        });
        solveGraphicalButton.setOnAction(e -> {
            // Пока без функционала - для переключения между окнами
        });

        solveButton.setOnAction(e -> solveWithSimplex());

        stepBackwardButton.setOnAction(e -> stepBackward());
        stepForwardButton.setOnAction(e -> stepForward());
        resetButton.setOnAction(e -> resetSolution());

        modeComboBox.setOnAction(e -> updateButtonsState());
        
        // Обновляем отображение при изменении формата чисел
        fractionTypeComboBox.setOnAction(e -> {
            if (solver != null) {
                // Проверяем, есть ли завершенное решение
                Solver.SolutionResult result = solver.getSolution();
                if (result != null) {
                    // Если решение завершено, обновляем финальное решение
                    displaySolution();
                } else if (solver.getCurrentStep() != null) {
                    // Если есть текущий шаг, обновляем его отображение
                    displayCurrentStep();
                }
            }
        });
        
        // Обновляем отображение задачи при изменении типа оптимизации
        optimizationTypeComboBox.setOnAction(e -> {
            if (task != null) {
                // Обновляем тип оптимизации в задаче
                String selectedType = optimizationTypeComboBox.getValue();
                if (selectedType != null) {
                    if (selectedType.equals("MAXIMIZE")) {
                        task.setType(TypeOptimization.MAXIMIZE);
                    } else {
                        task.setType(TypeOptimization.MINIMIZE);
                    }
                    // Обновляем отображение задачи
                    displayProblem();
                    // Сбрасываем решение, так как тип оптимизации изменился
                    solver = null;
                    clearSolutionDisplay();
                    updateButtonsState();
                }
            }
        });
        
        helpItem.setOnAction(e -> showHelp());
        aboutItem.setOnAction(e -> showAbout());
    }

    /**
     * Обновляет состояние кнопок интерфейса в зависимости от текущего состояния задачи.
     * Активирует или деактивирует кнопки в зависимости от наличия задачи и режима решения.
     */
    private void updateButtonsState() {
        boolean hasProblem = task != null;

        solveSimplexButton.setDisable(!hasProblem);
        solveGraphicalButton.setDisable(!hasProblem);
        saveProblemButton.setDisable(!hasProblem);
        solveButton.setDisable(!hasProblem);

        boolean isStep = modeComboBox.getValue() != null && 
                        modeComboBox.getValue().equals("Пошаговый") && 
                        solver != null;

        stepBackwardButton.setDisable(!isStep);
        stepForwardButton.setDisable(!isStep);
        resetButton.setDisable(solver == null);
    }

    /**
     * Обновляет текст в строке состояния.
     * @param msg сообщение для отображения в статус-баре
     */
    private void updateStatus(String msg) {
        statusBar.setText(msg);
    }

    /**
     * Отображает текущую задачу в текстовой области.
     * Если задача отсутствует, выводит сообщение "Нет задачи".
     */
    private void displayProblem() {
        if (task == null) {
            problemDisplayArea.setText("Нет задачи");
        } else {
            problemDisplayArea.setText(task.toString());
        }
    }

    /**
     * Создает новую задачу через диалоговое окно ввода.
     * После создания задачи обновляет интерфейс и сбрасывает предыдущее решение.
     */
    private void createNewProblem() {
        TaskLP newTask = TaskInputDialog.showDialog();
        if (newTask != null && newTask.validate()) {
            task = newTask;
            // Обновляем тип оптимизации в ComboBox в соответствии с задачей
            if (task.getType() == TypeOptimization.MAXIMIZE) {
                optimizationTypeComboBox.setValue("MAXIMIZE");
            } else {
                optimizationTypeComboBox.setValue("MINIMIZE");
            }
            solver = null; // Сбрасываем предыдущее решение
            displayProblem();
            clearSolutionDisplay();
            updateButtonsState();
            updateStatus("Новая задача создана");
        }
    }

//    private void loadExampleProblem() {
//        task = ExampleProblemDialog.showDialog();
//        displayProblem();
//        updateButtonsState();
//        updateStatus("Пример задачи загружен");
//    }

    /**
     * Загружает задачу из JSON файла.
     * Валидирует загруженную задачу и обновляет интерфейс при успешной загрузке.
     */
    private void loadProblem() {
        TaskLP loadedTask = JsonPars.loadTaskLP(stage);
        if (loadedTask != null && loadedTask.validate()) {
            task = loadedTask;
            // Обновляем тип оптимизации в ComboBox в соответствии с загруженной задачей
            if (task.getType() == TypeOptimization.MAXIMIZE) {
                optimizationTypeComboBox.setValue("MAXIMIZE");
            } else {
                optimizationTypeComboBox.setValue("MINIMIZE");
            }
            solver = null; // Сбрасываем предыдущее решение
            displayProblem();
            clearSolutionDisplay();
            updateButtonsState();
            updateStatus("Задача загружена");
        } else if (loadedTask != null) {
            problemDisplayArea.setText("Ошибка валидации загруженной задачи");
            updateStatus("Ошибка: задача не прошла валидацию");
        } else {
            problemDisplayArea.setText("Нет задачи");
            updateStatus("Загрузка отменена");
        }
    }

    /**
     * Сохраняет текущую задачу в JSON файл.
     */
    private void saveProblem() {
        if (task != null) JsonPars.saveJson(task, stage);
        updateStatus("Задача сохранена");
    }

    /**
     * Сохраняет задачу с выбором имени файла.
     */
    private void saveProblemAs() { saveProblem(); }
    
    /**
     * Решает задачу симплекс-методом или методом искусственного базиса.
     * Поддерживает автоматический и пошаговый режимы решения.
     */
    private void solveWithSimplex() {
        if (task == null) {
            updateStatus("Сначала создайте или загрузите задачу");
            return;
        }
        
        try {
            // Обновляем тип оптимизации задачи из ComboBox перед решением
            String selectedType = optimizationTypeComboBox.getValue();
            if (selectedType != null) {
                if (selectedType.equals("MAXIMIZE")) {
                    task.setType(TypeOptimization.MAXIMIZE);
                } else {
                    task.setType(TypeOptimization.MINIMIZE);
                }
            }
            
            boolean useArtBasis = methodComboBox.getValue() != null && 
                                 methodComboBox.getValue().equals("Метод искусственного базиса");
            boolean useFrac = fractionTypeComboBox.getValue() != null && 
                             fractionTypeComboBox.getValue().equals("Обычные");
            
            // Если выбран симплекс-метод (не искусственный базис), показываем окно выбора базиса
            ArrayList<Integer> selectedBasis = null;
            if (!useArtBasis) {
                int numberOfVariables = task.getTargetFunction().size();
                selectedBasis = BasisSelectionDialogController.showDialog(numberOfVariables);
                
                // Если пользователь закрыл окно без нажатия "Продолжить", отменяем решение
                if (selectedBasis == null) {
                    updateStatus("Выбор базиса отменен");
                    return;
                }
                // Если selectedBasis пустой (пользователь нажал "Продолжить" без выбора),
                // то передаем null, чтобы использовать логику по умолчанию
                if (selectedBasis.isEmpty()) {
                    selectedBasis = null;
                }
            }
            
            solver = new Solver(task, useArtBasis, useFrac);
            
            // Если был выбран базис, передаем его в solver
            if (selectedBasis != null && !selectedBasis.isEmpty()) {
                solver.setInitialBasis(selectedBasis);
            }
            
            String mode = modeComboBox.getValue();
            if (mode != null && mode.equals("Автоматический")) {
                // Автоматический режим
                solver.solve();
                displaySolution();
                // Проверяем, не является ли задача неограниченной
                List<Solver.SimplexStep> steps = solver.getSteps();
                if (steps != null && !steps.isEmpty()) {
                    String description = steps.get(steps.size() - 1).description();
                    if (description != null && (description.contains("неограничен") || description.contains("неограниченна"))) {
                        updateStatus("Функция неограниченна снизу");
                    } else {
                        updateStatus("Решение завершено");
                    }
                } else {
                    updateStatus("Решение завершено");
                }
            } else {
                // Пошаговый режим
                solver.initialize();
                displayCurrentStep();
                updateStatus("Готов к пошаговому решению. Используйте кнопку 'Вперед →' для выполнения шагов");
            }
            
            updateButtonsState();
        } catch (Exception e) {
            // Проверяем, является ли ошибка связанной с невозможным базисом
            if (e.getMessage() != null && e.getMessage().contains("Невозможный базис")) {
                ErrorDialog.showError("Ошибка", "Невозможный базис");
                updateStatus("Ошибка: Невозможный базис");
            } else {
                showError("Ошибка: " + e.getMessage());
                updateStatus("Ошибка при решении: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }

    /**
     * Решает задачу графическим методом (пока не реализовано).
     */
    private void solveWithGraphical() { 
        updateStatus("Графический метод пока не реализован");
    }
    
    /**
     * Устанавливает метод искусственного базиса и запускает решение.
     */
    private void solveWithArtificialBasis() {
        methodComboBox.setValue("Метод искусственного базиса");
        solveWithSimplex();
    }

    /**
     * Переходит к предыдущему шагу решения в пошаговом режиме.
     * Обновляет отображение таблицы и статус-бар.
     */
    private void stepBackward() { 
        if (solver != null && solver.previousStep()) {
            displayCurrentStep();
            // Обновляем статус бар
            List<Solver.SimplexStep> steps = solver.getSteps();
            if (steps != null && !steps.isEmpty()) {
                int currentIndex = steps.indexOf(solver.getCurrentStep());
                if (currentIndex >= 0) {
                    updateStatus("Шаг " + (currentIndex + 1) + " из " + steps.size());
                } else {
                    updateStatus("Шаг назад выполнен");
                }
            }
        }
    }
    
    /**
     * Выполняет следующий шаг решения в пошаговом режиме.
     * Поддерживает выбор опорного элемента пользователем.
     */
    private void stepForward() { 
        if (solver != null) {
            // Получаем текущий шаг для проверки, нужен ли опорный элемент
            Solver.SimplexStep currentStep = solver.getCurrentStep();
            
            // Если текущий шаг имеет опорный элемент, передаём выбранный (или рекомендуемый по умолчанию)
            int[] pivotToUse = null;
            if (currentStep != null && currentStep.hasPivot()) {
                if (selectedPivotRow != null && selectedPivotCol != null) {
                    // Используем выбранный пользователем опорный элемент
                    pivotToUse = new int[]{selectedPivotRow, selectedPivotCol};
                } else {
                    // Используем рекомендуемый опорный элемент
                    pivotToUse = new int[]{currentStep.pivotRow(), currentStep.pivotCol()};
                }
            }
            
            if (solver.nextStep(pivotToUse)) {
                displayCurrentStep();
                updateStatus("Шаг " + (solver.getSteps().size()) + " выполнен");
            } else {
                // Решение завершено
                displaySolution();
                // Проверяем, не является ли задача неограниченной
                List<Solver.SimplexStep> steps = solver.getSteps();
                if (steps != null && !steps.isEmpty()) {
                    String description = steps.get(steps.size() - 1).description();
                    if (description != null && (description.contains("неограничен") || description.contains("неограниченна"))) {
                        updateStatus("Функция неограниченна снизу");
                    } else {
                        updateStatus("Решение завершено");
                    }
                } else {
                    updateStatus("Решение завершено");
                }
            }
        }
    }
    
    /**
     * Сбрасывает текущее решение и очищает отображение.
     */
    private void resetSolution() {
        solver = null;
        selectedPivotRow = null;
        selectedPivotCol = null;
        currentDisplayedStep = null;
        clearSolutionDisplay();
        updateButtonsState();
        updateStatus("Решение сброшено");
    }

    /**
     * Отображает финальное решение задачи.
     * Показывает оптимальное значение целевой функции и точку решения.
     */
    private void displaySolution() {
        if (solver == null) return;
        
        // Сбрасываем выбранный опорный элемент при отображении финального решения
        selectedPivotRow = null;
        selectedPivotCol = null;
        currentDisplayedStep = null;
        
        // Получаем последний шаг для проверки типа завершения
        List<Solver.SimplexStep> steps = solver.getSteps();
        if (steps != null && !steps.isEmpty()) {
            Solver.SimplexStep finalStep = steps.get(steps.size() - 1);
            String description = finalStep.description();
            
            // Проверяем, является ли задача неограниченной
            if (description.contains("неограничен") || description.contains("неограниченна")) {
                displaySimplexTable(finalStep);
                stepDescriptionLabel.setText("ФУНКЦИЯ НЕОГРАНИЧЕННА СНИЗУ");
                objectiveValueLabel.setText(""); // Не выводим решение для неограниченной задачи
                return;
            }
            
            Solver.SolutionResult result = solver.getSolution();
            if (result != null) {
                displaySimplexTable(finalStep);
                stepDescriptionLabel.setText("ФИНАЛЬНАЯ СИМПЛЕКС-ТАБЛИЦА");
                
                // Отображаем значение функции и точку решения
                Fraction objectiveValue = result.objectiveValue();
                ArrayList<Fraction> solution = result.solution();
                
                // Выбираем формат в зависимости от состояния ComboBox
                boolean useFrac = fractionTypeComboBox.getValue() != null && 
                                 fractionTypeComboBox.getValue().equals("Обычные");
                String objectiveValueString = useFrac 
                    ? objectiveValue.toString() 
                    : objectiveValue.toDecimalString();
                
                // Формируем строку точки решения x*(x1, x2, x3...)
                StringBuilder pointString = new StringBuilder("x*(");
                for (int i = 0; i < solution.size(); i++) {
                    String valueString = useFrac 
                        ? solution.get(i).toString() 
                        : solution.get(i).toDecimalString();
                    pointString.append(valueString);
                    if (i < solution.size() - 1) {
                        pointString.append(", ");
                    }
                }
                pointString.append(")");
                
                objectiveValueLabel.setText("F(x) = " + objectiveValueString + "  |  " + pointString.toString());
            } else {
                showError("Решение не найдено");
            }
        } else {
            showError("Решение не найдено");
        }
    }
    
    /**
     * Отображает текущий шаг решения в пошаговом режиме.
     */
    private void displayCurrentStep() {
        if (solver == null) return;
        
        Solver.SimplexStep step = solver.getCurrentStep();
        if (step != null) {
            currentDisplayedStep = step;
            // Сбрасываем выбранный опорный элемент при отображении нового шага
            // Если шаг имеет рекомендуемый опорный элемент, используем его по умолчанию
            if (step.hasPivot()) {
                selectedPivotRow = step.pivotRow();
                selectedPivotCol = step.pivotCol();
            } else {
                selectedPivotRow = null;
                selectedPivotCol = null;
            }
            displaySimplexTable(step);
            stepDescriptionLabel.setText(step.description());
            objectiveValueLabel.setText(""); // Очищаем значение функции для промежуточных шагов
        }
    }
    
    /**
     * Отображает симплекс-таблицу для заданного шага решения.
     * Подсвечивает опорные элементы и позволяет выбирать их в пошаговом режиме.
     * @param step шаг решения для отображения
     */
    private void displaySimplexTable(Solver.SimplexStep step) {
        ArrayList<ArrayList<Fraction>> matrix = step.matrix();
        ArrayList<Integer> basisVars = step.basisVars();
        ArrayList<Integer> unBasisVars = step.unBasisVars();
        
        if (matrix == null || matrix.isEmpty()) {
            showError("Таблица пуста");
            return;
        }
        
        // Очищаем GridPane
        simplexTableGrid.getChildren().clear();
        simplexTableGrid.getColumnConstraints().clear();
        simplexTableGrid.getRowConstraints().clear();
        
        int rows = matrix.size();
        int cols = matrix.get(0).size();
        int bs = basisVars.size();
        int unbs = unBasisVars.size();
        
        // Получаем информацию об опорном элементе
        int pivotRow = step.pivotRow();
        int pivotCol = step.pivotCol();
        ArrayList<int[]> possiblePivots = step.possiblePivots();
        
        // Настройка GridPane
        simplexTableGrid.setHgap(1);
        simplexTableGrid.setVgap(1);
        simplexTableGrid.setPadding(new Insets(5));
        
        // Создаем стили для ячеек
        String cellStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #ffffff;";
        String headerStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #e6e6e6; -fx-font-weight: bold;";
        String basisHeaderStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #e6e6e6; -fx-font-weight: bold;";
        String pivotStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #90EE90; -fx-font-weight: bold;"; // Яркий зелёный для опорного элемента
        String possiblePivotStyle = "-fx-border-color: #c7c7c7; -fx-padding: 8; -fx-alignment: center; -fx-background-color: #C8E6C9;"; // Тусклый зелёный для возможных опорных элементов
        
        // Левая верхняя ячейка (пустая или с меткой "Базис")
        Label emptyLabel = new Label();
        emptyLabel.setStyle(basisHeaderStyle);
        emptyLabel.setMinWidth(80);
        emptyLabel.setPrefWidth(80);
        GridPane.setConstraints(emptyLabel, 0, 0);
        simplexTableGrid.getChildren().add(emptyLabel);
        
        // Заголовки столбцов (небазисные переменные) - СВЕРХУ
        for (int j = 0; j < unbs; j++) {
            int varIndex = unBasisVars.get(j);
            Label headerLabel = new Label("x" + (varIndex + 1));
            headerLabel.setStyle(headerStyle);
            headerLabel.setMinWidth(100);
            headerLabel.setPrefWidth(100);
            GridPane.setConstraints(headerLabel, j + 1, 0);
            simplexTableGrid.getChildren().add(headerLabel);
        }
        
        // Заголовок столбца b
        Label bHeaderLabel = new Label("b");
        bHeaderLabel.setStyle(headerStyle);
        bHeaderLabel.setMinWidth(100);
        bHeaderLabel.setPrefWidth(100);
        GridPane.setConstraints(bHeaderLabel, unbs + 1, 0);
        simplexTableGrid.getChildren().add(bHeaderLabel);
        
        // Заполняем строки таблицы
        for (int i = 0; i < rows; i++) {
            int rowIndex = i + 1; // +1 потому что первая строка - заголовки
            
            // Заголовок строки (базисная переменная) - СЛЕВА
            Label basisLabel;
            if (i < bs) {
                int varIndex = basisVars.get(i);
                basisLabel = new Label("x" + (varIndex + 1));
            } else {
                // Последняя строка - оценочная строка
                basisLabel = new Label();
            }
            basisLabel.setStyle(basisHeaderStyle);
            basisLabel.setMinWidth(80);
            basisLabel.setPrefWidth(80);
            GridPane.setConstraints(basisLabel, 0, rowIndex);
            simplexTableGrid.getChildren().add(basisLabel);
            
            // Данные из матрицы
            for (int j = 0; j < cols; j++) {
                Fraction value = matrix.get(i).get(j);
                // Выбираем формат в зависимости от состояния ComboBox
                boolean useFrac = fractionTypeComboBox.getValue() != null && 
                                 fractionTypeComboBox.getValue().equals("Обычные");
                String valueString = useFrac 
                    ? value.toString() 
                    : value.toDecimalString();
                Label cellLabel = new Label(valueString);
                
                // Определяем, является ли ячейка возможным опорным элементом
                boolean isPivot = (pivotRow == i && pivotCol == j);
                boolean isPossiblePivot = false;
                if (!isPivot && possiblePivots != null) {
                    for (int[] possiblePivot : possiblePivots) {
                        if (possiblePivot[0] == i && possiblePivot[1] == j) {
                            isPossiblePivot = true;
                            break;
                        }
                    }
                }
                // Проверяем, является ли ячейка выбранным опорным элементом
                boolean isSelectedPivot = (selectedPivotRow != null && selectedPivotCol != null && 
                                          selectedPivotRow == i && selectedPivotCol == j);
                
                // Определяем стиль ячейки
                if (isSelectedPivot || (isPivot && selectedPivotRow == null)) {
                    // Выбранный опорный элемент или рекомендуемый (если ничего не выбрано) - яркий зелёный
                    cellLabel.setStyle(pivotStyle);
                } else if (isPossiblePivot || isPivot) {
                    // Возможный опорный элемент - тусклый зелёный
                    cellLabel.setStyle(possiblePivotStyle);
                } else {
                    cellLabel.setStyle(cellStyle);
                }
                
                // Добавляем обработчик клика только для возможных опорных элементов в пошаговом режиме
                String mode = modeComboBox.getValue();
                boolean isStepByStep = mode != null && mode.equals("Пошаговый");
                if (isStepByStep && step.hasPivot() && 
                    (isPossiblePivot || isPivot) && i < bs) { // Только для строк базисных переменных (не оценочная строка)
                    cellLabel.setStyle(cellLabel.getStyle() + " -fx-cursor: hand;");
                    final int rowIndexForClick = i;
                    final int colIndexForClick = j;
                    cellLabel.setOnMouseClicked(e -> {
                        // Сохраняем выбранный опорный элемент
                        selectedPivotRow = rowIndexForClick;
                        selectedPivotCol = colIndexForClick;
                        // Перерисовываем таблицу с новым выбранным элементом
                        if (currentDisplayedStep != null) {
                            displaySimplexTable(currentDisplayedStep);
                        }
                    });
                }
                
                cellLabel.setMinWidth(100);
                cellLabel.setPrefWidth(100);
                GridPane.setConstraints(cellLabel, j + 1, rowIndex);
                simplexTableGrid.getChildren().add(cellLabel);
            }
        }
    }
    
    /**
     * Очищает область отображения решения.
     */
    private void clearSolutionDisplay() {
        simplexTableGrid.getChildren().clear();
        simplexTableGrid.getColumnConstraints().clear();
        simplexTableGrid.getRowConstraints().clear();
        stepDescriptionLabel.setText("");
        objectiveValueLabel.setText("");
    }
    
    /**
     * Отображает сообщение об ошибке в области решения.
     * @param message текст сообщения об ошибке
     */
    private void showError(String message) {
        stepDescriptionLabel.setText("ОШИБКА");
        objectiveValueLabel.setText(message);
        simplexTableGrid.getChildren().clear();
        simplexTableGrid.getColumnConstraints().clear();
        simplexTableGrid.getRowConstraints().clear();
    }

    /**
     * Показывает диалоговое окно со справкой по использованию программы.
     */
    @FXML
    private void showHelp() { 
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Справка");
        alert.setHeaderText("Инструкция по использованию");
        alert.setContentText(
            "1. Создайте новую задачу или загрузите из файла.\n" +
            "При желании созданную задачу можно сохранить\n" +
            "2. Выберите метод решения: симплекс-метод или метод искусственного базиса.\n" +
            "При выборе симплекс-метода есть возможность задать базис в ручную\n" +
            "3. Выберите вид дробей: Обычные и Десятичные\n" +
            "4. Выберите режим: Автоматический или Пошаговый\n" +
            "5. Выберете тип оптимизации: MINIMIZE или MAXIMIZE\n" +
            "6. Нажмите кнопку решения\n" +
            "7. В пошаговом режиме используйте кнопки 'Вперед' и 'Назад' для навигации"
        );

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setMinWidth(600);
        alert.showAndWait();
    }

    /**
     * Показывает диалоговое окно с информацией о программе.
     */
    @FXML
    private void showAbout() {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("О программе");
        a.setHeaderText("Калькулятор для решения задач линейного программирования");
        a.setContentText("Разработано студентом группы ИТ-32БО Шмаковым Егором");
        a.showAndWait();
    }
}
