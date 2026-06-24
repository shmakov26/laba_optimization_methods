package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;
import org.example.laba_optimization_methods.types.TaskLP;
import org.example.laba_optimization_methods.types.TypeOptimization;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для решения задач линейного программирования
 */
public class Solver {
    private final TaskLP task;
    private final boolean useArtificialBasis;
    private final MethodCoordinator coordinator;
    
    private ArrayList<ArrayList<Fraction>> currentSimplexMatrix;
    private ArrayList<Integer> currentBasisVars;
    private ArrayList<Integer> currentUnBasisVars;
    private int maxOriginalVarsIndex;
    private boolean isArtBasisPhase;
    private ArrayList<Fraction> originalFunction;
    private ArrayList<Integer> initialBasis; // Выбранный пользователем начальный базис
    
    private List<SimplexStep> steps;
    private SimplexStep currentStep;
    private int currentStepIndex;
    
    /**
     * Конструктор решателя
     * @param task задача линейного программирования
     * @param useArtificialBasis использовать метод искусственного базиса
     * @param useFractions использовать обыкновенные дроби
     */
    public Solver(TaskLP task, boolean useArtificialBasis, boolean useFractions) {
        this.task = task;
        this.useArtificialBasis = useArtificialBasis;
        this.coordinator = new MethodCoordinator();
        this.steps = new ArrayList<>();
        this.currentStepIndex = -1;
    }
    
    /**
     * Устанавливает начальный базис, выбранный пользователем
     * @param basis список индексов базисных переменных
     */
    public void setInitialBasis(ArrayList<Integer> basis) {
        this.initialBasis = basis;
    }
    
    /**
     * Инициализирует решение задачи
     * Создает начальную симплекс-таблицу
     */
    public void initialize() {
        // Преобразуем данные задачи в нужный формат
        ArrayList<Fraction> functionCoef = new ArrayList<>(task.getTargetFunction());
        ArrayList<ArrayList<Fraction>> limitationsCoef = new ArrayList<>();
        ArrayList<Fraction> answersConst = new ArrayList<>();
        
        for (List<Fraction> constraint : task.getMatrixConstraints()) {
            ArrayList<Fraction> row = new ArrayList<>();
            for (int i = 0; i < constraint.size() - 1; i++) {
                row.add(constraint.get(i));
            }
            limitationsCoef.add(row);
            answersConst.add(constraint.getLast());
        }
        
        // Если задача на максимум, меняем знаки целевой функции
        // Но не меняем тип задачи в исходном объекте, так как он может использоваться в UI
        if (task.getType() == TypeOptimization.MAXIMIZE) {
            for (int i = 0; i < functionCoef.size(); i++) {
                functionCoef.set(i, functionCoef.get(i).multiply(Fraction.fromInt(-1)));
            }
        }
        
        originalFunction = new ArrayList<>(functionCoef);
        
        if (useArtificialBasis) {
            // Используем метод искусственного базиса
            ArtificialBasisMethod.ArtificialBasisResult result = 
                coordinator.createArtificialBasisTable(functionCoef, limitationsCoef, answersConst);
            
            currentBasisVars = result.indexesOfBasisVariables();
            currentUnBasisVars = result.indexesOfUnBasisVariables();
            maxOriginalVarsIndex = result.maxOriginalVarsIndex();
            isArtBasisPhase = true;
            
            // Создаем симплекс-матрицу
            SimplexTableBase tableBase = new SimplexTableBase(
                result.koefFuncton(), result.koefLimits(), result.koefAns()
            );
            currentSimplexMatrix = new ArrayList<>();
            tableBase.fillSimplexMatrixFromLimitationCoef(
                currentSimplexMatrix, currentBasisVars, currentUnBasisVars
            );
        } else {
            // Используем обычный симплекс-метод
            int countVariables = functionCoef.size();
            int countLimits = limitationsCoef.size();
            ArrayList<Boolean> basisValues = new ArrayList<>();

            // Инициализируем все переменные как небазисные
            for (int i = 0; i < countVariables; i++) {
                basisValues.add(false);
            }

            // Если пользователь выбрал базис, используем его
            if (initialBasis != null && !initialBasis.isEmpty()) {
                // Используем выбранный пользователем базис
                for (Integer basisIndex : initialBasis) {
                    if (basisIndex >= 0 && basisIndex < countVariables) {
                        basisValues.set(basisIndex, true);
                    }
                }
            } else {
                // Если базис не выбран, используем метод Гаусса без указания базиса
                // (GaussMethod сам определит базис или выбросит исключение)
                // Для простоты используем последние countLimits переменных как потенциально базисные
                int basisCount = 0;
                for (int i = Math.max(0, countVariables - countLimits); i < countVariables && basisCount < countLimits; i++) {
                    basisValues.set(i, true);
                    basisCount++;
                }
            }

            // Пытаемся создать симплекс-таблицу с выбранным базисом
            try {
                MethodCoordinator.SimplexMethodResult result = 
                    coordinator.createSimplexTable(functionCoef, limitationsCoef, answersConst, basisValues);
                
                currentBasisVars = result.indexesOfBasisVariables();
                currentUnBasisVars = result.indexesOfUnBasisVariables();
                maxOriginalVarsIndex = countVariables - 1;
                isArtBasisPhase = false;
                
                // Создаем симплекс-матрицу
                currentSimplexMatrix = new ArrayList<>();
                result.tableBase().fillSimplexMatrixFromLimitationCoef(
                    currentSimplexMatrix, currentBasisVars, currentUnBasisVars
                );
            } catch (Exception e) {
                // Если базис был выбран пользователем и не удалось создать таблицу,
                // выбрасываем исключение с сообщением "Невозможный базис"
                if (initialBasis != null && !initialBasis.isEmpty()) {
                    throw new RuntimeException("Невозможный базис", e);
                }

                // Если базис не был выбран пользователем, переключаемся на метод искусственного базиса
                ArtificialBasisMethod.ArtificialBasisResult result =
                    coordinator.createArtificialBasisTable(functionCoef, limitationsCoef, answersConst);

                currentBasisVars = result.indexesOfBasisVariables();
                currentUnBasisVars = result.indexesOfUnBasisVariables();
                maxOriginalVarsIndex = result.maxOriginalVarsIndex();
                isArtBasisPhase = true;

                // Создаем симплекс-матрицу
                SimplexTableBase tableBase = new SimplexTableBase(
                    result.koefFuncton(), result.koefLimits(), result.koefAns()
                );
                currentSimplexMatrix = new ArrayList<>();
                tableBase.fillSimplexMatrixFromLimitationCoef(
                    currentSimplexMatrix, currentBasisVars, currentUnBasisVars
                );
            }
        }
        
        // Сохраняем начальный шаг
        saveStep("Начальная симплекс-таблица");
    }

    /**
     * Выполняет один шаг решения
     * @return true если решение продолжается, false если достигнуто оптимальное решение или нет решения
     */
    public boolean executeStep() {
        if (currentSimplexMatrix == null) {
            initialize();
        }
        
        int bs = currentBasisVars.size();
        int unbs = currentUnBasisVars.size();
        
        // Проверяем, можно ли перейти от искусственного базиса к обычному симплекс-методу
        if (isArtBasisPhase && ArtificialBasisMethod.canTransitionToSimplex(currentSimplexMatrix, unbs)) {
            // Переходим к обычному симплекс-методу
            isArtBasisPhase = false;

            //реализовать холостой шаг
            
            // Восстанавливаем оригинальную целевую функцию
            // Удаляем последнюю строку (оценочную строку искусственного базиса)
            if (!currentSimplexMatrix.isEmpty()) {
                currentSimplexMatrix.removeLast();
            }
            
            // Создаем новую оценочную строку с оригинальной функцией
            ArrayList<Fraction> newEvaluationRow = new ArrayList<>();
            for (int i : currentUnBasisVars) {
                if (i < originalFunction.size()) {
                    newEvaluationRow.add(originalFunction.get(i));
                } else {
                    newEvaluationRow.add(Fraction.ZERO);
                }
            }
            newEvaluationRow.add(Fraction.ZERO);
            
            // Пересчитываем оценочную строку с учетом базисных переменных
            for (int i = 0; i < bs; i++) {
                int basisVarIndex = currentBasisVars.get(i);
                if (basisVarIndex < originalFunction.size()) {
                    Fraction coefFromFunction = originalFunction.get(basisVarIndex);
                    // Обновляем значение в столбце b
                    if (unbs < newEvaluationRow.size() && i < currentSimplexMatrix.size() && 
                        unbs < currentSimplexMatrix.get(i).size()) {
                        newEvaluationRow.set(unbs, newEvaluationRow.get(unbs).add(
                            Fraction.fromInt(-1).multiply(currentSimplexMatrix.get(i).get(unbs).multiply(coefFromFunction))
                        ));
                    }
                    // Обновляем коэффициенты для небазисных переменных
                    for (int j = 0; j < unbs && j < currentSimplexMatrix.get(i).size(); j++) {
                        newEvaluationRow.set(j, newEvaluationRow.get(j).add(
                            Fraction.fromInt(-1).multiply(currentSimplexMatrix.get(i).get(j).multiply(coefFromFunction))
                        ));
                    }
                }
            }
            currentSimplexMatrix.add(newEvaluationRow);
            
            saveStep("Переход к обычному симплекс-методу");
            return true;
        }
        
        // Находим разрешающий столбец (минимальный отрицательный элемент в оценочной строке)
        int pivotCol = -1;
        Fraction minValue = Fraction.ZERO;
        int lastRow = currentSimplexMatrix.size() - 1;
        
        for (int j = 0; j < unbs; j++) {
            Fraction value = currentSimplexMatrix.get(lastRow).get(j);
            if (value.compareTo(minValue) < 0) {
                minValue = value;
                pivotCol = j;
            }
        }
        
        // Если нет отрицательных элементов, решение оптимально
        if (pivotCol == -1) {
            saveStep("Достигнуто оптимальное решение");
            return false;
        }
        
        // Находим разрешающую строку (минимальное отношение b_i / a_ij)
        int pivotRow = -1;
        Fraction minRatio = Fraction.fromInt(Integer.MAX_VALUE);
        
        // Проверяем, все ли элементы в столбце pivotCol <= 0
        boolean allNonPositive = true;
        for (int i = 0; i < bs; i++) {
            Fraction aij = currentSimplexMatrix.get(i).get(pivotCol);
            if (aij.isPositive()) {
                allNonPositive = false;
                Fraction bi = currentSimplexMatrix.get(i).get(unbs);
                Fraction ratio = bi.divide(aij);
                if (ratio.compareTo(minRatio) < 0 && ratio.compareTo(Fraction.ZERO) >= 0) {
                    minRatio = ratio;
                    pivotRow = i;
                }
            }
        }
        
        // Если все элементы в столбце <= 0, задача неограничена снизу
        if (allNonPositive) {
            saveStep("Функция неограниченна снизу", pivotRow, pivotCol);
            return false;
        }
        
        // Если нет разрешающей строки (хотя есть положительные элементы), задача неограничена
        if (pivotRow == -1) {
            saveStep("Задача неограничена (нет решения)");
            return false;
        }
        
        // Сохраняем шаг с информацией об опорном элементе ПЕРЕД выполнением шага
        saveStep("Шаг симплекс-метода: опорный элемент [" + (pivotRow + 1) + ", " + (pivotCol + 1) + "]",
                 pivotRow, pivotCol);
        
        // Выполняем шаг симплекс-метода с рекомендуемым опорным элементом (автоматический режим)
        return performSimplexStep(pivotRow, pivotCol);
    }
    
    /**
     * Решает задачу полностью (автоматический режим)
     */
    public void solve() {
        initialize();
        int maxIterations = 1000; // Защита от бесконечного цикла
        int iteration = 0;
        
        while (executeStep() && iteration < maxIterations) {
            iteration++;
        }
        
        if (iteration >= maxIterations) {
            saveStep("Превышено максимальное количество итераций");
        }
    }
    
    /**
     * Сохраняет текущий шаг решения
     */
    private void saveStep(String description) {
        saveStep(description, -1, -1);
    }
    
    /**
     * Сохраняет текущий шаг решения с информацией об опорном элементе
     */
    private void saveStep(String description, int pivotRow, int pivotCol) {
        // Определяем возможные опорные элементы
        ArrayList<int[]> possiblePivots = new ArrayList<>();
        int bs = currentBasisVars.size();
        int unbs = currentUnBasisVars.size();
        
        // Проверяем, есть ли оценочная строка (последняя строка матрицы)
        if (currentSimplexMatrix.size() > bs) {
            int lastRow = currentSimplexMatrix.size() - 1; // Оценочная строка
            
            // Проходим по всем столбцам небазисных переменных (не столбец b)
            for (int j = 0; j < unbs; j++) {
                if (j < currentSimplexMatrix.get(lastRow).size()) {
                    // Проверяем, отрицательна ли оценка замещения в этом столбце
                    Fraction evaluationValue = currentSimplexMatrix.get(lastRow).get(j);
                    if (evaluationValue.compareTo(Fraction.ZERO) < 0) {
                        // Это возможный опорный столбец, ищем все положительные элементы в этом столбце
                        for (int i = 0; i < bs; i++) {
                            if (i < currentSimplexMatrix.size() && j < currentSimplexMatrix.get(i).size()) {
                                Fraction value = currentSimplexMatrix.get(i).get(j);
                                // Добавляем только если элемент положительный и это не сам опорный элемент
                                if (value.compareTo(Fraction.ZERO) > 0 && !(i == pivotRow && j == pivotCol)) {
                                    possiblePivots.add(new int[]{i, j});
                                }
                            }
                        }
                    }
                }
            }
        }
        
        SimplexStep step = new SimplexStep(
            description,
            copyMatrix(currentSimplexMatrix),
            new ArrayList<>(currentBasisVars),
            new ArrayList<>(currentUnBasisVars),
            pivotRow,
            pivotCol,
            possiblePivots
        );
        steps.add(step);
        currentStepIndex = steps.size() - 1;
        currentStep = step;
    }
    
    /**
     * Копирует матрицу
     */
    private ArrayList<ArrayList<Fraction>> copyMatrix(ArrayList<ArrayList<Fraction>> matrix) {
        ArrayList<ArrayList<Fraction>> copy = new ArrayList<>();
        for (ArrayList<Fraction> row : matrix) {
            copy.add(new ArrayList<>(row));
        }
        return copy;
    }
    
    /**
     * Получить текущий шаг
     */
    public SimplexStep getCurrentStep() {
        return currentStep;
    }
    
    /**
     * Получить все шаги
     */
    public List<SimplexStep> getSteps() {
        return steps;
    }
    
    /**
     * Перейти к следующему шагу (для пошагового режима)
     * Если есть сохраненные шаги вперед - переходит к ним
     * Иначе выполняет новый шаг решения
     * @param selectedPivot выбранный пользователем опорный элемент [строка, столбец] или null для рекомендуемого
     */
    public boolean nextStep(int[] selectedPivot) {
        if (currentStepIndex < steps.size() - 1) {
            // Есть сохраненные шаги вперед - просто переходим к ним
            currentStepIndex++;
            currentStep = steps.get(currentStepIndex);
            return true;
        } else {
            // Выполняем новый шаг решения
            // Если есть текущий шаг с опорным элементом, который ещё не выполнен
            if (currentStep != null && currentStep.hasPivot() && currentStepIndex == steps.size() - 1) {
                // Используем выбранный опорный элемент (или рекомендуемый, если не выбран)
                int pivotRow = selectedPivot != null ? selectedPivot[0] : currentStep.pivotRow();
                int pivotCol = selectedPivot != null ? selectedPivot[1] : currentStep.pivotCol();
                
                // Выполняем шаг с выбранным опорным элементом
                if (performSimplexStep(pivotRow, pivotCol)) {
                    // После выполнения шага готовим следующий шаг (но не выполняем его)
                    return prepareNextStep();
                } else {
                    // Решение завершено
                    return false;
                }
            } else {
                // Выполняем обычный шаг (подготавливаем следующий)
                return prepareNextStep();
            }
        }
    }
    
    /**
     * Подготавливает следующий шаг (находит опорный элемент и сохраняет шаг, но не выполняет его)
     * @return true если можно продолжить, false если решение завершено
     */
    private boolean prepareNextStep() {
        if (currentSimplexMatrix == null) {
            initialize();
            return true;
        }
        
        int bs = currentBasisVars.size();
        int unbs = currentUnBasisVars.size();
        
        // Проверяем, можно ли перейти от искусственного базиса к обычному симплекс-методу
        if (isArtBasisPhase && ArtificialBasisMethod.canTransitionToSimplex(currentSimplexMatrix, unbs)) {
            // Переходим к обычному симплекс-методу (выполняем этот шаг сразу, так как здесь нет выбора опорного элемента)
            isArtBasisPhase = false;

            //реализовать холостой шаг
            
            // Восстанавливаем оригинальную целевую функцию
            if (!currentSimplexMatrix.isEmpty()) {
                currentSimplexMatrix.removeLast();
            }
            
            // Создаем новую оценочную строку
            ArrayList<Fraction> newEvaluationRow = new ArrayList<>();
            for (int i : currentUnBasisVars) {
                if (i < originalFunction.size()) {
                    newEvaluationRow.add(originalFunction.get(i));
                } else {
                    newEvaluationRow.add(Fraction.ZERO);
                }
            }
            newEvaluationRow.add(Fraction.ZERO);
            
            // Пересчитываем оценочную строку
            for (int i = 0; i < bs; i++) {
                int basisVarIndex = currentBasisVars.get(i);
                if (basisVarIndex < originalFunction.size()) {
                    Fraction coefFromFunction = originalFunction.get(basisVarIndex);
                    if (unbs < newEvaluationRow.size() && i < currentSimplexMatrix.size() && 
                        unbs < currentSimplexMatrix.get(i).size()) {
                        newEvaluationRow.set(unbs, newEvaluationRow.get(unbs).add(
                            Fraction.fromInt(-1).multiply(currentSimplexMatrix.get(i).get(unbs).multiply(coefFromFunction))
                        ));
                    }
                    for (int j = 0; j < unbs && j < currentSimplexMatrix.get(i).size(); j++) {
                        newEvaluationRow.set(j, newEvaluationRow.get(j).add(
                            Fraction.fromInt(-1).multiply(currentSimplexMatrix.get(i).get(j).multiply(coefFromFunction))
                        ));
                    }
                }
            }
            currentSimplexMatrix.add(newEvaluationRow);
            
            saveStep("Переход к обычному симплекс-методу");
            return true;
        }
        
        // Находим разрешающий столбец
        int pivotCol = -1;
        Fraction minValue = Fraction.ZERO;
        int lastRow = currentSimplexMatrix.size() - 1;
        
        for (int j = 0; j < unbs; j++) {
            Fraction value = currentSimplexMatrix.get(lastRow).get(j);
            if (value.compareTo(minValue) < 0) {
                minValue = value;
                pivotCol = j;
            }
        }
        
        // Если нет отрицательных элементов, решение оптимально
        if (pivotCol == -1) {
            saveStep("Достигнуто оптимальное решение");
            return false;
        }
        
        // Находим разрешающую строку (минимальное отношение)
        int pivotRow = -1;
        Fraction minRatio = Fraction.fromInt(Integer.MAX_VALUE);
        
        // Проверяем, все ли элементы в столбце pivotCol <= 0
        boolean allNonPositive = true;
        for (int i = 0; i < bs; i++) {
            Fraction aij = currentSimplexMatrix.get(i).get(pivotCol);
            if (aij.compareTo(Fraction.ZERO) > 0) {
                allNonPositive = false;
                Fraction bi = currentSimplexMatrix.get(i).get(unbs);
                Fraction ratio = bi.divide(aij);
                if (ratio.compareTo(minRatio) < 0 && ratio.compareTo(Fraction.ZERO) >= 0) {
                    minRatio = ratio;
                    pivotRow = i;
                }
            }
        }
        
        // Если все элементы в столбце <= 0, задача неограничена снизу
        if (allNonPositive) {
            saveStep("Функция неограниченна снизу", pivotRow, pivotCol);
            return false;
        }
        
        // Если нет разрешающей строки (хотя есть положительные элементы), задача неограничена
        if (pivotRow == -1) {
            saveStep("Задача неограничена (нет решения)");
            return false;
        }
        
        // Сохраняем шаг с информацией об опорном элементе (но не выполняем его)
        saveStep("Шаг симплекс-метода: опорный элемент [" + (pivotRow + 1) + ", " + (pivotCol + 1) + "]",
                 pivotRow, pivotCol);
        
        return true;
    }
    
    /**
     * Выполняет шаг симплекс-метода с указанным опорным элементом
     * @param pivotRow строка опорного элемента
     * @param pivotCol столбец опорного элемента
     * @return true если решение продолжается, false если завершено
     */
    private boolean performSimplexStep(int pivotRow, int pivotCol) {
        int unbs = currentUnBasisVars.size();
        
        // Выполняем шаг симплекс-метода
        int[] supportElementIds = new int[]{pivotRow, pivotCol};
        MethodCoordinator.SimplexStepResult stepResult = coordinator.executeSimplexStep(
            currentSimplexMatrix, currentBasisVars, currentUnBasisVars,
            supportElementIds, isArtBasisPhase, maxOriginalVarsIndex
        );
        
        currentSimplexMatrix = stepResult.simplexMatrix();
        currentBasisVars = stepResult.indexesOfBasisVariables();
        currentUnBasisVars = stepResult.indexesOfUnBasisVariables();
        unbs = stepResult.unbs();
        
        return true;
    }
    
    /**
     * Перейти к предыдущему шагу (для пошагового режима)
     */
    public boolean previousStep() {
        if (currentStepIndex > 0) {
            currentStepIndex--;
            currentStep = steps.get(currentStepIndex);
            return true;
        }
        return false;
    }
    
    /**
     * Получить решение задачи
     */
    public SolutionResult getSolution() {
        if (currentSimplexMatrix == null || currentSimplexMatrix.isEmpty()) {
            return null;
        }
        
        // Проверяем, не является ли задача неограниченной
        if (currentStep != null) {
            String description = currentStep.description();
            if (description != null && (description.contains("неограничен") || description.contains("неограниченна"))) {
                return null; // Не возвращаем решение для неограниченной задачи
            }
        }
        
        int bs = currentBasisVars.size();
        int unbs = currentUnBasisVars.size();
        int lastRow = currentSimplexMatrix.size() - 1;
        
        // Извлекаем значения переменных
        ArrayList<Fraction> solution = new ArrayList<>();
        for (int i = 0; i < task.getTargetFunction().size(); i++) {
            solution.add(Fraction.ZERO);
        }
        
        for (int i = 0; i < bs; i++) {
            int varIndex = currentBasisVars.get(i);
            if (varIndex < solution.size()) {
                solution.set(varIndex, currentSimplexMatrix.get(i).get(unbs));
            }
        }
        
        // Значение целевой функции
        Fraction objectiveValue = currentSimplexMatrix.get(lastRow).get(unbs);
        objectiveValue = objectiveValue.negate();

        return new SolutionResult(solution, objectiveValue);
    }

    /**
     * Класс для хранения шага решения
     */
    public record SimplexStep(String description, ArrayList<ArrayList<Fraction>> matrix, ArrayList<Integer> basisVars,
                              ArrayList<Integer> unBasisVars, int pivotRow, int pivotCol,
                              ArrayList<int[]> possiblePivots) {

    public boolean hasPivot() {
            return pivotRow >= 0 && pivotCol >= 0;
        }
    }

    /**
     * Класс для хранения результата решения
     */
    public record SolutionResult(ArrayList<Fraction> solution,
                                 Fraction objectiveValue) {
    }
}

