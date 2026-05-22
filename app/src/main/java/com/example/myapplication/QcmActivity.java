package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class QcmActivity extends AppCompatActivity {

    private TextView textQuestion;
    private RadioGroup radioGroupOptions;
    private Button btnNext;
    private ProgressBar progressBar;

    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private User user;
    private HashMap<String, String> quizResponses = new HashMap<>();
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qcm);

        textQuestion = findViewById(R.id.text_question);
        radioGroupOptions = findViewById(R.id.radio_group_options);
        btnNext = findViewById(R.id.btn_next);
        progressBar = findViewById(R.id.progress_bar);

        user = (User) getIntent().getSerializableExtra("USER_DATA");
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setupQuestions();
        displayQuestion();

        btnNext.setOnClickListener(v -> {
            int checkedId = radioGroupOptions.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Toast.makeText(this, "Veuillez choisir une réponse", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupérer la réponse sélectionnée
            RadioButton selectedRb = findViewById(checkedId);
            if (selectedRb != null) {
                String answerText = selectedRb.getText().toString();
                quizResponses.put("Question_" + (currentQuestionIndex + 1), answerText);
            }

            currentQuestionIndex++;
            if (currentQuestionIndex < questions.size()) {
                displayQuestion();
            } else {
                // FIN DU QUIZ : On enregistre TOUT d'un coup
                saveAllAndFinish();
            }
        });
    }

    private void saveAllAndFinish() {
        String userId = FirebaseAuth.getInstance().getUid();
        if (userId != null) {
            Toast.makeText(this, "Enregistrement des résultats...", Toast.LENGTH_SHORT).show();
            mDatabase.child("users").child(userId).child("quiz_results").setValue(quizResponses)
                    .addOnCompleteListener(task -> {
                        Intent intent = new Intent(QcmActivity.this, ResultActivity.class);
                        intent.putExtra("USER_DATA", user);
                        startActivity(intent);
                        finish();
                    });
        } else {
            Intent intent = new Intent(QcmActivity.this, ResultActivity.class);
            intent.putExtra("USER_DATA", user);
            startActivity(intent);
            finish();
        }
    }

    private void setupQuestions() {
        questions = new ArrayList<>();
        questions.add(new Question("Combien de fois par semaine faites-vous du sport ?", 
                new String[]{"Jamais", "1-2 fois", "3-5 fois", "Plus de 5 fois"}));
        questions.add(new Question("Quelle est votre consommation d'eau quotidienne ?", 
                new String[]{"Moins d'un litre", "Environ 1.5 litre", "2 litres ou plus"}));
        questions.add(new Question("Dormez-vous au moins 7 heures par nuit ?", 
                new String[]{"Oui, toujours", "Parfois", "Rarement"}));
        
        progressBar.setMax(questions.size());
    }

    private void displayQuestion() {
        Question q = questions.get(currentQuestionIndex);
        textQuestion.setText(q.getText());
        
        // IMPORTANT : Désactiver le listener avant de vider pour éviter les boucles
        radioGroupOptions.setOnCheckedChangeListener(null);
        radioGroupOptions.removeAllViews();
        radioGroupOptions.clearCheck();

        for (int i = 0; i < q.getOptions().length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(q.getOptions()[i]);
            // Utiliser un ID prévisible (ex: 100, 101, 102...) pour éviter les conflits
            rb.setId(i + 100); 
            rb.setPadding(10, 10, 10, 10);
            radioGroupOptions.addView(rb);
        }
        
        progressBar.setProgress(currentQuestionIndex + 1);
        if (currentQuestionIndex == questions.size() - 1) {
            btnNext.setText(R.string.see_results);
        } else {
            btnNext.setText(R.string.next);
        }
    }
}
