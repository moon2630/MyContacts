package com.example.mycontacts;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.CallLog;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import me.xdrop.fuzzywuzzy.FuzzySearch;

public class contact_history extends AppCompatActivity {
    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private ActivityResultLauncher<String> requestReadCallLogPermissionLauncher;
    private ActivityResultLauncher<String> requestContactsPermissionLauncher;
    private DatabaseHelper dbHelper;
    private Map<String, Contact> contactCache;
    private ProgressBar progressBar;
    private ContentObserver callLogObserver;
    private TextToSpeech textToSpeech;
    private ActivityResultLauncher<Intent> speechRecognitionLauncher2;

    private boolean isDataLoaded = false; // Add this flag
    private TextView dateRangeTextView;
    private Date startDate = null;
    private Date endDate = null;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());


    private final BroadcastReceiver callReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
                String action = intent.getAction();
                if ("com.example.mycontacts.REFRESH_CALL_HISTORY".equals(action) ||
                        TelephonyManager.ACTION_PHONE_STATE_CHANGED.equals(action) ||
                        "android.intent.action.NEW_OUTGOING_CALL".equals(action)) {
                    String state = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
                    if ((TelephonyManager.EXTRA_STATE_IDLE.equals(state) ||
                            TelephonyManager.EXTRA_STATE_RINGING.equals(state))) {
                        loadCallHistory(); // Refresh RecyclerView for call events
                    }
                }
            }
        }
    };

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_history);

        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));

            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
        dateRangeTextView = findViewById(R.id.Date_range);
        dateRangeTextView.setOnClickListener(v -> showDateRangePicker());
        recyclerView = findViewById(R.id.history_recyclerView);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false; // No drag-and-drop needed
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                HistoryItem item = adapter.getItems().get(position);
                if (item.isHeader()) {
                    adapter.notifyItemChanged(position); // Prevent swipe on headers
                    return;
                }
                CallLogEntry entry = item.getCallLogEntry();
                String rawNumber = entry.getNumber();
                String cleanNumber = rawNumber.replaceAll("[^0-9]", "");
                if (cleanNumber.startsWith("91")) {
                    cleanNumber = cleanNumber.substring(2);
                } else if (cleanNumber.startsWith("+91")) {
                    cleanNumber = cleanNumber.substring(3);
                }
                String dateKey = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(entry.getDate());
                dbHelper.addHiddenCallLog(cleanNumber, entry.getCallType(), dateKey);
                List<HistoryItem> items = new ArrayList<>(adapter.getItems());
                items.remove(position);
                adapter.updateData(items); // Update adapter with new list
                Toast.makeText(contact_history.this, "Call removed", Toast.LENGTH_SHORT).show();
                Log.d("contact_history", "Removed call log at position: " + position + ", Number: " + cleanNumber);
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);

        dbHelper = new DatabaseHelper(this);
        contactCache = new HashMap<>();

        // Initialize ContentObserver
        callLogObserver = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange) {
                super.onChange(selfChange);
                if (ActivityCompat.checkSelfPermission(contact_history.this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
                    loadCallHistory();
                }
            }
        };
        // Initialize ActivityResultLaunchers
        requestReadCallLogPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                if (callLogObserver != null) {
                    getContentResolver().registerContentObserver(CallLog.Calls.CONTENT_URI, true, callLogObserver);
                }
                new LoadCallHistoryTask().execute();
            } else {
                Toast.makeText(this, "Call log permission denied", Toast.LENGTH_SHORT).show();
                adapter.updateData(new ArrayList<>());
            }
        });

        requestContactsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (!isGranted) {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
                Log.w("contact_history", "Call permission denied");
            }
        });

        ActivityResultLauncher<String> requestCallPhonePermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (!isGranted) {
                    }
                });

        // Check permissions and load call logs or request permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
            // Only register observer if permission is granted
            if (callLogObserver != null) {
                getContentResolver().registerContentObserver(CallLog.Calls.CONTENT_URI, true, callLogObserver);
            }
            new LoadCallHistoryTask().execute();
        } else {
            requestReadCallLogPermissionLauncher.launch(Manifest.permission.READ_CALL_LOG);
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestCallPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE);
        }

        TextView Back_history = findViewById(R.id.Back_history);
        Back_history.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // Return to MainActivity
        });

        TextView favourite_contact_page_3 = findViewById(R.id.favourite_contact_page_3);
        favourite_contact_page_3.setOnClickListener(v -> {
            Intent intent = new Intent(contact_history.this, contact_favourites.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });


        TextView rating_activity_2 = findViewById(R.id.rating_activity_2);
        rating_activity_2.setOnClickListener(v -> {
            Intent intent = new Intent(contact_history.this, rating_feedback.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });

        TextView contacts_page_3 = findViewById(R.id.contacts_page_3);
        contacts_page_3.setOnClickListener(v -> {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        ImageButton direct_call_page_3 = findViewById(R.id.direct_call_page_3);
        direct_call_page_3.setOnClickListener(v -> {
            Intent intent = new Intent(contact_history.this, contact_direct_call.class);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent);
            finish();
        });

        speechRecognitionLauncher2 = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).toLowerCase().trim();
                    Log.d("contact_history", "Spoken text: " + spokenText);
                    findAndCallContact(spokenText);
                } else {
                    Toast.makeText(this, "No speech input detected", Toast.LENGTH_SHORT).show();
                }
            }
        });

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(Locale.US);
                Log.d("contact_history", "TextToSpeech initialized");
            } else {
                Log.e("contact_history", "TextToSpeech initialization failed");
            }
        });

        TextView voice_contact_call_3 = findViewById(R.id.voice_contact_call_3);
        voice_contact_call_3.setOnClickListener(v -> {
            textToSpeech.speak("Please speak your calling contact name", TextToSpeech.QUEUE_FLUSH, null, null);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say 'call' followed by the contact name");
                try {
                    speechRecognitionLauncher2.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
                    Log.e("contact_history", "Speech recognition error: " + e.getMessage());
                }
            }, 2000); // 2-second delay for prompt
        });
    }

    private void findAndCallContact(String spokenText) {
        if (!spokenText.startsWith("call ")) {
            Toast.makeText(this, "Please say 'call' followed by the contact name", Toast.LENGTH_SHORT).show();
            Log.d("contact_history", "No 'call' prefix in: " + spokenText);
            return;
        }

        String contactName = spokenText.substring(5).trim(); // Remove "call " (5 chars)
        if (contactName.isEmpty()) {
            Toast.makeText(this, "No contact name provided", Toast.LENGTH_SHORT).show();
            Log.d("contact_history", "Empty contact name after 'call'");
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
                score = 100; // Perfect match
            } else if (fullName.startsWith(contactName.toLowerCase() + " ")) {
                score = 90; // First word match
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
                Log.d("contact_history", "Calling contact: " + bestMatch.getFullName());
            } else {
                requestContactsPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
            }
        } else {
            Toast.makeText(this, "Contact not found or no phone number", Toast.LENGTH_SHORT).show();
            Log.w("contact_history", "No matching contact found for: " + contactName);
        }
    }

    private void loadCallHistory() {
        startDate = null;
        endDate = null;
        dateRangeTextView.setText("Date Range");
        progressBar.setVisibility(View.VISIBLE);
        new LoadCallHistoryTask().execute();
    }

    private void showDateRangePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog startDatePicker = new DatePickerDialog(this, (view, startYear, startMonth, startDayOfMonth) -> {
            Calendar startCal = Calendar.getInstance();
            startCal.set(startYear, startMonth, startDayOfMonth);
            startDate = startCal.getTime();

            DatePickerDialog endDatePicker = new DatePickerDialog(this, (view2, endYear, endMonth, endDayOfMonth) -> {
                Calendar endCal = Calendar.getInstance();
                endCal.set(endYear, endMonth, endDayOfMonth);
                endDate = endCal.getTime();

                if (startDate.after(endDate)) {
                    Toast.makeText(this, "Start date must be before end date", Toast.LENGTH_SHORT).show();
                    return;
                }

                String rangeText = dateFormat.format(startDate) + " - " + dateFormat.format(endDate);
                dateRangeTextView.setText(rangeText);
                loadCallHistoryWithDateRange();

            }, year, month, day);
            endDatePicker.show();
        }, year, month, day);
        startDatePicker.show();
    }

    private void loadCallHistoryWithDateRange() {
        progressBar.setVisibility(View.VISIBLE);
        new LoadCallHistoryTaskWithDateRange().execute();
    }

    private class LoadCallHistoryTaskWithDateRange extends android.os.AsyncTask<Void, Void, List<HistoryItem>> {
        @Override
        protected List<HistoryItem> doInBackground(Void... voids) {
            if (ActivityCompat.checkSelfPermission(contact_history.this, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
                return new ArrayList<>();
            }

            try {
                contactCache.clear();
                List<Contact> allContacts = dbHelper.getAllContacts();
                for (Contact contact : allContacts) {
                    String cleanNumber = contact.getPhoneNumber() != null ? contact.getPhoneNumber().replaceAll("[^0-9]", "") : "";
                    if (!cleanNumber.isEmpty()) {
                        contactCache.put(cleanNumber, contact);
                    }
                }

                Set<String> hiddenCallKeys = dbHelper.getHiddenCallLogKeys();
                Map<String, CallLogEntry> callLogMap = new LinkedHashMap<>();

                // Query with date range filter
                Cursor cursor = getContentResolver().query(
                        CallLog.Calls.CONTENT_URI,
                        null,
                        CallLog.Calls.DATE + " >= ? AND " + CallLog.Calls.DATE + " <= ?",
                        new String[]{String.valueOf(startDate.getTime()), String.valueOf(endDate.getTime() + 86400000)},
                        CallLog.Calls.DATE + " DESC"
                );

                if (cursor != null) {
                    try {
                        int numberIndex = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                        int dateIndex = cursor.getColumnIndex(CallLog.Calls.DATE);
                        int typeIndex = cursor.getColumnIndex(CallLog.Calls.TYPE);
                        while (cursor.moveToNext()) {
                            String number = cursor.getString(numberIndex);
                            if (number == null || number.trim().isEmpty()) continue;
                            long date = cursor.getLong(dateIndex);
                            int callType = cursor.getInt(typeIndex);

                            String cleanNumber = number.replaceAll("[^0-9]", "");
                            if (cleanNumber.isEmpty()) continue;
                            if (cleanNumber.startsWith("91")) {
                                cleanNumber = cleanNumber.substring(2);
                            } else if (cleanNumber.startsWith("+91")) {
                                cleanNumber = cleanNumber.substring(3);
                            }

                            String dateKey = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date(date));
                            String key = cleanNumber + "_" + callType + "_" + dateKey;
                            if (hiddenCallKeys.contains(key)) continue;

                            Contact contact = contactCache.get(cleanNumber);
                            String name = contact != null ? contact.getFullName() : null;
                            String imagePath = contact != null ? contact.getImagePath() : null;

                            CallLogEntry existingEntry = callLogMap.get(key);
                            if (existingEntry != null) {
                                existingEntry.incrementCount();
                                if (date > existingEntry.getDate().getTime()) {
                                    existingEntry.setDate(new Date(date));
                                }
                            } else {
                                CallLogEntry entry = new CallLogEntry(cleanNumber, new Date(date), name, imagePath, callType, 1);
                                callLogMap.put(key, entry);
                            }
                        }
                    } finally {
                        cursor.close();
                    }
                }
                return groupByDate(new ArrayList<>(callLogMap.values()));
            } catch (Exception e) {
                Log.e("CallHistory", "Error: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<HistoryItem> historyItems) {
            progressBar.setVisibility(View.GONE);
            if (historyItems.isEmpty()) {
                Toast.makeText(contact_history.this, "No call records found in this date range", Toast.LENGTH_SHORT).show();
                adapter.updateData(new ArrayList<>());
            } else {
                adapter.updateData(historyItems);
            }
        }
    }

    private List<HistoryItem> groupByDate(List<CallLogEntry> callLogs) {
        List<HistoryItem> historyItems = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        Calendar todayCal = Calendar.getInstance();
        Calendar yesterdayCal = Calendar.getInstance();
        yesterdayCal.add(Calendar.DAY_OF_YEAR, -1);

        String today = dateFormat.format(todayCal.getTime());
        String yesterday = dateFormat.format(yesterdayCal.getTime());

        List<CallLogEntry> todayLogs = new ArrayList<>();
        List<CallLogEntry> yesterdayLogs = new ArrayList<>();
        List<CallLogEntry> olderLogs = new ArrayList<>();

        for (CallLogEntry log : callLogs) {
            String callDate = dateFormat.format(log.getDate());
            if (callDate.equals(today)) {
                todayLogs.add(log);
            } else if (callDate.equals(yesterday)) {
                yesterdayLogs.add(log);
            } else {
                olderLogs.add(log);
            }
        }

        if (!todayLogs.isEmpty()) {
            historyItems.add(new HistoryItem("Today", null));
            for (CallLogEntry log : todayLogs) {
                historyItems.add(new HistoryItem(null, log));
            }
        }
        if (!yesterdayLogs.isEmpty()) {
            historyItems.add(new HistoryItem("Yesterday", null));
            for (CallLogEntry log : yesterdayLogs) {
                historyItems.add(new HistoryItem(null, log));
            }
        }
        if (!olderLogs.isEmpty()) {
            historyItems.add(new HistoryItem("Older", null));
            for (CallLogEntry log : olderLogs) {
                historyItems.add(new HistoryItem(null, log));
            }
        }

        return historyItems;
    }

    public List<CallLogEntry> getDetailedCallLogs(String number, int callType, Date date) {
        List<CallLogEntry> detailedCalls = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return detailedCalls;
        }

        try {
            Cursor cursor = getContentResolver().query(
                    CallLog.Calls.CONTENT_URI,
                    null,
                    CallLog.Calls.NUMBER + " LIKE ? AND " + CallLog.Calls.TYPE + " = ? AND " +
                            CallLog.Calls.DATE + " >= ? AND " + CallLog.Calls.DATE + " <= ?",
                    new String[]{"%" + number, String.valueOf(callType),
                            String.valueOf(date.getTime() - 86400000), // Start of day
                            String.valueOf(date.getTime() + 86400000)}, // End of day
                    CallLog.Calls.DATE + " DESC"
            );

            if (cursor != null) {
                try {
                    int numberIndex = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                    int dateIndex = cursor.getColumnIndex(CallLog.Calls.DATE);
                    int typeIndex = cursor.getColumnIndex(CallLog.Calls.TYPE);
                    while (cursor.moveToNext()) {
                        String rawNumber = cursor.getString(numberIndex);
                        if (rawNumber == null || rawNumber.trim().isEmpty()) continue;
                        long callDate = cursor.getLong(dateIndex);
                        int callTypeEntry = cursor.getInt(typeIndex);

                        String cleanNumber = rawNumber.replaceAll("[^0-9]", "");
                        if (cleanNumber.startsWith("91")) {
                            cleanNumber = cleanNumber.substring(2);
                        } else if (cleanNumber.startsWith("+91")) {
                            cleanNumber = cleanNumber.substring(3);
                        }

                        String dateKey = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date(callDate));
                        if (dbHelper.isCallLogHidden(cleanNumber, callTypeEntry, dateKey)) {
                            continue; // Skip hidden call logs
                        }

                        Contact contact = contactCache.get(cleanNumber);
                        String name = contact != null ? contact.getFullName() : null;
                        String imagePath = contact != null ? contact.getImagePath() : null;

                        CallLogEntry entry = new CallLogEntry(cleanNumber, new Date(callDate), name, imagePath, callTypeEntry, 1);
                        detailedCalls.add(entry);
                    }
                } catch (Exception e) {
                    Log.e("CallHistory", "Error fetching detailed call logs: " + e.getMessage());
                } finally {
                    cursor.close();
                }
            }
        } catch (Exception e) {
            Log.e("CallHistory", "Unexpected error in getDetailedCallLogs: " + e.getMessage());
        }
        return detailedCalls;
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
            if (!isDataLoaded) { // Only load if not already loaded
                new LoadCallHistoryTask().execute();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Remove loadCallHistory() from here to prevent multiple loads
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (callLogObserver != null) {
            try {
                getContentResolver().unregisterContentObserver(callLogObserver);
            } catch (Exception e) {
                Log.e("contact_history", "Error unregistering observer: " + e.getMessage());
            }
        }
        super.onDestroy();
    }

    private class LoadCallHistoryTask extends android.os.AsyncTask<Void, Void, List<HistoryItem>> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // Ensure progress bar is visible before loading
            runOnUiThread(() -> progressBar.setVisibility(View.VISIBLE));
        }

        @Override
        protected List<HistoryItem> doInBackground(Void... voids) {
            if (ActivityCompat.checkSelfPermission(contact_history.this, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
                Log.e("CallHistory", "Permission not granted");
                return new ArrayList<>();
            }

            try {
                contactCache.clear();
                List<Contact> allContacts = dbHelper.getAllContacts();
                for (Contact contact : allContacts) {
                    String cleanNumber = contact.getPhoneNumber() != null ? contact.getPhoneNumber().replaceAll("[^0-9]", "") : "";
                    if (!cleanNumber.isEmpty()) {
                        contactCache.put(cleanNumber, contact);
                    }
                }
                Log.d("CallHistory", "Cached " + contactCache.size() + " contacts");

                Set<String> hiddenCallKeys = dbHelper.getHiddenCallLogKeys();
                Log.d("CallHistory", "Cached " + hiddenCallKeys.size() + " hidden call logs");

                Map<String, CallLogEntry> callLogMap = new LinkedHashMap<>();
                Cursor cursor = getContentResolver().query(
                        CallLog.Calls.CONTENT_URI,
                        null,
                        null,  // No date filter for all logs
                        null,
                        CallLog.Calls.DATE + " DESC"
                );



                if (cursor != null) {
                    try {
                        int numberIndex = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                        int dateIndex = cursor.getColumnIndex(CallLog.Calls.DATE);
                        int typeIndex = cursor.getColumnIndex(CallLog.Calls.TYPE);
                        while (cursor.moveToNext()) {
                            String number = cursor.getString(numberIndex);
                            if (number == null || number.trim().isEmpty()) continue;
                            long date = cursor.getLong(dateIndex);
                            int callType = cursor.getInt(typeIndex);

                            String cleanNumber = number.replaceAll("[^0-9]", "");
                            if (cleanNumber.isEmpty()) {
                                continue;
                            }
                            if (cleanNumber.startsWith("91")) {
                                cleanNumber = cleanNumber.substring(2);
                            } else if (cleanNumber.startsWith("+91")) {
                                cleanNumber = cleanNumber.substring(3);
                            }

                            String dateKey = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date(date));
                            String key = cleanNumber + "_" + callType + "_" + dateKey;
                            if (hiddenCallKeys.contains(key)) {
                                continue;
                            }

                            Contact contact = contactCache.get(cleanNumber);
                            String name = contact != null ? contact.getFullName() : null;
                            String imagePath = contact != null ? contact.getImagePath() : null;

                            CallLogEntry existingEntry = callLogMap.get(key);
                            if (existingEntry != null) {
                                existingEntry.incrementCount();
                                if (date > existingEntry.getDate().getTime()) {
                                    existingEntry.setDate(new Date(date));
                                }
                            } else {
                                CallLogEntry entry = new CallLogEntry(cleanNumber, new Date(date), name, imagePath, callType, 1);
                                callLogMap.put(key, entry);
                            }
                        }
                    } catch (Exception e) {
                        Log.e("CallHistory", "Error processing call log: " + e.getMessage());
                    } finally {
                        cursor.close();
                    }
                }

                return groupByDate(new ArrayList<>(callLogMap.values()));
            } catch (Exception e) {
                Log.e("CallHistory", "Unexpected error: " + e.getMessage());
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<HistoryItem> historyItems) {
            try {
                adapter.updateData(historyItems);
                isDataLoaded = true; // Mark data as loaded
            } catch (Exception e) {
                Log.e("CallHistory", "Error updating adapter: " + e.getMessage());
                Toast.makeText(contact_history.this, "Failed to update call history", Toast.LENGTH_SHORT).show();
            } finally {
                progressBar.setVisibility(View.GONE);
            }
        }
    }
}