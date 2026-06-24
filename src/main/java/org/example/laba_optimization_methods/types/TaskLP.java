package org.example.laba_optimization_methods.types;

import org.example.laba_optimization_methods.ui.ErrorDialog;

import java.util.List;

public class TaskLP {
    private List<Fraction> targetFunction;
    private TypeOptimization type;
    private List<List<Fraction>> matrixConstraints;

    public TaskLP() {
    }

    public TaskLP(List<Fraction> targetFunction, TypeOptimization type, List<List<Fraction>> matrixConstraints) {
        if (targetFunction.size() >= 1 && targetFunction.size() <= 16) {
            this.targetFunction = targetFunction;
        } else {
            ErrorDialog.showError("Ошибка ввода","Не верная размерность целевой функции");
        }
        this.type = type;
        for (List<Fraction> constraint : matrixConstraints) {
            if (constraint.size() >= 2 && constraint.size() <= 17 && constraint.size() - 1 == targetFunction.size()) {
                this.matrixConstraints = matrixConstraints;
            } else {
                ErrorDialog.showError("Ошибка ввода", "Не верная размерность ограничений");
            }
        }
    }

    public List<Fraction> getTargetFunction() {
        return targetFunction;
    }

    public TypeOptimization getType() {
        return type;
    }

    public List<List<Fraction>> getMatrixConstraints() {
        return matrixConstraints;
    }

    public void setType(TypeOptimization type) {
        this.type = type;
    }

    public boolean validate() {
        if (!(this.targetFunction.size() >= 1 && this.targetFunction.size() <= 16)) {
            ErrorDialog.showError("Ошибка ввода","Не верная размерность целевой функции");
            return false;
        }

        for (List<Fraction> constraint : this.matrixConstraints) {
            if (!(constraint.size() >= 2 && constraint.size() <= 17 && constraint.size() - 1 == this.targetFunction.size())) {
                ErrorDialog.showError("Ошибка ввода", "Не верная размерность ограничений");
                return false;
            }
        }
        return true;
    }

    private String toSubscript(int index) {
        String normal = String.valueOf(index);
        StringBuilder sb = new StringBuilder();
        for (char c : normal.toCharArray()) {
            sb.append((char) ('₀' + (c - '0')));
        }
        return sb.toString();
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Задача линейного программирования:\n");
        // Целевая функция
        sb.append("ƒ(x) = ");
        for (int i = 0; i < targetFunction.size(); i++) {
            if (i > 0) {
                sb.append(targetFunction.get(i).compareTo(Fraction.fromInt(0)) >= 0 ? " + " : " - ");
                sb.append(targetFunction.get(i).abs()).append("*").append("x").append(toSubscript(i + 1));
            } else {
                sb.append(targetFunction.get(i)).append("*").append("x").append(toSubscript(i + 1));
            }
        }
        sb.append(type == TypeOptimization.MAXIMIZE ? " -> max" : " -> min");
        sb.append("\n\n");

        // Ограничения
        for (int i = 0; i < matrixConstraints.size(); i++) {
            sb.append("ƒ(x").append(i).append(") = ");
            for (int j = 0; j < matrixConstraints.get(i).size(); j++) {
                if (j > 0) {
                    if (j == matrixConstraints.get(i).size() - 1) {
                        sb.append(" = ").append(matrixConstraints.get(i).get(j)).append("\n");
                    } else {
                        sb.append(matrixConstraints.get(i).get(j).compareTo(Fraction.fromInt(0)) >= 0 ? " + " : " - ");
                        sb.append(matrixConstraints.get(i).get(j).abs()).append("*").append("x").append(toSubscript(j + 1));
                    }
                } else {
                    sb.append(matrixConstraints.get(i).get(j)).append("*").append("x").append(toSubscript(j + 1));
                }
            }
        }

        return sb.toString();
    }
}
