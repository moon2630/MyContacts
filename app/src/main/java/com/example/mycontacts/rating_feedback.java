package com.example.mycontacts;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import me.xdrop.fuzzywuzzy.FuzzySearch;

public class rating_feedback extends AppCompatActivity {

    private EditText userIdEditText, feedbackEditText;
    private RatingBar ratingBar;
    private AppCompatButton sendButton;
    private TextView myEmailText;
    private CardView cardView;

    private DatabaseHelper dbHelper;

    private TextToSpeech textToSpeech;

    private ActivityResultLauncher<Intent> speechRecognitionLauncher2;

    private ActivityResultLauncher<String> requestContactsPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating_feedback);

        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));

            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

        // Initialize views
        userIdEditText = findViewById(R.id.enter_user_Id);
        feedbackEditText = findViewById(R.id.feedbackEditText);
        ratingBar = findViewById(R.id.ratingBar);
        sendButton = findViewById(R.id.sendButton);
        myEmailText = findViewById(R.id.my_id_txt);
        cardView = findViewById(R.id.cardview_rating);

        // Apply slide-down animation
//        Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
//        cardView.startAnimation(slideDown);

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendFeedbackEmail();
            }
        });

        View rootView = findViewById(android.R.id.content);
        View bottomNav = findViewById(R.id.bottom_nav_layout);

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Rect r = new Rect();
            rootView.getWindowVisibleDisplayFrame(r);
            int screenHeight = rootView.getRootView().getHeight();
            int keypadHeight = screenHeight - r.bottom;

            if (keypadHeight > screenHeight * 0.15) {
                // Keyboard is visible
                bottomNav.setVisibility(View.GONE);
            } else {
                // Keyboard is hidden
                bottomNav.setVisibility(View.VISIBLE);
            }
        });

        TextView Back_rating = findViewById(R.id.Back_rating);
        Back_rating.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // Return to MainActivity
        });

        TextView favourite_contact_page_4 = findViewById(R.id.favourite_contact_page_4);
        favourite_contact_page_4.setOnClickListener(v -> {
            Intent intent = new Intent(rating_feedback.this, contact_favourites.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });

        TextView contact_history_page_4 = findViewById(R.id.contact_history_page_4);
        contact_history_page_4.setOnClickListener(v -> {
            Intent intent = new Intent(rating_feedback.this, contact_history.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });


        TextView contacts_page_4 = findViewById(R.id.contacts_page_4);
        contacts_page_4.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            finish();
        });

        dbHelper = new DatabaseHelper(this);
        requestContactsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (!isGranted) {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        });


        speechRecognitionLauncher2 = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).toLowerCase().trim();
                    Log.d("MainActivity", "Spoken text: " + spokenText);
                    findAndCallContact(spokenText);
                } else {
                    Toast.makeText(this, "No speech input detected", Toast.LENGTH_SHORT).show();
                }
            }
        });

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(Locale.US);
                Log.d("MainActivity", "TextToSpeech initialized");
            } else {
                Log.e("MainActivity", "TextToSpeech initialization failed");
            }
        });

        TextView voiceContactCall = findViewById(R.id.voice_contact_call);
        voiceContactCall.setOnClickListener(v -> {
            textToSpeech.speak("Please speak your calling contact name", TextToSpeech.QUEUE_FLUSH, null, null);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say 'call' followed by the contact name");
                try {
                    speechRecognitionLauncher2.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
                    Log.e("rating_feedback", "Speech recognition error: " + e.getMessage());
                }
            }, 2000);
        });
    }

// Update findAndCallContact log tags
        private void findAndCallContact(String spokenText) {
            if (!spokenText.startsWith("call ")) {
                Toast.makeText(this, "Please say 'call' followed by the contact name", Toast.LENGTH_SHORT).show();
                Log.d("rating_feedback", "No 'call' prefix in: " + spokenText);
                return;
            }

            String contactName = spokenText.substring(5).trim();
            if (contactName.isEmpty()) {
                Toast.makeText(this, "No contact name provided", Toast.LENGTH_SHORT).show();
                Log.d("rating_feedback", "Empty contact name after 'call'");
                return;
            }

            List<Contact> contacts = dbHelper.getAllContacts();
            Contact bestMatch = null;
            int highestScore = 0;
            final int MATCH_THRESHOLD = 80;

            for (Contact contact : contacts) {
                String fullName = contact.getFullName().toLowerCase();
                int score;
                if (fullName.equals(contactName.toLowerCase())) {
                    score = 100;
                } else if (fullName.startsWith(contactName.toLowerCase() + " ")) {
                    score = 90;
                } else {
                    score = FuzzySearch.ratio(contactName.toLowerCase(), fullName);
                }

                if (score > highestScore && score >= MATCH_THRESHOLD) {
                    highestScore = score;
                    bestMatch = contact;
                }
            }

            if (bestMatch != null && bestMatch.getPhoneNumber() != null && !bestMatch.getPhoneNumber().isEmpty()) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + bestMatch.getPhoneNumber()));
                    startActivity(callIntent);
                    Log.d("rating_feedback", "Calling contact: " + bestMatch.getFullName());
                } else {
                    requestContactsPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
                }
            } else {
                Toast.makeText(this, "Contact not found or no phone number", Toast.LENGTH_SHORT).show();
                Log.w("rating_feedback", "No matching contact found for: " + contactName);
            }
        }

    // Add onDestroy to clean up TextToSpeech
    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }



    private void sendFeedbackEmail() {
        // Get user inputs
        String userId = userIdEditText.getText().toString().trim();
        String feedback = feedbackEditText.getText().toString().trim();
        float rating = ratingBar.getRating();
        String recipientEmail = myEmailText.getText().toString().trim();

        // Validate inputs
        if (userId.isEmpty() || feedback.isEmpty() || rating == 0) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create email content
        String subject = "App Feedback from User ID: " + userId;
        String message = "User ID: " + userId + "\n\n" +
                "Rating: " + rating + "/5\n\n" +
                "Feedback:\n" + feedback;

        // Create email intent
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."));

            // Show a confirmation message to the user
            Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email clients installed.", Toast.LENGTH_SHORT).show();
        }

    }
}


