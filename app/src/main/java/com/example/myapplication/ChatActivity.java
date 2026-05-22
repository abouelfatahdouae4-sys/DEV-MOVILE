package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@SuppressWarnings("SpellCheckingInspection")
public class ChatActivity extends AppCompatActivity {

    private final OkHttpClient client = new OkHttpClient();
    private static final String API_KEY = "VOTRE_CLE_GROQ_ICI"; // Supprimé pour sécurité GitHub
    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        final EditText editQuery = findViewById(R.id.edit_query);
        final TextView textChatHistory = findViewById(R.id.text_chat_history);
        final Button btnSend = findViewById(R.id.btn_send);
        final ImageButton btnCamera = findViewById(R.id.btn_camera);
        final ImageButton btnMic = findViewById(R.id.btn_mic);

        btnCamera.setOnClickListener(v -> checkPermissionAndOpen(Manifest.permission.CAMERA, 100));
        btnMic.setOnClickListener(v -> checkPermissionAndOpen(Manifest.permission.RECORD_AUDIO, 101));

        try {
            String userId = FirebaseAuth.getInstance().getUid();
            if (userId != null) {
                mDatabase = FirebaseDatabase.getInstance().getReference().child("users").child(userId).child("chat_history");
                loadChatHistory(textChatHistory);
            }
        } catch (Exception e) {
            mDatabase = null;
        }

        btnSend.setOnClickListener(v -> {
            String query = editQuery.getText().toString().trim();
            if (!query.isEmpty()) {
                saveMessageToFirebase("Vous", query, textChatHistory);
                sendMessageToGroq(query, btnSend, textChatHistory);
                editQuery.setText("");
            }
        });
    }

    private void loadChatHistory(final TextView textChatHistory) {
        if (mDatabase == null) return;
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                textChatHistory.setText("");
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String sender = snapshot.child("sender").getValue(String.class);
                    String message = snapshot.child("message").getValue(String.class);
                    textChatHistory.append("\n\n" + sender + ": " + message);
                }
                
                // Auto-scroll après chargement
                final android.widget.ScrollView scrollView = findViewById(R.id.scroll_chat);
                if (scrollView != null) {
                    scrollView.post(() -> scrollView.fullScroll(android.view.View.FOCUS_DOWN));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Erreur de lecture
            }
        });
    }

    private void saveMessageToFirebase(String sender, String message, TextView textChatHistory) {
        if (mDatabase != null) {
            Map<String, Object> chatMessage = new HashMap<>();
            chatMessage.put("sender", sender);
            chatMessage.put("message", message);
            chatMessage.put("timestamp", System.currentTimeMillis());
            mDatabase.push().setValue(chatMessage);
        } else {
            // Fallback pour le mode démo sans Firebase
            String formattedMessage = "\n\n" + sender + ": " + message;
            textChatHistory.append(formattedMessage);
            
            // Auto-scroll
            final android.widget.ScrollView scrollView = findViewById(R.id.scroll_chat);
            if (scrollView != null) {
                scrollView.post(() -> scrollView.fullScroll(android.view.View.FOCUS_DOWN));
            }
        }
    }

    private void sendMessageToGroq(String message, final Button btnSend, final TextView textChatHistory) {
        btnSend.setEnabled(false);
        
        RequestBody body = RequestBody.create(
                createChatJson(message),
                MediaType.parse("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(GROQ_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> {
                    saveMessageToFirebase("Système", "Erreur : " + e.getMessage(), textChatHistory);
                    btnSend.setEnabled(true);
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                final String responseData = response.body() != null ? response.body().string() : null;
                
                runOnUiThread(() -> {
                    try {
                        if (response.isSuccessful() && responseData != null) {
                            JsonObject jsonResponse = new Gson().fromJson(responseData, JsonObject.class);
                            String botReply = jsonResponse.getAsJsonArray("choices")
                                    .get(0).getAsJsonObject()
                                    .getAsJsonObject("message")
                                    .get("content").getAsString();

                            saveMessageToFirebase("Groq", botReply, textChatHistory);
                        } else {
                            String errorMsg = "Erreur API";
                            if (responseData != null && responseData.contains("error")) {
                                JsonObject errorJson = new Gson().fromJson(responseData, JsonObject.class);
                                if (errorJson.has("error")) {
                                    errorMsg = errorJson.getAsJsonObject("error").get("message").getAsString();
                                }
                            }
                            saveMessageToFirebase("Système", "Erreur API : " + errorMsg, textChatHistory);
                        }
                    } catch (Exception e) {
                        saveMessageToFirebase("Système", "Erreur de parsing : " + e.getMessage(), textChatHistory);
                    }
                    btnSend.setEnabled(true);
                });
            }
        });
    }

    private String createChatJson(String message) {
        JsonObject jsonBody = new JsonObject();
        jsonBody.addProperty("model", "llama-3.1-8b-instant");
        
        JsonArray messages = new JsonArray();
        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", "Tu es un assistant expert en nutrition pour l'application SmartNutrition. Donne des conseils courts et précis.");
        messages.add(systemMessage);
        
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", message);
        messages.add(userMessage);
        
        jsonBody.add("messages", messages);
        return jsonBody.toString();
    }

    private void checkPermissionAndOpen(String permission, int requestCode) {
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        } else {
            if (requestCode == 100) {
                try {
                    Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivityForResult(takePictureIntent, 100);
                } catch (Exception e) {
                    Toast.makeText(this, "Impossible d'ouvrir la caméra", Toast.LENGTH_SHORT).show();
                }
            } else if (requestCode == 101) {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Dites quelque chose...");
                try {
                    startActivityForResult(intent, 101);
                } catch (Exception e) {
                    Toast.makeText(this, "Reconnaissance vocale non supportée", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == 100) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                saveMessageToFirebase("Système", "[Photo capturée - Analyse en cours...]", (TextView) findViewById(R.id.text_chat_history));
                Toast.makeText(this, "Photo reçue !", Toast.LENGTH_SHORT).show();
            } else if (requestCode == 101) {
                ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (result != null && !result.isEmpty()) {
                    EditText editQuery = findViewById(R.id.edit_query);
                    editQuery.setText(result.get(0));
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 100) {
                checkPermissionAndOpen(Manifest.permission.CAMERA, 100);
            } else if (requestCode == 101) {
                checkPermissionAndOpen(Manifest.permission.RECORD_AUDIO, 101);
            }
        } else {
            Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
        }
    }
}
