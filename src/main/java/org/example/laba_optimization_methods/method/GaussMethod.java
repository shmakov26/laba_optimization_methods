package org.example.laba_optimization_methods.method;

import org.example.laba_optimization_methods.types.Fraction;

import java.util.ArrayList;

/**
 * Класс для реализации метода Гаусса
 * Приводит систему линейных уравнений к базисному виду
 */
public class GaussMethod {
    private ArrayList<ArrayList<Fraction>> koefLimits;
    private ArrayList<Fraction> koefB;
    private ArrayList<Boolean> basisValues;
    private int countVariables;// количество переменных
    private int countLimits; // количество ограничений

    /**
     * Конструктор метода Гаусса
     * @param koefLimits матрица коэффициентов ограничений
     * @param koefB вектор правых частей ограничений
     * @param basisValues массив, указывающий какие переменные базисные
     * @param countVariables количество переменных
     * @param countLimits количество ограничений
     */
    public GaussMethod(ArrayList<ArrayList<Fraction>> koefLimits,
                       ArrayList<Fraction> koefB,
                       ArrayList<Boolean> basisValues,
                       int countVariables,
                       int countLimits) {
        // Создаем копии для работы
        this.koefLimits = new ArrayList<>();
        for (ArrayList<Fraction> row : koefLimits) {
            this.koefLimits.add(new ArrayList<>(row));
        }
        this.koefB = new ArrayList<>(koefB);
        this.basisValues = basisValues;
        this.countVariables = countVariables;
        this.countLimits = countLimits;
    }

    /**
     * Выполняет метод Гаусса для приведения системы к базисному виду
     * @return список индексов базисных переменных
     */
    public ArrayList<Integer> execute() {
        ArrayList<Integer> indexesOfBasisVariables = new ArrayList<>();
        // Формируем список индексов базисных переменных
        for (int i = 0; i < countVariables; i++) {
            if (basisValues.get(i)) {
                indexesOfBasisVariables.add(i);
            }
        }
        System.out.println("Базисные переменные: " + indexesOfBasisVariables);
        
        // Проверяем, что количество базисных переменных равно количеству ограничений
        if (indexesOfBasisVariables.size() != countLimits) {
            throw new RuntimeException("Количество базисных переменных (" + indexesOfBasisVariables.size() + 
                                      ") не равно количеству ограничений (" + countLimits + ")");
        }

        koefLimits.forEach(System.out::println);
        System.out.println(koefB);

        // Прямой ход Гаусса
        for (int i = 0; i < countLimits; i++) {
            for (int j = 0; j < countVariables; j++) {
                if (j == indexesOfBasisVariables.get(i)) {
                    // Если элемент нулевой, меняем строки
                    if (koefLimits.get(i).get(j).equals(Fraction.ZERO)) {
                        int notZero;
                        try {
                            notZero = getNotZero(i, j);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        swapRows(i, notZero);
                    }

                    // Деление строки на базисный коэффициент
                    ArrayList<Fraction> temp = new ArrayList<>();
                    for (int k = 0; k < countVariables; k++) {
                        temp.add(koefLimits.get(i).get(k).divide(koefLimits.get(i).get(j)));
                    }
                    koefB.set(i, koefB.get(i).divide(koefLimits.get(i).get(j)));
                    koefLimits.set(i, temp);

                    // Вычитание текущей строки из всех строк ниже
                    subtractionTree(i, j, false);

                    // Вывод на консоль
                    System.out.println();
                    koefLimits.forEach(System.out::println);
                    System.out.println(koefB);

                    break;
                }
            }
        }

        // Обратный ход Гаусса
        System.out.println("Обратный ход");
        for (int i = countLimits - 1; i >= 0; i--) {
            for (int j = countVariables - 1; j >= 0; j--) {
                if (j == indexesOfBasisVariables.get(i)) {
                    // Вычитание текущей строки из всех строк выше
                    subtractionTree(i, j, true);

                    // Вывод на консоль
                    System.out.println();
                    koefLimits.forEach(System.out::println);
                    System.out.println(koefB);

                    break;
                }
            }
        }

        return indexesOfBasisVariables;
    }

    /**
     * Выполняет вычитание строк вверх или вниз
     * @param i индекс текущей строки
     * @param j индекс столбца базисной переменной
     * @param upElseDown true - вычитание вверх, false - вычитание вниз
     */
    private void subtractionTree(int i, int j, boolean upElseDown) {
        if (upElseDown) {
            // Вычитание текущей строки из всех строк выше
            for (int k = i - 1; k >= 0; k--) {
                subtraction(i, j, k);
            }
        } else {
            // Вычитание текущей строки из всех строк ниже
            for (int k = i + 1; k < countLimits; k++) {
                subtraction(i, j, k);
            }
        }
    }

    /**
     * Вычитает строку i из строки k с коэффициентом
     * @param i индекс строки, которую вычитаем
     * @param j индекс столбца базисной переменной
     * @param k индекс строки, из которой вычитаем
     */
    private void subtraction(int i, int j, int k) {
        Fraction coef = koefLimits.get(k).get(j).divide(koefLimits.get(i).get(j));
        ArrayList<Fraction> temp = new ArrayList<>();

        koefB.set(k, koefB.get(k).subtract(coef.multiply(koefB.get(i))));

        for (int l = 0; l < countVariables; l++) {
            temp.add(koefLimits.get(k).get(l).subtract(coef.multiply(koefLimits.get(i).get(l))));
        }
        koefLimits.set(k, temp);
    }

    /**
     * Находит строку с ненулевым элементом в указанном столбце
     * @param currentRow текущая строка
     * @param columnIndex индекс столбца
     * @return индекс строки с ненулевым элементом
     * @throws Exception если система вырождена
     */
    private int getNotZero(int currentRow, int columnIndex) throws Exception {
        for (int i = currentRow + 1; i < countLimits; i++) {
            if (!koefLimits.get(i).get(columnIndex).equals(Fraction.ZERO)) {
                return i;
            }
        }
        throw new Exception("Система вырождена");
    }

    /**
     * Меняет местами две строки
     * @param firstIndex индекс первой строки
     * @param secondIndex индекс второй строки
     */
    private void swapRows(int firstIndex, int secondIndex) {
        ArrayList<Fraction> temp = koefLimits.get(firstIndex);
        koefLimits.set(firstIndex, koefLimits.get(secondIndex));
        koefLimits.set(secondIndex, temp);
    }

    /**
     * Получить преобразованную матрицу коэффициентов
     * @return матрица коэффициентов после метода Гаусса
     */
    public ArrayList<ArrayList<Fraction>> getKoefLimits() {
        return koefLimits;
    }

    /**
     * Получить преобразованный вектор правых частей
     * @return вектор правых частей после метода Гаусса
     */
    public ArrayList<Fraction> getKoefB() {
        return koefB;
    }
}

