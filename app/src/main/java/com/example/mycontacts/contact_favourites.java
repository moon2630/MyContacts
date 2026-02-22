package com.example.mycontacts;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import android.content.Intent;
import android.net.Uri;
import android.Manifest;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import me.xdrop.fuzzywuzzy.FuzzySearch;

public class contact_favourites extends AppCompatActivity {


    private RecyclerView favoritesRecyclerView;
    private FavoriteAdapter favoriteAdapter;
    private DatabaseHelper dbHelper;
    private ActivityResultLauncher<String> requestCallPermissionLauncher;

    private TextToSpeech textToSpeech;
    private TextView emptyFavoritesText;

    private ActivityResultLauncher<Intent> speechRecognitionLauncher2;

    private ActivityResultLauncher<String> requestContactsPermissionLauncher;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_favourites);


        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));

            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

// In onCreate after setContentView
        emptyFavoritesText = findViewById(R.id.empty_favorites_text);

        dbHelper = new DatabaseHelper(this);
        favoritesRecyclerView = findViewById(R.id.favorites_recyclerView);
        favoritesRecyclerView.setLayoutManager(new GridLayoutManager(this, 3)); // 3 items per row
        loadFavorites();

        requestCallPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted && favoriteAdapter.getLastClickedContact() != null) {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + favoriteAdapter.getLastClickedContact().getPhoneNumber()));
                startActivity(callIntent);
            } else {
                Toast.makeText(this, "Call permission denied or no phone number", Toast.LENGTH_SHORT).show();
            }
        });


        TextView Back_favourite = findViewById(R.id.Back_favourite);
        Back_favourite.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // Return to MainActivity
        });



        TextView contact_history_page_2 = findViewById(R.id.contact_history_page_2);
        contact_history_page_2.setOnClickListener(v -> {
            Intent intent = new Intent(contact_favourites.this, contact_history.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });

        TextView contacts_page = findViewById(R.id.contacts_page);
        contacts_page.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        ImageButton direct_call_page_2 = findViewById(R.id.direct_call_page_2);
        direct_call_page_2.setOnClickListener(v -> {
            Intent intent = new Intent(contact_favourites.this, contact_direct_call.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();

        });

        TextView rating_activity_2 = findViewById(R.id.rating_activity_2);
        rating_activity_2.setOnClickListener(v -> {
            Intent intent = new Intent(contact_favourites.this, rating_feedback.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();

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
            // Delay speech recognition to ensure prompt finishes
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say 'call' followed by the contact name");
                try {
                    speechRecognitionLauncher2.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
                    Log.e("MainActivity", "Speech recognition error: " + e.getMessage());
                }
            }, 2000); // 2-second delay for prompt
        });

    }


    // Update checkEmptyState method
    private void checkEmptyState(List<Contact> favoriteContacts) {
        if (favoriteContacts.isEmpty()) {
            emptyFavoritesText.setVisibility(View.VISIBLE);
            favoritesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyFavoritesText.setVisibility(View.GONE);
            favoritesRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void findAndCallContact(String spokenText) {
        if (!spokenText.startsWith("call ")) {
            Toast.makeText(this, "Please say 'call' followed by the contact name", Toast.LENGTH_SHORT).show();
            Log.d("MainActivity", "No 'call' prefix in: " + spokenText);
            return;
        }

        String contactName = spokenText.substring(5).trim(); // Remove "call " (5 chars)
        if (contactName.isEmpty()) {
            Toast.makeText(this, "No contact name provided", Toast.LENGTH_SHORT).show();
            Log.d("MainActivity", "Empty contact name after 'call'");
            return;
        }

        List<Contact> contacts = dbHelper.getAllContacts();
        Contact bestMatch = null;
        int highestScore = 0;
        final int MATCH_THRESHOLD = 80;

        for (Contact contact : contacts) {
            String fullName = contact.getFullName().toLowerCase();
            int score;
            // Check for exact match
            if (fullName.equals(contactName.toLowerCase())) {
                score = 100; // Perfect match
            } else if (fullName.startsWith(contactName.toLowerCase() + " ")) {
                score = 90; // First word match (e.g., "aman" matches "aman sharma")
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
                Log.d("MainActivity", "Calling contact: " + bestMatch.getFullName());
            } else {
                requestContactsPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
            }
        } else {
            Toast.makeText(this, "Contact not found or no phone number", Toast.LENGTH_SHORT).show();
            Log.w("MainActivity", "No matching contact found for: " + contactName);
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


    private void loadFavorites() {
        List<Contact> favoriteContacts = dbHelper.getFavoriteContacts();

        // Check empty state
        checkEmptyState(favoriteContacts);

        favoriteAdapter = new FavoriteAdapter(this, favoriteContacts, contact -> {
            Intent intent = new Intent(this, contact_details.class);
            intent.putExtra("contact_id", contact.getId());
            startActivity(intent);
        }, contact -> {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                if (checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + contact.getPhoneNumber()));
                    startActivity(callIntent);
                } else {
                    favoriteAdapter.setLastClickedContact(contact);
                    requestCallPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
                }
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });
        favoritesRecyclerView.setAdapter(favoriteAdapter);

        // Apply scale-in animation to RecyclerView
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_animation_scale_in);
        favoritesRecyclerView.setLayoutAnimation(animation);
        favoritesRecyclerView.scheduleLayoutAnimation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Contact> favoriteContacts = dbHelper.getFavoriteContacts();

        // Check empty state
        checkEmptyState(favoriteContacts);

        favoriteAdapter.updateData(favoriteContacts);
        // Re-apply animation on resume
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_animation_scale_in);
        favoritesRecyclerView.setLayoutAnimation(animation);
        favoritesRecyclerView.scheduleLayoutAnimation();
    }

}