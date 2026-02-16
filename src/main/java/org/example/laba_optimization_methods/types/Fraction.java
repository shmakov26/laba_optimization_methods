package org.example.laba_optimization_methods.types;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.example.laba_optimization_methods.file_managment.FractionSerializer;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * Класс для работы с обыкновенными и десятичными дробями
 */
@JsonSerialize(using = FractionSerializer.class)
public class Fraction {
    private BigInteger numerator;   // Числитель
    private BigInteger denominator; // Знаменатель

    public static final Fraction ZERO = Fraction.fromInt(0);
    public static final Fraction ONE = Fraction.fromInt(1);

    /**
     * Конструктор для создания дроби из числителя и знаменателя
     *
     * @param numerator числитель
     * @param denominator знаменатель
     */
    public Fraction(BigInteger numerator, BigInteger denominator) {
        if (denominator.equals(BigInteger.ZERO)) {
            throw new IllegalArgumentException("Знаменатель не может быть равен нулю");
        }

        this.numerator = numerator;
        this.denominator = denominator;

        // Приводим дробь к несократимому виду
        simplify();
    }

    /**
     * Конструктор для создания дроби из целого числа
     *
     * @param value целое число
     */
    public Fraction(BigInteger value) {
        this.numerator = value;
        this.denominator = BigInteger.ONE;
    }

    /**
     * Конструктор для создания дроби из строки
     *
     * @param fractionString строка в формате "a/b" или "a"
     */
    public Fraction(String fractionString) {
        if (fractionString.contains("/")) {
            String[] parts = fractionString.split("/");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Неверный формат дроби: " + fractionString);
            }
            this.numerator = new BigInteger(parts[0].trim());
            this.denominator = new BigInteger(parts[1].trim());
        } else {
            this.numerator = new BigInteger(fractionString.trim());
            this.denominator = BigInteger.ONE;
        }

        if (denominator.equals(BigInteger.ZERO)) {
            throw new IllegalArgumentException("Знаменатель не может быть равен нулю");
        }

        simplify();
    }

    /**
     * Конструктор для создания дроби из BigDecimal
     *
     * @param decimal десятичное число
     */
    public Fraction(BigDecimal decimal) {
        // Преобразуем BigDecimal в дробь
        String decimalString = decimal.toPlainString();

        if (decimalString.contains(".")) {
            String[] parts = decimalString.split("\\.");
            String integerPart = parts[0];
            String fractionalPart = parts[1];

            // Убираем ведущие нули из дробной части
            while (fractionalPart.endsWith("0") && fractionalPart.length() > 1) {
                fractionalPart = fractionalPart.substring(0, fractionalPart.length() - 1);
            }

            BigInteger integerNum = new BigInteger(integerPart);
            BigInteger fractionalNum = new BigInteger(fractionalPart);
            BigInteger fractionalDenom = BigInteger.TEN.pow(fractionalPart.length());

            this.numerator = integerNum.multiply(fractionalDenom).add(fractionalNum);
            this.denominator = fractionalDenom;
        } else {
            this.numerator = new BigInteger(decimalString);
            this.denominator = BigInteger.ONE;
        }

        simplify();
    }

    /**
     * Приводит дробь к несократимому виду
     */
    private void simplify() {
        BigInteger gcd = numerator.gcd(denominator);
        numerator = numerator.divide(gcd);
        denominator = denominator.divide(gcd);

        // Убираем знак из знаменателя
        if (denominator.compareTo(BigInteger.ZERO) < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }
    }

    /**
     * Возвращает числитель
     */
    public BigInteger getNumerator() {
        return numerator;
    }

    /**
     * Возвращает знаменатель
     */
    public BigInteger getDenominator() {
        return denominator;
    }

    /**
     * Преобразует дробь в BigDecimal
     *
     * @param scale количество знаков после запятой
     * @param roundingMode режим округления
     */
    public BigDecimal toBigDecimal(int scale, RoundingMode roundingMode) {
        return new BigDecimal(numerator)
                .divide(new BigDecimal(denominator), scale, roundingMode);
    }

    /**
     * Преобразует дробь в BigDecimal с точностью по умолчанию
     */
    public BigDecimal toBigDecimal() {
        return toBigDecimal(10, RoundingMode.HALF_UP);
    }

    /**
     * Преобразует дробь в double
     */
    public double toDouble() {
        return toBigDecimal().doubleValue();
    }

    /**
     * Сложение дробей
     */
    public Fraction add(Fraction other) {
        BigInteger newNumerator = this.numerator.multiply(other.denominator)
                .add(other.numerator.multiply(this.denominator));
        BigInteger newDenominator = this.denominator.multiply(other.denominator);
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * Вычитание дробей
     */
    public Fraction subtract(Fraction other) {
        BigInteger newNumerator = this.numerator.multiply(other.denominator)
                .subtract(other.numerator.multiply(this.denominator));
        BigInteger newDenominator = this.denominator.multiply(other.denominator);
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * Умножение дробей
     */
    public Fraction multiply(Fraction other) {
        BigInteger newNumerator = this.numerator.multiply(other.numerator);
        BigInteger newDenominator = this.denominator.multiply(other.denominator);
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * Деление дробей
     */
    public Fraction divide(Fraction other) {
        if (other.numerator.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("Деление на ноль");
        }
        BigInteger newNumerator = this.numerator.multiply(other.denominator);
        BigInteger newDenominator = this.denominator.multiply(other.numerator);
        return new Fraction(newNumerator, newDenominator);
    }

    /**
     * Возвращает отрицательную дробь
     */
    public Fraction negate() {
        return new Fraction(numerator.negate(), denominator);
    }

    /**
     * Возвращает абсолютное значение дроби
     */
    public Fraction abs() {
        return new Fraction(numerator.abs(), denominator);
    }

    /**
     * Сравнивает дробь с другой дробью
     *
     * @return -1 если меньше, 0 если равно, 1 если больше
     */
    public int compareTo(Fraction other) {
        BigInteger left = this.numerator.multiply(other.denominator);
        BigInteger right = other.numerator.multiply(this.denominator);
        return left.compareTo(right);
    }

    /**
     * Проверяет, равна ли дробь нулю
     */
    public boolean isZero() {
        return numerator.equals(BigInteger.ZERO);
    }

    /**
     * Проверяет, положительна ли дробь
     */
    public boolean isPositive() {
        return numerator.compareTo(BigInteger.ZERO) > 0;
    }

    /**
     * Проверяет, отрицательна ли дробь
     */
    public boolean isNegative() {
        return numerator.compareTo(BigInteger.ZERO) < 0;
    }

    /**
     * Возвращает строковое представление дроби
     */
    @Override
    public String toString() {
        if (denominator.equals(BigInteger.ONE)) {
            return numerator.toString();
        } else {
            return numerator + "/" + denominator;
        }
    }

    /**
     * Возвращает строковое представление дроби в десятичном формате
     *
     * @param scale количество знаков после запятой
     */
    public String toDecimalString(int scale) {
        return toBigDecimal(scale, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Возвращает строковое представление дроби в десятичном формате с точностью по умолчанию
     */
    public String toDecimalString() {
        return toDecimalString(2);
    }

    /**
     * Проверяет равенство дробей
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fraction fraction = (Fraction) obj;
        return numerator.equals(fraction.numerator) && denominator.equals(fraction.denominator);
    }

    /**
     * Возвращает хеш-код дроби
     */
    @Override
    public int hashCode() {
        return numerator.hashCode() * 31 + denominator.hashCode();
    }

    /**
     * Создает дробь из строки, поддерживая различные форматы
     *
     * @param input строка в формате "a/b", "a", "a.b" или "a.b/c"
     */
    public static Fraction parseFraction(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Пустая строка не может быть преобразована в дробь");
        }

        input = input.trim();

        // Проверяем, содержит ли строка "/"
        if (input.contains("/")) {
            String[] parts = input.split("/");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Неверный формат дроби: " + input);
            }

            // Обрабатываем числитель и знаменатель отдельно
            Fraction numerator = parseFraction(parts[0].trim());
            Fraction denominator = parseFraction(parts[1].trim());

            return numerator.divide(denominator);
        }

        // Если это десятичное число
        if (input.contains(".")) {
            return new Fraction(new BigDecimal(input));
        }

        // Если это целое число
        return new Fraction(new BigInteger(input));
    }

    /**
     * Создает дробь из int
     */
    public static Fraction fromInt(int value) {
        return new Fraction(BigInteger.valueOf(value));
    }
}

