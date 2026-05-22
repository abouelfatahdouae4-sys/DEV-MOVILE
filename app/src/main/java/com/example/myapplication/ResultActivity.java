package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {

    private TextView textBmiValue, textBmiStatus, textAdvice;
    private RecyclerView recyclerMealPlan;

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Initialisation sécurisée de Firebase
        try {
            mDatabase = FirebaseDatabase.getInstance().getReference();
        } catch (Exception e) {
            mDatabase = null;
        }

        textBmiValue = findViewById(R.id.text_bmi_value);
        textBmiStatus = findViewById(R.id.text_bmi_status);
        textAdvice = findViewById(R.id.text_advice);
        recyclerMealPlan = findViewById(R.id.recycler_meal_plan);
        Button btnBack = findViewById(R.id.btn_back);
        Button btnFindDoctors = findViewById(R.id.btn_find_doctors);
        Button btnChatAi = findViewById(R.id.btn_chat_ai);

        User user = (User) getIntent().getSerializableExtra("USER_DATA");

        // Récupération des données du Backend FastAPI
        SharedPreferences prefs = getSharedPreferences("SmartNutritionPrefs", MODE_PRIVATE);
        String backendBmi = prefs.getString("backend_bmi", null);
        String backendAdvice = prefs.getString("backend_advice", null);

        if (user != null) {
            if (backendBmi != null && backendAdvice != null) {
                // Affichage des données venant du serveur
                displayBackendResults(backendBmi, backendAdvice);
                // On nettoie pour ne pas reafficher les anciennes données plus tard
                prefs.edit().remove("backend_bmi").remove("backend_advice").apply();
            } else {
                // Calcul local si le backend n'a pas répondu à temps
                displayResults(user);
            }
            saveResultToFirebase(user);
        } else {
            Toast.makeText(this, "Erreur : Données utilisateur introuvables", Toast.LENGTH_LONG).show();
            finish();
        }

        btnBack.setOnClickListener(v -> finish());
        
        btnFindDoctors.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MapsActivity.class);
            startActivity(intent);
        });

        btnChatAi.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, ChatActivity.class);
            startActivity(intent);
        });
    }

    private void saveResultToFirebase(User user) {
        String userId = FirebaseAuth.getInstance().getUid();
        if (mDatabase == null || userId == null) return;

        double bmi = HealthCalculator.calculateBMI(user.getWeight(), user.getHeight());
        HealthCalculator.HealthStatus statusEnum = HealthCalculator.getStatus(bmi);
        String status = getString(statusEnum.getLabelResId());

        Map<String, Object> result = new HashMap<>();
        result.put("bmi", bmi);
        result.put("status", status);
        result.put("timestamp", System.currentTimeMillis());

        mDatabase.child("users").child(userId).child("results").push().setValue(result);
    }

    private void displayBackendResults(String bmi, String advice) {
        textBmiValue.setText(bmi);
        textBmiStatus.setText(R.string.analysis_server);
        textAdvice.setText(advice);

        try {
            double bmiVal = Double.parseDouble(bmi);
            HealthCalculator.HealthStatus status = HealthCalculator.getStatus(bmiVal);
            
            int colorRes;
            switch (status) {
                case NORMAL: colorRes = R.color.status_normal; break;
                case UNDERWEIGHT:
                case OVERWEIGHT: colorRes = R.color.status_warning; break;
                case OBESE: colorRes = R.color.status_danger; break;
                default: colorRes = R.color.purple_500;
            }
            int color = ContextCompat.getColor(this, colorRes);
            textBmiStatus.setTextColor(color);
            textBmiValue.setTextColor(color);

            // Plan de repas basé sur l'IMC du serveur
            List<NutritionAdviceManager.Meal> mealPlan = NutritionAdviceManager.getMealPlan(status);
            recyclerMealPlan.setLayoutManager(new LinearLayoutManager(this));
            recyclerMealPlan.setAdapter(new MealAdapter(mealPlan));
        } catch (Exception e) {
            Log.e("ResultActivity", "Erreur parsing BMI backend", e);
        }
    }

    private void displayResults(User user) {
        double bmi = HealthCalculator.calculateBMI(user.getWeight(), user.getHeight());
        HealthCalculator.HealthStatus status = HealthCalculator.getStatus(bmi);

        textBmiValue.setText(String.format(Locale.getDefault(), "%.1f", bmi));
        textBmiStatus.setText(status.getLabelResId());
        textAdvice.setText(NutritionAdviceManager.getAdviceResId(status));

        // Set colors based on status
        int colorRes;
        switch (status) {
            case NORMAL:
                colorRes = R.color.status_normal;
                break;
            case UNDERWEIGHT:
            case OVERWEIGHT:
                colorRes = R.color.status_warning;
                break;
            case OBESE:
                colorRes = R.color.status_danger;
                break;
            default:
                colorRes = R.color.purple_500;
        }
        int color = ContextCompat.getColor(this, colorRes);
        textBmiStatus.setTextColor(color);
        textBmiValue.setTextColor(color);

        // Setup RecyclerView for Meal Plan
        List<NutritionAdviceManager.Meal> mealPlan = NutritionAdviceManager.getMealPlan(status);
        MealAdapter adapter = new MealAdapter(mealPlan);
        recyclerMealPlan.setLayoutManager(new LinearLayoutManager(this));
        recyclerMealPlan.setAdapter(adapter);
    }
}
