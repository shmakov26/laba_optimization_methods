package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Базовый класс для работы с симплекс-таблицами.
 * Содержит общие методы для создания и заполнения симплекс-таблиц.
 */
public class SimplexTableBase {
    protected ArrayList<Fraction> koefFuncton;
    protected ArrayList<ArrayList<Fraction>> koefLimits;
    protected ArrayList<Fraction> koefB;
    protected int countVariables; // количество переменных
    protected int countLimits; // количество ограничений

    /**
     * Конструктор базового класса.
     * @param functionCoef коэффициенты целевой функции
     * @param limitationsCoef коэффициенты ограничений
     * @param answersConst правые части ограничений
     */
    public SimplexTableBase(ArrayList<Fraction> functionCoef,
                           ArrayList<ArrayList<Fraction>> limitationsCoef,
                           ArrayList<Fraction> answersConst) {
        this.countVariables = limitationsCoef.get(0).size();
        this.countLimits = limitationsCoef.size();
        this.koefFuncton = functionCoef;
        this.koefLimits = limitationsCoef.stream()
                .map(ArrayList::new)
                .collect(Collectors.toCollection(ArrayList::new));
        this.koefB = new ArrayList<>(answersConst);
    }

    /**
     * Заполняет симплекс-матрицу из коэффициентов ограничений.
     * Создает упрощенную матрицу для симплекс-таблицы.
     * @param simplexMatrix симплекс-матрица для заполнения
     * @param indexesOfBasisVariables индексы базисных переменных
     * @param indexesOfUnBasisVariables индексы небазисных переменных
     */
    public void fillSimplexMatrixFromLimitationCoef(ArrayList<ArrayList<Fraction>> simplexMatrix,
                                                    ArrayList<Integer> indexesOfBasisVariables,
                                                    ArrayList<Integer> indexesOfUnBasisVariables) {
        int countBasisVariables = indexesOfBasisVariables.size();
        int countUnBasisVariables = indexesOfUnBasisVariables.size();

        // Упрощенная матрица для симплекс-таблицы без последней строки
        for (int i = 0; i < countLimits; i++) {
            ArrayList<Fraction> temp = new ArrayList<>();
            for (int j : indexesOfUnBasisVariables) {
                // Если элемент не базисный, записываем его коэффициент
                temp.add(koefLimits.get(i).get(j));
            }
            temp.add(koefB.get(i)); // Добавляем константу справа
            simplexMatrix.add(temp);
        }

        // Заполнение последней строки матрицы (оценочная строка)
        ArrayList<Fraction> temp = new ArrayList<>();
        // Добавляем коэффициенты из целевой функции для небазисных переменных
        for (int i : indexesOfUnBasisVariables) {
            temp.add(koefFuncton.get(i));
        }
        temp.add(Fraction.ZERO); // Константа справа

        // Прибавляем к этим коэффициентам вклад от базисных переменных
        for (int i = 0; i < countBasisVariables; i++) {
            Fraction coefFromFunction = koefFuncton.get(indexesOfBasisVariables.get(i));

            // Обновляем константу справа
            temp.set(countUnBasisVariables, temp.get(countUnBasisVariables).add(
                Fraction.fromInt(-1).multiply(simplexMatrix.get(i).get(countUnBasisVariables).multiply(coefFromFunction))
            ));

            // Обновляем коэффициенты для небазисных переменных
            for (int j = 0; j < countUnBasisVariables; j++) {
                temp.set(j, temp.get(j).add(
                    Fraction.fromInt(-1).multiply(simplexMatrix.get(i).get(j).multiply(coefFromFunction))
                ));
            }
        }
        simplexMatrix.add(temp);
    }

    /**
     * Получить коэффициенты целевой функции
     * @return коэффициенты целевой функции
     */
    public ArrayList<Fraction> getKoefFuncton() {
        return koefFuncton;
    }

    /**
     * Получить коэффициенты ограничений
     * @return коэффициенты ограничений
     */
    public ArrayList<ArrayList<Fraction>> getKoefLimits() {
        return koefLimits;
    }

    /**
     * Получить правые части ограничений
     * @return правые части ограничений
     */
    public ArrayList<Fraction> getKoefB() {
        return koefB;
    }

    /**
     * Получить количество переменных
     * @return количество переменных
     */
    public int getCountVariables() {
        return countVariables;
    }

    /**
     * Получить количество ограничений
     * @return количество ограничений
     */
    public int getCountLimits() {
        return countLimits;
    }
}

