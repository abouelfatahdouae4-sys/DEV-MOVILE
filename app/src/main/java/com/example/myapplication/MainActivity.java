package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Objects;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import android.util.Log;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText editName, editFirstName, editAge, editWeight, editHeight;
    private RadioGroup radioGroupGender;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            mAuth = FirebaseAuth.getInstance();
            if (mAuth.getCurrentUser() == null) {
                goToLogin();
                return;
            }
            mDatabase = FirebaseDatabase.getInstance().getReference();
        } catch (Exception e) {
            goToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        editName = findViewById(R.id.edit_name);
        editFirstName = findViewById(R.id.edit_firstname);
        editAge = findViewById(R.id.edit_age);
        editWeight = findViewById(R.id.edit_weight);
        editHeight = findViewById(R.id.edit_height);
        radioGroupGender = findViewById(R.id.radio_group_gender);
        Button btnAnalyze = findViewById(R.id.btn_analyze);
        Button btnLogout = findViewById(R.id.btn_logout);

        loadUserData();
        loadFirebaseData();

        btnAnalyze.setOnClickListener(v -> {
            if (validateFields()) {
                String name = Objects.requireNonNull(editName.getText()).toString();
                String firstName = Objects.requireNonNull(editFirstName.getText()).toString();
                int age = Integer.parseInt(Objects.requireNonNull(editAge.getText()).toString());
                double weight = Double.parseDouble(Objects.requireNonNull(editWeight.getText()).toString());
                double height = Double.parseDouble(Objects.requireNonNull(editHeight.getText()).toString());
                
                int checkedId = radioGroupGender.getCheckedRadioButtonId();
                RadioButton selectedGender = findViewById(checkedId);
                String gender = selectedGender != null ? selectedGender.getText().toString() : "Masculin";

                User user = new User(name, firstName, age, weight, height, gender);
                saveUserData(user);
                sendToFastAPI(user); // Envoi au backend FastAPI

                Intent intent = new Intent(MainActivity.this, QcmActivity.class);
                intent.putExtra("USER_DATA", user);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(v -> {
            if (mAuth != null) {
                mAuth.signOut();
                goToLogin();
            }
        });
    }

    private void sendToFastAPI(User user) {
        OkHttpClient client = new OkHttpClient();
        Gson gson = new Gson();
        String json = gson.toJson(user);

        RequestBody body = RequestBody.create(
                json,
                MediaType.parse("application/json; charset=utf-8")
        );

        // 10.0.2.2 est l'adresse IP pour accéder au PC depuis l'émulateur Android
        Request request = new Request.Builder()
                .url("http://10.0.2.2:8000/register") 
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("FASTAPI", "Erreur de connexion : " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Backend injoignable", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String responseData = response.body().string();
                    Log.d("FASTAPI", "Réponse du serveur : " + responseData);
                    
                    // On extrait les données du JSON (bmi et advice)
                    try {
                        com.google.gson.JsonObject jsonObject = new com.google.gson.Gson().fromJson(responseData, com.google.gson.JsonObject.class);
                        String bmi = jsonObject.get("bmi").getAsString();
                        String advice = jsonObject.get("advice").getAsString();

                        // Sauvegarde temporaire pour ResultActivity
                        SharedPreferences prefs = getSharedPreferences("SmartNutritionPrefs", MODE_PRIVATE);
                        prefs.edit()
                             .putString("backend_bmi", bmi)
                             .putString("backend_advice", advice)
                             .apply();

                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Analyse Backend réussie !", Toast.LENGTH_SHORT).show());
                    } catch (Exception e) {
                        Log.e("FASTAPI", "Erreur parsing JSON", e);
                    }
                } else {
                    Log.e("FASTAPI", "Erreur serveur : " + response.code());
                }
            }
        });
    }

    private void saveUserData(User user) {
        // Sauvegarde locale
        SharedPreferences sharedPreferences = getSharedPreferences("SmartNutritionPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("name", user.getName());
        editor.putString("firstname", user.getFirstName());
        editor.putInt("age", user.getAge());
        editor.putFloat("weight", (float) user.getWeight());
        editor.putFloat("height", (float) user.getHeight());
        editor.putString("gender", user.getGender());
        editor.apply();

        // Sauvegarde Firebase
        if (mAuth.getCurrentUser() != null && mDatabase != null) {
            String userId = mAuth.getCurrentUser().getUid();
            mDatabase.child("users").child(userId).child("profile").setValue(user);
        }
    }

    private void loadFirebaseData() {
        if (mAuth.getCurrentUser() != null && mDatabase != null) {
            String userId = mAuth.getCurrentUser().getUid();
            mDatabase.child("users").child(userId).child("profile").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    User user = snapshot.getValue(User.class);
                    if (user != null) {
                        if (editName != null) editName.setText(user.getName());
                        if (editFirstName != null) editFirstName.setText(user.getFirstName());
                        if (editAge != null) editAge.setText(String.valueOf(user.getAge()));
                        if (editWeight != null) editWeight.setText(String.valueOf(user.getWeight()));
                        if (editHeight != null) editHeight.setText(String.valueOf(user.getHeight()));
                        if (radioGroupGender != null) {
                            if ("Féminin".equals(user.getGender())) {
                                radioGroupGender.check(R.id.radio_female);
                            } else {
                                radioGroupGender.check(R.id.radio_male);
                            }
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("Firebase", "Erreur de chargement");
                }
            });
        }
    }

    private void loadUserData() {
        SharedPreferences sharedPreferences = getSharedPreferences("SmartNutritionPrefs", MODE_PRIVATE);
        if (editName != null) editName.setText(sharedPreferences.getString("name", ""));
        if (editFirstName != null) editFirstName.setText(sharedPreferences.getString("firstname", ""));
        int age = sharedPreferences.getInt("age", -1);
        if (age != -1 && editAge != null) editAge.setText(String.valueOf(age));
        float weight = sharedPreferences.getFloat("weight", -1);
        if (weight != -1 && editWeight != null) editWeight.setText(String.valueOf(weight));
        float height = sharedPreferences.getFloat("height", -1);
        if (height != -1 && editHeight != null) editHeight.setText(String.valueOf(height));
        
        String gender = sharedPreferences.getString("gender", "Masculin");
        if (radioGroupGender != null) {
            if ("Féminin".equals(gender)) radioGroupGender.check(R.id.radio_female);
            else radioGroupGender.check(R.id.radio_male);
        }
    }

    private void goToLogin() {
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Déconnexion");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == 1) {
            if (mAuth != null) mAuth.signOut();
            goToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean validateFields() {
        if (editName.getText() == null || editName.getText().toString().trim().isEmpty()) {
            editName.setError("Nom requis");
            return false;
        }
        if (editFirstName.getText() == null || editFirstName.getText().toString().trim().isEmpty()) {
            editFirstName.setError("Prénom requis");
            return false;
        }
        if (editAge.getText() == null || editAge.getText().toString().trim().isEmpty()) {
            editAge.setError("Âge requis");
            return false;
        }
        if (editWeight.getText() == null || editWeight.getText().toString().trim().isEmpty()) {
            editWeight.setError("Poids requis");
            return false;
        }
        if (editHeight.getText() == null || editHeight.getText().toString().trim().isEmpty()) {
            editHeight.setError("Taille requise");
            return false;
        }
        return true;
    }
}
