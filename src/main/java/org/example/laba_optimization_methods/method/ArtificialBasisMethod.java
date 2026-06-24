package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;

import java.util.ArrayList;

/**
 * Класс для реализации метода искусственного базиса.
 * Создает начальную симплекс-таблицу с искусственными переменными
 */
public class ArtificialBasisMethod {
    private ArrayList<ArrayList<Fraction>> koefLimits;
    private ArrayList<Fraction> koefAns;
    private int maxOriginalVarsIndex; // Максимальный индекс оригинальных переменных

    /**
     * Конструктор метода искусственного базиса
     * @param functionCoef коэффициенты целевой функции
     * @param limitationsCoef коэффициенты ограничений
     * @param answersConst правые части ограничений
     */
    public ArtificialBasisMethod(ArrayList<Fraction> functionCoef,
                                 ArrayList<ArrayList<Fraction>> limitationsCoef,
                                 ArrayList<Fraction> answersConst) {
        this.koefLimits = new ArrayList<>();
        for (ArrayList<Fraction> row : limitationsCoef) {
            this.koefLimits.add(new ArrayList<>(row));
        }
        this.koefAns = new ArrayList<>(answersConst);
        this.maxOriginalVarsIndex = functionCoef.size() - 1;
    }

    /**
     * Создает начальную симплекс-таблицу методом искусственного базиса.
     * Добавляет искусственные переменные и формирует новую целевую функцию
     * @return результат создания таблицы: [коэффициенты функции, коэффициенты ограничений, 
     *         правые части, индексы базисных переменных, индексы небазисных переменных]
     */
    public ArtificialBasisResult createInitialTable() {
        int countLimits = koefLimits.size();
        int countVariables = koefLimits.getFirst().size();

        // Заполнение небазисных индексов (все исходные переменные)
        ArrayList<Integer> indexesOfUnBasisVariables = new ArrayList<>();
        for (int i = 0; i < countVariables; i++) {
            indexesOfUnBasisVariables.add(i);
        }
        int countUnBasisVariables = indexesOfUnBasisVariables.size();

        // Добавление дополнительных переменных (искусственных) + базисных переменных
        ArrayList<Integer> indexesOfBasisVariables = new ArrayList<>();
        for (int i = 0; i < countLimits; i++) {
            ArrayList<Fraction> artificialVars = new ArrayList<>();
            for (int j = 0; j < countLimits; j++) {
                if (i == j) {
                    artificialVars.add(Fraction.ONE); // Единичная матрица
                } else {
                    artificialVars.add(Fraction.ZERO);
                }
            }
            koefLimits.get(i).addAll(artificialVars);
            indexesOfBasisVariables.add(countUnBasisVariables + i);
        }
        int countBasisVariables = indexesOfBasisVariables.size();

        // Замена основной функции на сумму искусственных переменных
        ArrayList<Fraction> newFunction = new ArrayList<>();
        for (int i = 0; i < countBasisVariables + countUnBasisVariables; i++) {
            if (indexesOfBasisVariables.contains(i)) {
                newFunction.add(Fraction.ONE); // Коэффициент 1 для искусственных переменных
            } else {
                newFunction.add(Fraction.ZERO);
            }
        }

        return new ArtificialBasisResult(
            newFunction,
            koefLimits,
            koefAns,
            indexesOfBasisVariables,
            indexesOfUnBasisVariables,
            maxOriginalVarsIndex
        );
    }

    /**
     * Удаляет столбец искусственной переменной из симплекс-таблицы.
     * Используется после того, как искусственная переменная вышла из базиса
     * @param simplexMatrix симплекс-таблица
     * @param indexesOfUnBasisVariables индексы небазисных переменных
     * @param maxOriginalVarsIndex максимальный индекс оригинальных переменных
     * @return новое количество небазисных переменных
     */
    public static int removeArtificialColumn(ArrayList<ArrayList<Fraction>> simplexMatrix,
                                            ArrayList<Integer> indexesOfUnBasisVariables,
                                            int maxOriginalVarsIndex) {
        int countUnBasisVariables = indexesOfUnBasisVariables.size();
        int index = -1;

        // Ищем искусственную переменную (индекс > maxOriginalVarsIndex) в небазисных
        for (int i = 0; i < countUnBasisVariables; i++) {
            if (indexesOfUnBasisVariables.get(i) > maxOriginalVarsIndex) {
                index = i;
                countUnBasisVariables -= 1;
                break;
            }
        }

        // Удаляем столбец и индекс
        if (index != -1) {
            for (ArrayList<Fraction> row : simplexMatrix) {
                row.remove(index);
            }
            indexesOfUnBasisVariables.remove(index);
        }

        return countUnBasisVariables;
    }

    /**
     * Проверяет, можно ли перейти к симплекс-методу
     * (все оценки в последней строке для небазисных переменных должны быть равны нулю,
     * значение в столбце b должно быть равно нулю)
     * @param simplexMatrix симплекс-таблица
     * @param unbs количество небазисных переменных
     * @return true если можно перейти к симплекс-методу
     */
    public static boolean canTransitionToSimplex(ArrayList<ArrayList<Fraction>> simplexMatrix, int unbs) {
        int lastRow = simplexMatrix.size() - 1;
        ArrayList<Fraction> lastRowData = simplexMatrix.get(lastRow);
        
        // Проверяем, что значение в столбце b равно нулю
        if (lastRowData.size() <= unbs || !lastRowData.get(unbs).equals(Fraction.ZERO)) {
            return false;
        }
        
        // Проверяем, что все оценки для небазисных переменных равны нулю
        for (int j = 0; j < unbs; j++) {
            if (!lastRowData.get(j).equals(Fraction.ZERO)) {
                return false;
            }
        }
        
        return true;
    }

    /**
         * Класс-результат создания таблицы методом искусственного базиса
         */
        public record ArtificialBasisResult(ArrayList<Fraction> koefFuncton,
                                            ArrayList<ArrayList<Fraction>> koefLimits,
                                            ArrayList<Fraction> koefAns,
                                            ArrayList<Integer> indexesOfBasisVariables,
                                            ArrayList<Integer> indexesOfUnBasisVariables,
                                            int maxOriginalVarsIndex) {
    }
}
