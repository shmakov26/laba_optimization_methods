package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;

import java.util.ArrayList;

/**
 * Класс для координации работы различных методов решения задач линейного программирования.
 * Управляет переходами между методом искусственного базиса и симплекс-методом
 */
public class MethodCoordinator {

    /**
     * Конструктор координатора методов
     */
    public MethodCoordinator() {
    }

    /**
     * Создает начальную симплекс-таблицу методом искусственного базиса
     * @param functionCoef коэффициенты целевой функции
     * @param limitationsCoef коэффициенты ограничений
     * @param answersConst правые части ограничений
     * @return результат создания таблицы
     */
    public ArtificialBasisMethod.ArtificialBasisResult createArtificialBasisTable(
            ArrayList<Fraction> functionCoef,
            ArrayList<ArrayList<Fraction>> limitationsCoef,
            ArrayList<Fraction> answersConst) {
        
        ArtificialBasisMethod artificialBasis = new ArtificialBasisMethod(
            functionCoef, limitationsCoef, answersConst
        );
        
        return artificialBasis.createInitialTable();
    }

    /**
     * Создает начальную симплекс-таблицу для симплекс-метода.
     * Использует метод Гаусса для приведения к базисному виду
     * @param functionCoef коэффициенты целевой функции
     * @param limitationsCoef коэффициенты ограничений
     * @param answersConst правые части ограничений
     * @param basisValues массив, указывающий какие переменные базисные
     * @return результат создания таблицы: [коэффициенты функции, коэффициенты ограничений,
     *         правые части, индексы базисных переменных, индексы небазисных переменных]
     */
    public SimplexMethodResult createSimplexTable(
            ArrayList<Fraction> functionCoef,
            ArrayList<ArrayList<Fraction>> limitationsCoef,
            ArrayList<Fraction> answersConst,
            ArrayList<Boolean> basisValues) {
        
        SimplexTableBase tableBase = new SimplexTableBase(
            functionCoef, limitationsCoef, answersConst
        );
        
        int n = tableBase.getCountVariables();
        int m = tableBase.getCountLimits();
        
        // Применяем метод Гаусса для приведения к базисному виду
        GaussMethod gaussMethod = new GaussMethod(
            tableBase.getKoefLimits(),
            tableBase.getKoefB(),
            basisValues,
            n,
            m
        );
        
        ArrayList<Integer> indexesOfBasisVariables = gaussMethod.execute();
        
        // Получаем преобразованные данные после Гаусса
        ArrayList<ArrayList<Fraction>> transformedLimits = gaussMethod.getKoefLimits();
        ArrayList<Fraction> transformedAns = gaussMethod.getKoefB();
        
        // Обновляем базовый класс с преобразованными данными
        SimplexTableBase transformedBase = new SimplexTableBase(
            functionCoef, transformedLimits, transformedAns
        );
        
        // Формируем список небазисных переменных
        ArrayList<Integer> indexesOfUnBasisVariables = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!basisValues.get(i)) {
                indexesOfUnBasisVariables.add(i);
            }
        }
        
        return new SimplexMethodResult(
            indexesOfBasisVariables,
            indexesOfUnBasisVariables,
            transformedBase
        );
    }

    /**
     * Выполняет один шаг симплекс-метода
     * @param simplexMatrix текущая симплекс-матрица
     * @param indexesOfBasisVariables индексы базисных переменных
     * @param indexesOfUnBasisVariables индексы небазисных переменных
     * @param supportElementIds координаты опорного элемента [строка, столбец]
     * @param isArtBasis используется ли метод искусственного базиса
     * @param maxOriginalVarsIndex максимальный индекс оригинальных переменных (для искусственного базиса)
     * @return результат выполнения шага
     */
    public SimplexStepResult executeSimplexStep(
            ArrayList<ArrayList<Fraction>> simplexMatrix,
            ArrayList<Integer> indexesOfBasisVariables,
            ArrayList<Integer> indexesOfUnBasisVariables,
            int[] supportElementIds,
            boolean isArtBasis,
            int maxOriginalVarsIndex) {
        
        SimplexMethod simplexMethod = new SimplexMethod(
            simplexMatrix,
            indexesOfBasisVariables,
            indexesOfUnBasisVariables,
            supportElementIds
        );
        
        ArrayList<ArrayList<Fraction>> newMatrix = simplexMethod.executeStep();
        ArrayList<Integer> newBasisVars = simplexMethod.getIndexesOfBasisVariables();
        ArrayList<Integer> newUnBasisVars = simplexMethod.getIndexesOfUnBasisVariables();
        
        int unbs = newUnBasisVars.size();
        
        // Если метод искусственного базиса, удаляем столбец искусственной переменной
        if (isArtBasis) {
            unbs = ArtificialBasisMethod.removeArtificialColumn(
                newMatrix, newUnBasisVars, maxOriginalVarsIndex
            );
        }
        
        return new SimplexStepResult(
            newMatrix,
            newBasisVars,
            newUnBasisVars,
            unbs
        );
    }

    /**
         * Класс-результат создания таблицы для симплекс-метода
         */
        public record SimplexMethodResult(ArrayList<Integer> indexesOfBasisVariables,
                                          ArrayList<Integer> indexesOfUnBasisVariables,
                                          SimplexTableBase tableBase) {
    }

    /**
         * Класс-результат выполнения шага симплекс-метода
         */
        public record SimplexStepResult(ArrayList<ArrayList<Fraction>> simplexMatrix,
                                        ArrayList<Integer> indexesOfBasisVariables,
                                        ArrayList<Integer> indexesOfUnBasisVariables,
                                        int unbs) {
    }
}
