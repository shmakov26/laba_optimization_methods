package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;

import java.util.ArrayList;

/**
 * Класс для реализации симплекс-метода
 * Выполняет один шаг симплекс-метода: обмен базисной и небазисной переменной
 */
public class SimplexMethod {
    private ArrayList<ArrayList<Fraction>> simplexMatrix;
    private ArrayList<Integer> indexesOfBasisVariables;
    private ArrayList<Integer> indexesOfUnBasisVariables;
    private int[] supportElementIds;

    /**
     * Конструктор симплекс-метода
     * @param simplexMatrix симплекс-таблица
     * @param indexesOfBasisVariables индексы базисных переменных
     * @param indexesOfUnBasisVariables индексы небазисных переменных
     * @param supportElementIds координаты опорного элемента [строка, столбец]
     */
    public SimplexMethod(ArrayList<ArrayList<Fraction>> simplexMatrix,
                         ArrayList<Integer> indexesOfBasisVariables,
                         ArrayList<Integer> indexesOfUnBasisVariables,
                         int[] supportElementIds) {
        // Создаем копии для работы
        this.simplexMatrix = new ArrayList<>();
        for (ArrayList<Fraction> row : simplexMatrix) {
            this.simplexMatrix.add(new ArrayList<>(row));
        }
        this.indexesOfBasisVariables = new ArrayList<>(indexesOfBasisVariables);
        this.indexesOfUnBasisVariables = new ArrayList<>(indexesOfUnBasisVariables);
        this.supportElementIds = new int[]{supportElementIds[0], supportElementIds[1]};
    }

    /**
     * Выполняет один шаг симплекс-метода
     * @return преобразованная симплекс-таблица
     */
    public ArrayList<ArrayList<Fraction>> executeStep() {
        Fraction supportElement = simplexMatrix.get(supportElementIds[0]).get(supportElementIds[1]);

        // Смена местами базисной и небазисной переменной
        swapIndexes();

        // Деление строки на опорный элемент
        changeSupportElementLine(supportElement);

        // Изменение остальных строк (обновление столбца опорного элемента)
        changeOtherLines(supportElement);

        return simplexMatrix;
    }

    /**
     * Меняет местами базисную и небазисную переменную
     */
    private void swapIndexes() {
        int lostInd = indexesOfBasisVariables.get(supportElementIds[0]);
        indexesOfBasisVariables.set(supportElementIds[0], 
                                     indexesOfUnBasisVariables.get(supportElementIds[1]));
        indexesOfUnBasisVariables.set(supportElementIds[1], lostInd);
    }

    /**
     * Нормализует строку опорного элемента (делит на опорный элемент)
     * @param supportElement опорный элемент
     */
    private void changeSupportElementLine(Fraction supportElement) {
        ArrayList<Fraction> newLine = new ArrayList<>();
        for (int i = 0; i < simplexMatrix.get(0).size(); i++) {
            Fraction current = simplexMatrix.get(supportElementIds[0]).get(i);
            Fraction newElement;
            if (i != supportElementIds[1]) {
                // Если элемент не опорный, делим на опорный элемент
                newElement = current.divide(supportElement);
            } else {
                // Если элемент опорный, делаем его равным 1/опорный элемент
                newElement = Fraction.ONE.divide(supportElement);
            }
            newLine.add(newElement);
        }
        simplexMatrix.set(supportElementIds[0], newLine);
    }

    /**
     * Обновляет столбец опорного элемента в остальных строках
     * @param supportElement опорный элемент
     */
    private void changeOtherLines(Fraction supportElement) {
        for (int i = 0; i < simplexMatrix.size(); i++) {
            if (i != supportElementIds[0]) {
                ArrayList<Fraction> newLine = new ArrayList<>();
                for (int j = 0; j < simplexMatrix.get(0).size(); j++) {
                    Fraction current = simplexMatrix.get(i).get(j);
                    Fraction newElement;
                    if (j == supportElementIds[1]) {
                        // Элемент в столбце опорного элемента
                        newElement = Fraction.fromInt(-1).multiply(current.divide(supportElement));
                    } else {
                        // Обычный элемент - вычитаем с коэффициентом
                        Fraction coef = simplexMatrix.get(i).get(supportElementIds[1]);
                        Fraction fromLineWithSE = simplexMatrix.get(supportElementIds[0]).get(j);
                        newElement = current.subtract(coef.multiply(fromLineWithSE));
                    }
                    newLine.add(newElement);
                }
                simplexMatrix.set(i, newLine);
            }
        }
    }

    /**
     * Получить индексы базисных переменных
     * @return индексы базисных переменных
     */
    public ArrayList<Integer> getIndexesOfBasisVariables() {
        return indexesOfBasisVariables;
    }

    /**
     * Получить индексы небазисных переменных
     * @return индексы небазисных переменных
     */
    public ArrayList<Integer> getIndexesOfUnBasisVariables() {
        return indexesOfUnBasisVariables;
    }
}

