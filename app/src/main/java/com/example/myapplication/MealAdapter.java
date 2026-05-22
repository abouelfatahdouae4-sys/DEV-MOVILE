package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private List<NutritionAdviceManager.Meal> meals;

    public MealAdapter(List<NutritionAdviceManager.Meal> meals) {
        this.meals = meals;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        NutritionAdviceManager.Meal meal = meals.get(position);
        holder.textMealTime.setText(meal.getTime());
        holder.textMealDescription.setText(meal.getDescription());
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView textMealTime, textMealDescription;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            textMealTime = itemView.findViewById(R.id.text_meal_time);
            textMealDescription = itemView.findViewById(R.id.text_meal_description);
        }
    }
}
