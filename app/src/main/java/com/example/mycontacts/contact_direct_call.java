package com.example.mycontacts;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.Manifest;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class contact_direct_call extends AppCompatActivity {

    private EditText dialNumber;
    private RecyclerView recyclerView;
    private DirectCallAdapter adapter;
    private DatabaseHelper dbHelper;
    private ActivityResultLauncher<String> requestCallPermissionLauncher;
    private ActivityResultLauncher<String> requestSmsPermissionLauncher;
    private LinearLayout optionsLayout;
    private TextView createContactOption, sendMessageOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_direct_call);

        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));

            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

        dialNumber = findViewById(R.id.dial_number);
        recyclerView = findViewById(R.id.direct_call_recyclerView);
        optionsLayout = findViewById(R.id.options_layout);
        createContactOption = findViewById(R.id.create_contact_option);
        sendMessageOption = findViewById(R.id.send_message_option);
        dbHelper = new DatabaseHelper(this);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DirectCallAdapter(this, new ArrayList<>(), contact -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + contact.getPhoneNumber()));
                startActivity(callIntent);
            } else {
                requestCallPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
            }
        });
        recyclerView.setAdapter(adapter);

        // Initialize permission launchers
        requestCallPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (!isGranted) {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        });

        requestSmsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                sendMessage();
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        });

        // Number buttons
        TextView backspaceButton = findViewById(R.id.backspace_button);
        backspaceButton.setOnClickListener(v -> {
            String currentText = dialNumber.getText().toString();
            if (!currentText.isEmpty()) {
                dialNumber.setText(currentText.substring(0, currentText.length() - 1));
            }
        });

        LinearLayout button1 = findViewById(R.id.button_1);
        button1.setOnClickListener(v -> dialNumber.append("1"));

        LinearLayout button2 = findViewById(R.id.button_2);
        button2.setOnClickListener(v -> dialNumber.append("2"));

        LinearLayout button3 = findViewById(R.id.button_3);
        button3.setOnClickListener(v -> dialNumber.append("3"));

        LinearLayout button4 = findViewById(R.id.button_4);
        button4.setOnClickListener(v -> dialNumber.append("4"));

        LinearLayout button5 = findViewById(R.id.button_5);
        button5.setOnClickListener(v -> dialNumber.append("5"));

        LinearLayout button6 = findViewById(R.id.button_6);
        button6.setOnClickListener(v -> dialNumber.append("6"));

        LinearLayout button7 = findViewById(R.id.button_7);
        button7.setOnClickListener(v -> dialNumber.append("7"));

        LinearLayout button8 = findViewById(R.id.button_8);
        button8.setOnClickListener(v -> dialNumber.append("8"));

        LinearLayout button9 = findViewById(R.id.button_9);
        button9.setOnClickListener(v -> dialNumber.append("9"));

        LinearLayout button0 = findViewById(R.id.button_0);
        button0.setOnClickListener(v -> dialNumber.append("0"));

        LinearLayout buttonStar = findViewById(R.id.button_star);
        buttonStar.setOnClickListener(v -> {
            dialNumber.append("*");
            Log.d("DirectCall", "ButtonStar: Appended *, Input = " + dialNumber.getText().toString().trim());
        });

        LinearLayout buttonHash = findViewById(R.id.button_hash);
        buttonHash.setOnClickListener(v -> {
            dialNumber.append("#");
            Log.d("DirectCall", "ButtonHash: Appended #, Input = " + dialNumber.getText().toString().trim());
        });
        // Call button
        LinearLayout callButton = findViewById(R.id.call_button);
        callButton.setOnClickListener(v -> {
            String number = dialNumber.getText().toString().trim();
            if (!number.isEmpty()) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + number));
                    startActivity(callIntent);
                } else {
                    requestCallPermissionLauncher.launch(Manifest.permission.CALL_PHONE);
                }
            } else {
                Toast.makeText(this, "Enter a phone number", Toast.LENGTH_SHORT).show();
            }
        });

        // Options click listeners
        createContactOption.setOnClickListener(v -> {
            Intent intent = new Intent(this, create_contact.class);
            intent.putExtra("phone_number", dialNumber.getText().toString().trim());
            startActivity(intent);
        });

        sendMessageOption.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                sendMessage();
            } else {
                requestSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
            }
        });
        dialNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString().trim();
                Log.d("DirectCall", "TextWatcher: Input = " + input);
                String cleanInput = input.replaceAll("[^0-9]", "");
                Log.d("DirectCall", "TextWatcher: Clean Input = " + cleanInput);
                List<Contact> matchingContacts = cleanInput.isEmpty() ? new ArrayList<>() : dbHelper.getContactsByPhonePrefix(cleanInput);
                StringBuilder phones = new StringBuilder();
                for (Contact c : matchingContacts) {
                    phones.append(c.getPhoneNumber() != null ? c.getPhoneNumber() : "null").append(", ");
                }
                Log.d("DirectCall", "TextWatcher: Matching Contacts = " + matchingContacts.size() + ", Phones = " + (phones.length() > 0 ? phones : "none"));
                List<Contact> filteredContacts = new ArrayList<>();
                for (Contact contact : matchingContacts) {
                    String phoneNumber = contact.getPhoneNumber();
                    if (phoneNumber != null) {
                        filteredContacts.add(contact);
                        Log.d("DirectCall", "TextWatcher: Included contact with phone = " + phoneNumber);
                    } else {
                        Log.d("DirectCall", "TextWatcher: Filtered out contact with phone = null");
                    }
                }
                Log.d("DirectCall", "TextWatcher: Filtered Contacts = " + filteredContacts.size());
                adapter.updateData(filteredContacts, cleanInput);
                optionsLayout.setVisibility(cleanInput.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void sendMessage() {
        String number = dialNumber.getText().toString().trim();
        if (!number.isEmpty()) {
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + number));
            try {
                startActivity(smsIntent);
            } catch (Exception e) {
                Toast.makeText(this, "No messaging app found", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Enter a phone number", Toast.LENGTH_SHORT).show();
        }
    }
}