package com.example.myapplication;

public class HealthCalculator {
    public enum HealthStatus {
        UNDERWEIGHT(R.string.status_underweight),
        NORMAL(R.string.status_normal),
        OVERWEIGHT(R.string.status_overweight),
        OBESE(R.string.status_obese);

        private int labelResId;
        HealthStatus(int labelResId) { this.labelResId = labelResId; }
        public int getLabelResId() { return labelResId; }
    }

    public static double calculateBMI(double weight, double heightInput) {
        double heightM;
        // Si la taille saisie est inférieure à 3, on considère que c'est en mètres (ex: 1.66)
        if (heightInput < 3.0) {
            heightM = heightInput;
        } else {
            // Sinon on considère que c'est en cm (ex: 166)
            heightM = heightInput / 100.0;
        }
        return weight / (heightM * heightM);
    }

    public static HealthStatus getStatus(double bmi) {
        if (bmi < 18.5) return HealthStatus.UNDERWEIGHT;
        if (bmi < 25) return HealthStatus.NORMAL;
        if (bmi < 30) return HealthStatus.OVERWEIGHT;
        return HealthStatus.OBESE;
    }
}
