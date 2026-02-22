package com.example.mycontacts;


import android.Manifest;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import me.xdrop.fuzzywuzzy.FuzzySearch;

public class MainActivity extends AppCompatActivity {
    private static final int STORAGE_PERMISSION_CODE = 101;
    private static final int MANAGE_STORAGE_PERMISSION_CODE = 102;
    private static final String CONTACTS_PERMISSION_KEY = "contacts_permission_granted";
    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;
    private ActivityResultLauncher<String> requestContactsPermissionLauncher;
    private ProgressBar progressBar;

    private TextToSpeech textToSpeech;
    private boolean isVoiceSearchActive = false;

    private static final String CONTACTS_IMPORTED_KEY = "contacts_imported";


    private ActivityResultLauncher<Intent> speechRecognitionLauncher;

    private ActivityResultLauncher<Intent> speechRecognitionLauncher2;


    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));
            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

        recyclerView = findViewById(R.id.recyclerView);
        dbHelper = new DatabaseHelper(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        progressBar = findViewById(R.id.progressBar);
        prefs = getSharedPreferences("MyContactsPrefs", MODE_PRIVATE);

        IntentFilter filter = new IntentFilter("com.example.mycontacts.REFRESH_CONTACTS");
        registerReceiver(refreshReceiver, filter);

        Switch csvSwitch1 = findViewById(R.id.csv_switch);
        csvSwitch1.getTrackDrawable().setTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.BLUE, Color.GRAY}
        ));
        csvSwitch1.getThumbDrawable().setTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Color.BLUE, Color.GRAY}
        ));


        requestContactsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                Log.d("MainActivity", "Contacts permission granted");
                prefs.edit().putBoolean(CONTACTS_PERMISSION_KEY, true).apply();
                if (!prefs.getBoolean(CONTACTS_IMPORTED_KEY, false)) {
                    importDeviceContacts();
                    prefs.edit().putBoolean(CONTACTS_IMPORTED_KEY, true).apply();
                }
                loadContacts();
            } else {
                Log.w("MainActivity", "Contacts permission denied");
                Toast.makeText(this, "Contacts permission denied", Toast.LENGTH_SHORT).show();
                loadContacts();
            }
        });

        if (prefs.getBoolean(CONTACTS_PERMISSION_KEY, false) &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            if (!prefs.getBoolean(CONTACTS_IMPORTED_KEY, false)) {
                importDeviceContacts();
                prefs.edit().putBoolean(CONTACTS_IMPORTED_KEY, true).apply();
            }
            loadContacts();
        } else {
            requestContactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
        Switch csvSwitch = findViewById(R.id.csv_switch);
        csvSwitch.setChecked(prefs.getBoolean("csv_enabled", false));
        csvSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (checkStoragePermission()) {
                    prefs.edit().putBoolean("csv_enabled", true).apply();
                    createBackup();
                } else {
                    csvSwitch.setChecked(false);
                    prefs.edit().putBoolean("csv_enabled", false).apply();
                }
            } else {
                prefs.edit().putBoolean("csv_enabled", false).remove("current_backup_file").apply();
            }
        });

        TextView create_contact_page = findViewById(R.id.create_contact_page);
        create_contact_page.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, create_contact.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);

        });

        TextView favourite_contact_page = findViewById(R.id.favourite_contact_page);
        favourite_contact_page.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, contact_favourites.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);
        });

        ImageButton direct_call_page = findViewById(R.id.direct_call_page);
        direct_call_page.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, contact_direct_call.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);

        });

        TextView contact_history_page = findViewById(R.id.contact_history_page);
        contact_history_page.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, contact_history.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);

        });


        TextView rating_activity = findViewById(R.id.rating_activity);
        rating_activity.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, rating_feedback.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);

        });

        TextView add_contact_activity = findViewById(R.id.add_contact_activity);
        add_contact_activity.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, create_contact.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);

        });

        TextView recently_deleted_activity = findViewById(R.id.recently_deleted_activity);
        recently_deleted_activity.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, contact_recentely_deleted.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);

        });




        TextView menuBtn = findViewById(R.id.menu_btn);
        LinearLayout optionLayout = findViewById(R.id.option_layout);

        menuBtn.setOnClickListener(v -> {
            if (optionLayout.getVisibility() == View.GONE) {
                optionLayout.setVisibility(View.VISIBLE);

                // Slide in from right to left
                optionLayout.setTranslationX(optionLayout.getWidth());
                optionLayout.animate()
                        .translationX(0)
                        .setDuration(300)
                        .start();

            } else {
                // Slide out to right
                optionLayout.animate()
                        .translationX(optionLayout.getWidth())
                        .setDuration(500)
                        .withEndAction(() -> optionLayout.setVisibility(View.GONE))
                        .start();
            }
        });



        // Add class-level flag

// Update voice search logic in onCreate
        TextView voiceSearch = findViewById(R.id.voice_search);
        voiceSearch.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a contact name");
            try {
                isVoiceSearchActive = true; // Set flag
                speechRecognitionLauncher.launch(intent);
            } catch (Exception e) {
                isVoiceSearchActive = false; // Reset on error
                Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
                Log.e("MainActivity", "Speech recognition error: " + e.getMessage());
            }
        });

        speechRecognitionLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).trim().toLowerCase();
                    SearchView searchView = findViewById(R.id.search_view);
                    searchView.setQuery(spokenText, false); // Set query
                    Log.d("MainActivity", "Voice search query set: " + spokenText);
                } else {
                    Toast.makeText(this, "No speech input detected", Toast.LENGTH_SHORT).show();
                    isVoiceSearchActive = false; // Reset flag
                }
            } else {
                isVoiceSearchActive = false; // Reset flag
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



        SearchView searchView = findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterContacts(newText.trim().toLowerCase());
                return true;
            }
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Object item = adapter.getItem(position);

                if (item instanceof Contact) {
                    Contact contact = (Contact) item;

                    // First, add to deleted contacts
                    long deletedId = dbHelper.addToDeletedContacts(contact);

                    // Then delete from main contacts
                    boolean deleted = dbHelper.deleteContact(contact.getId());

                    if (deleted && deletedId != -1) {
                        Toast.makeText(MainActivity.this,
                                contact.getFullName() + " moved to Recently Deleted",
                                Toast.LENGTH_SHORT).show();
                        loadContacts(); // Refresh RecyclerView
                        Log.d("MainActivity", "Moved to deleted contacts: " + contact.getFullName());
                    } else {
                        Toast.makeText(MainActivity.this,
                                "Failed to delete " + contact.getFullName(),
                                Toast.LENGTH_SHORT).show();
                        adapter.notifyItemChanged(position); // Restore item if deletion fails
                        Log.e("MainActivity", "Failed to delete contact: " + contact.getFullName());
                    }
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private BroadcastReceiver refreshReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("com.example.mycontacts.REFRESH_CONTACTS".equals(intent.getAction())) {
                loadContacts(); // Refresh the contact list
            }
        }
    };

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
        // Clean up TextToSpeech resources
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }

        // Unregister BroadcastReceiver
        if (refreshReceiver != null) {
            try {
                unregisterReceiver(refreshReceiver);
            } catch (IllegalArgumentException e) {
                // Receiver was not registered, ignore
                Log.d("MainActivity", "Receiver not registered or already unregistered");
            }
        }

        super.onDestroy();
    }
    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, MANAGE_STORAGE_PERMISSION_CODE);
                } catch (Exception e) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                    startActivityForResult(intent, MANAGE_STORAGE_PERMISSION_CODE);
                }
                return false;
            }
            return true;
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
                return false;
            }
            return true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Switch csvSwitch = findViewById(R.id.csv_switch);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                prefs.edit().putBoolean("csv_enabled", true).apply();
                createBackup();
                csvSwitch.setChecked(true);
            } else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
                csvSwitch.setChecked(false);
                prefs.edit().putBoolean("csv_enabled", false).apply();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Switch csvSwitch = findViewById(R.id.csv_switch);
        if (requestCode == MANAGE_STORAGE_PERMISSION_CODE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                prefs.edit().putBoolean("csv_enabled", true).apply();
                createBackup();
                csvSwitch.setChecked(true);
            } else {
                Toast.makeText(this, "Storage access denied", Toast.LENGTH_SHORT).show();
                csvSwitch.setChecked(false);
                prefs.edit().putBoolean("csv_enabled", false).apply();
            }
        }
    }



    @Override
    protected void onResume() {
        super.onResume();
        if (!isVoiceSearchActive) {
            loadContacts();
        }

        // Clear SearchView focus and hide keyboard
        SearchView searchView = findViewById(R.id.search_view);
        searchView.clearFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchView.getWindowToken(), 0);
        }
    }

    private void filterContacts(String query) {
        List<Contact> contacts = dbHelper.getAllContacts();
        List<Contact> filteredContacts;
        if (query.isEmpty()) {
            filteredContacts = contacts;
        } else {
            filteredContacts = contacts.stream()
                    .filter(c -> c.getFullName().toLowerCase().contains(query))
                    .collect(Collectors.toList());
        }
        adapter.updateData(filteredContacts, query); // Pass query for highlighting
        Log.d("MainActivity", "Filtered contacts for query '" + query + "': " + filteredContacts.size());
    }
    private void loadContacts() {
        List<Contact> contacts = dbHelper.getAllContacts();
        for (Contact contact : contacts) {
            Log.d("MainActivity", "Contact: " + contact.getFullName() + ", ImagePath: " + contact.getImagePath());
        }

        if (adapter == null) {
            adapter = new ContactAdapter(this, contacts, contact -> {
                Intent intent = new Intent(MainActivity.this, contact_details.class);
                intent.putExtra("contact_id", contact.getId());
                startActivity(intent);
            }, ""); // Initialize with empty query
            recyclerView.setAdapter(adapter);

            // Animate only on first load (when adapter is null)
            animateContacts();
        } else {
            // Just update data without animation
            adapter.updateData(contacts, "");
        }

        Log.d("MainActivity", "Loaded " + contacts.size() + " contacts into RecyclerView");
    }

    private void animateContacts() {
        // Animate items right to left with sequential delay only on first load
        recyclerView.post(() -> {
            for (int i = 0; i < recyclerView.getChildCount(); i++) {
                View itemView = recyclerView.getChildAt(i);
                int position = recyclerView.getChildAdapterPosition(itemView);
                if (position >= 0) { // Ensure valid position
                    itemView.setTranslationX(itemView.getWidth()); // Start off-screen right
                    itemView.animate()
                            .translationX(0) // Move to original position
                            .setDuration(300) // Animation duration in ms
                            .setStartDelay(i * 100) // Sequential delay based on position
                            .start();
                }
            }
        });
    }    private void importDeviceContacts() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Log.w("MainActivity", "No READ_CONTACTS permission");
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        new ImportContactsTask().execute();
    }

    private class ImportContactsTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            ContentResolver resolver = getContentResolver();
            Cursor cursor = resolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    new String[]{
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                            ContactsContract.CommonDataKinds.Phone.NUMBER,
                            ContactsContract.CommonDataKinds.Phone.PHOTO_URI,
                            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
                    },
                    null,
                    null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );

            if (cursor != null) {
                try {
                    while (cursor.moveToNext()) {
                        String name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                        String number = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));
                        String photoUri = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_URI));
                        String photoThumbnailUri = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI));

                        if (name != null && number != null && !name.trim().isEmpty() && !number.trim().isEmpty()) {
                            String cleanNumber = number.replaceAll("[^0-9]", "");
                            if (cleanNumber.startsWith("91")) {
                                cleanNumber = cleanNumber.substring(2);
                            } else if (cleanNumber.startsWith("+91")) {
                                cleanNumber = cleanNumber.substring(3);
                            }
                            if (cleanNumber.length() < 7) {
                                Log.d("MainActivity", "Skipped invalid number: " + number);
                                continue;
                            }
                            Contact existingContact = dbHelper.getContactByPhone(cleanNumber);
                            if (existingContact == null) {
                                String[] nameParts = name.trim().split("\\s+", 2);
                                String firstName = nameParts[0];
                                String surname = nameParts.length > 1 ? nameParts[1] : "";
                                String finalPhotoUri = photoThumbnailUri != null ? photoThumbnailUri : (photoUri != null ? photoUri : "");
                                if (!finalPhotoUri.isEmpty()) {
                                    try {
                                        InputStream inputStream = resolver.openInputStream(Uri.parse(finalPhotoUri));
                                        if (inputStream != null) {
                                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                                            inputStream.close();
                                            if (bitmap != null) {
                                                File file = new File(getFilesDir(), "contact_" + cleanNumber + "_" + System.currentTimeMillis() + ".png");
                                                try (FileOutputStream fos = new FileOutputStream(file)) {
                                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                                                    fos.flush();
                                                    finalPhotoUri = file.getAbsolutePath();
                                                    Log.d("MainActivity", "Saved contact photo to: " + finalPhotoUri);
                                                } catch (IOException e) {
                                                    Log.w("MainActivity", "Error saving photo: " + e.getMessage());
                                                    finalPhotoUri = "";
                                                }
                                            } else {
                                                finalPhotoUri = "";
                                            }
                                        } else {
                                            finalPhotoUri = "";
                                        }
                                    } catch (Exception e) {
                                        Log.w("MainActivity", "Invalid photo URI for " + name + ": " + e.getMessage());
                                        finalPhotoUri = "";
                                    }
                                }
                                Contact contact = new Contact(0, firstName, surname, cleanNumber, "", "", "", "", "", finalPhotoUri, "", "", false, "","");
                                dbHelper.addContact(contact);
                                Log.d("MainActivity", "Added contact: " + name + ", Number: " + number + ", Photo: " + finalPhotoUri);
                            } else {
                                Log.d("MainActivity", "Contact already exists: " + name + ", Number: " + number);
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("MainActivity", "Error importing contacts: " + e.getMessage());
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error importing contacts", Toast.LENGTH_SHORT).show());
                } finally {
                    cursor.close();
                }
            } else {
                Log.e("MainActivity", "Contacts cursor is null");
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            loadContacts();
            progressBar.setVisibility(View.GONE);
        }
    }
    private void createBackup() {
        try {
            prefs.edit().remove("current_backup_file").apply();
            File backupDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "MyContacts");
            if (!backupDir.exists() && !backupDir.mkdirs()) {
                throw new IOException("Failed to create backup directory");
            }
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "backup_" + timeStamp + ".csv";
            File backupFile = new File(backupDir, fileName);
            prefs.edit().putString("current_backup_file", backupFile.getAbsolutePath()).apply();
            dbHelper.writeAllContactsToCsv();
            Toast.makeText(this, "Backup created: " + fileName, Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, "Backup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("MainActivity", "Backup failed: " + e.getMessage());
        } catch (Exception e) {
            Toast.makeText(this, "Backup failed: Unexpected error", Toast.LENGTH_LONG).show();
            Log.e("MainActivity", "Backup failed: Unexpected error: " + e.getMessage());
        }
    }
}