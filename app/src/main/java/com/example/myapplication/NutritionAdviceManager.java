package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class NutritionAdviceManager {

    public static class Meal {
        private String time;
        private String description;

        public Meal(String time, String description) {
            this.time = time;
            this.description = description;
        }

        public String getTime() { return time; }
        public String getDescription() { return description; }
    }

    public static int getAdviceResId(HealthCalculator.HealthStatus status) {
        switch (status) {
            case UNDERWEIGHT:
                return R.string.advice_underweight;
            case NORMAL:
                return R.string.advice_normal;
            case OVERWEIGHT:
                return R.string.advice_overweight;
            case OBESE:
                return R.string.advice_obese;
            default:
                return 0;
        }
    }

    public static List<Meal> getMealPlan(HealthCalculator.HealthStatus status) {
        List<Meal> meals = new ArrayList<>();
        switch (status) {
            case UNDERWEIGHT:
                meals.add(new Meal("Petit-déjeuner", "Omelette aux fromages, pain complet, avocat et un jus de fruits."));
                meals.add(new Meal("Déjeuner", "Pâtes au poulet avec crème, salade composée et une banane."));
                meals.add(new Meal("Dîner", "Saumon grillé, riz brun, légumes vapeur et un yaourt grec."));
                break;
            case NORMAL:
                meals.add(new Meal("Petit-déjeuner", "Flocons d'avoine aux fruits, un œuf à la coque et un thé."));
                meals.add(new Meal("Déjeuner", "Salade de quinoa, blanc de dinde grillé et une pomme."));
                meals.add(new Meal("Dîner", "Soupe de légumes, poisson blanc et un fruit de saison."));
                break;
            case OVERWEIGHT:
            case OBESE:
                meals.add(new Meal("Petit-déjeuner", "Fromage blanc 0%, une poignée de noix et un café sans sucre."));
                meals.add(new Meal("Déjeuner", "Poulet grillé, brocolis à la vapeur et une petite portion de lentilles."));
                meals.add(new Meal("Dîner", "Salade verte avec thon naturel, concombres et une infusion."));
                break;
        }
        return meals;
    }
}
