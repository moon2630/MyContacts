package com.example.mycontacts;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class create_contact extends AppCompatActivity {
    private TextInputEditText nameEditText, surnameEditText, companyEditText, emailEditText, addressEditText, noteEditText,birthdayTextView;

    private EditText phoneEditText;

    private ShapeableImageView profileImage;
    private AppCompatButton saveButton;
    private DatabaseHelper dbHelper;
    private String imagePath;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    private TextView countryCodeItem,countryCodeItemGet;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_contact);

        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(getResources().getColor(R.color.white));
            if (Build.VERSION.SDK_INT >= 23) {
                window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

        nameEditText = findViewById(R.id.add_name);
        surnameEditText = findViewById(R.id.add_Surname);
        phoneEditText = findViewById(R.id.add_phoneNumber);
        companyEditText = findViewById(R.id.add_company);
        emailEditText = findViewById(R.id.add_email);
        addressEditText = findViewById(R.id.add_address);
        birthdayTextView = findViewById(R.id.add_birthday);
        noteEditText = findViewById(R.id.add_note);
        profileImage = findViewById(R.id.profile_image);
        saveButton = findViewById(R.id.save_button);
        dbHelper = new DatabaseHelper(this);
         countryCodeItem = findViewById(R.id.country_code_item);
         countryCodeItemGet = findViewById(R.id.country_code_item_get);


        ConstraintLayout phoneBgChange = findViewById(R.id.phone_bg_change);
        phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
        TextView textPhoneColour = findViewById(R.id.text_phone_colour);


        TextView add_image=findViewById(R.id.add_image);

        add_image.setOnClickListener(v -> showImagePickerDialog());

        if (getIntent().hasExtra("phone_number")) {
            phoneEditText.setText(getIntent().getStringExtra("phone_number"));
        }



        countryCodeItem.setText("🇮🇳");

        countryCodeItem.setOnClickListener(v -> {
            String[] countryCodes = {
                    "🇦🇫 Afghanistan — +93", "🇦🇱 Albania — +355", "🇩🇿 Algeria — +213", "🇦🇩 Andorra — +376", "🇦🇴 Angola — +244",
                    "🇦🇬 Antigua & Barbuda — +1", "🇦🇷 Argentina — +54", "🇦🇲 Armenia — +374", "🇦🇺 Australia — +61", "🇦🇹 Austria — +43",
                    "🇦🇿 Azerbaijan — +994", "🇧🇸 Bahamas — +1", "🇧🇭 Bahrain — +973", "🇧🇩 Bangladesh — +880", "🇧🇧 Barbados — +1",
                    "🇧🇾 Belarus — +375", "🇧🇪 Belgium — +32", "🇧🇿 Belize — +501", "🇧🇯 Benin — +229", "🇧🇹 Bhutan — +975",
                    "🇧🇴 Bolivia — +591", "🇧🇦 Bosnia & Herzegovina — +387", "🇧🇼 Botswana — +267", "🇧🇷 Brazil — +55", "🇧🇳 Brunei — +673",
                    "🇧🇬 Bulgaria — +359", "🇧🇫 Burkina Faso — +226", "🇧🇮 Burundi — +257", "🇰🇭 Cambodia — +855", "🇨🇲 Cameroon — +237",
                    "🇨🇦 Canada — +1", "🇨🇻 Cape Verde — +238", "🇨🇫 Central African Republic — +236", "🇹🇩 Chad — +235", "🇨🇱 Chile — +56",
                    "🇨🇳 China — +86", "🇨🇴 Colombia — +57", "🇰🇲 Comoros — +269", "🇨🇷 Costa Rica — +506", "🇭🇷 Croatia — +385",
                    "🇨🇺 Cuba — +53", "🇨🇾 Cyprus — +357", "🇨🇿 Czech Republic — +420", "🇨🇩 DR Congo — +243", "🇩🇰 Denmark — +45",
                    "🇩🇯 Djibouti — +253", "🇩🇲 Dominica — +1", "🇩🇴 Dominican Republic — +1", "🇪🇨 Ecuador — +593", "🇪🇬 Egypt — +20",
                    "🇸🇻 El Salvador — +503", "🇬🇶 Equatorial Guinea — +240", "🇪🇷 Eritrea — +291", "🇪🇪 Estonia — +372", "🇸🇿 Eswatini — +268",
                    "🇪🇹 Ethiopia — +251", "🇫🇯 Fiji — +679", "🇫🇮 Finland — +358", "🇫🇷 France — +33", "🇬🇦 Gabon — +241",
                    "🇬🇲 Gambia — +220", "🇬🇪 Georgia — +995", "🇩🇪 Germany — +49", "🇬🇭 Ghana — +233", "🇬🇷 Greece — +30",
                    "🇬🇩 Grenada — +1", "🇬🇹 Guatemala — +502", "🇬🇳 Guinea — +224", "🇬🇼 Guinea-Bissau — +245", "🇬🇾 Guyana — +592",
                    "🇭🇹 Haiti — +509", "🇭🇳 Honduras — +504", "🇭🇺 Hungary — +36", "🇮🇸 Iceland — +354", "🇮🇳 India — +91",
                    "🇮🇩 Indonesia — +62", "🇮🇷 Iran — +98", "🇮🇶 Iraq — +964", "🇮🇪 Ireland — +353", "🇮🇱 Israel — +972",
                    "🇮🇹 Italy — +39", "🇯🇲 Jamaica — +1", "🇯🇵 Japan — +81", "🇯🇴 Jordan — +962", "🇰🇿 Kazakhstan — +7",
                    "🇰🇪 Kenya — +254", "🇰🇮 Kiribati — +686", "🇰🇵 North Korea — +850", "🇰🇷 South Korea — +82", "🇰🇼 Kuwait — +965",
                    "🇰🇬 Kyrgyzstan — +996", "🇱🇦 Laos — +856", "🇱🇻 Latvia — +371", "🇱🇧 Lebanon — +961", "🇱🇸 Lesotho — +266",
                    "🇱🇷 Liberia — +231", "🇱🇾 Libya — +218", "🇱🇮 Liechtenstein — +423", "🇱🇹 Lithuania — +370", "🇱🇺 Luxembourg — +352",
                    "🇲🇬 Madagascar — +261", "🇲🇼 Malawi — +265", "🇲🇾 Malaysia — +60", "🇲🇻 Maldives — +960", "🇲🇱 Mali — +223",
                    "🇲🇹 Malta — +356", "🇲🇭 Marshall Islands — +692", "🇲🇷 Mauritania — +222", "🇲🇺 Mauritius — +230", "🇲🇽 Mexico — +52",
                    "🇫🇲 Micronesia — +691", "🇲🇩 Moldova — +373", "🇲🇨 Monaco — +377", "🇲🇳 Mongolia — +976", "🇲🇪 Montenegro — +382",
                    "🇲🇦 Morocco — +212", "🇲🇿 Mozambique — +258", "🇲🇲 Myanmar — +95", "🇳🇦 Namibia — +264", "🇳🇷 Nauru — +674",
                    "🇳🇵 Nepal — +977", "🇳🇱 Netherlands — +31", "🇳🇿 New Zealand — +64", "🇳🇮 Nicaragua — +505", "🇳🇪 Niger — +227",
                    "🇳🇬 Nigeria — +234", "🇲🇰 North Macedonia — +389", "🇳🇴 Norway — +47", "🇴🇲 Oman — +968", "🇵🇰 Pakistan — +92",
                    "🇵🇼 Palau — +680", "🇵🇸 Palestine — +970", "🇵🇦 Panama — +507", "🇵🇬 Papua New Guinea — +675", "🇵🇾 Paraguay — +595",
                    "🇵🇪 Peru — +51", "🇵🇭 Philippines — +63", "🇵🇱 Poland — +48", "🇵🇹 Portugal — +351", "🇶🇦 Qatar — +974",
                    "🇷🇴 Romania — +40", "🇷🇺 Russia — +7", "🇷🇼 Rwanda — +250", "🇰🇳 Saint Kitts & Nevis — +1", "🇱🇨 Saint Lucia — +1",
                    "🇻🇨 Saint Vincent & the Grenadines — +1", "🇼🇸 Samoa — +685", "🇸🇲 San Marino — +378", "🇸🇦 Saudi Arabia — +966",
                    "🇸🇳 Senegal — +221", "🇷🇸 Serbia — +381", "🇸🇨 Seychelles — +248", "🇸🇱 Sierra Leone — +232", "🇸🇬 Singapore — +65",
                    "🇸🇰 Slovakia — +421", "🇸🇮 Slovenia — +386", "🇸🇧 Solomon Islands — +677", "🇸🇴 Somalia — +252", "🇿🇦 South Africa — +27",
                    "🇪🇸 Spain — +34", "🇱🇰 Sri Lanka — +94", "🇸🇩 Sudan — +249", "🇸🇷 Suriname — +597", "🇸🇪 Sweden — +46",
                    "🇨🇭 Switzerland — +41", "🇸🇾 Syria — +963", "🇹🇼 Taiwan — +886", "🇹🇯 Tajikistan — +992", "🇹🇿 Tanzania — +255",
                    "🇹🇭 Thailand — +66", "🇹🇱 Timor-Leste — +670", "🇹🇬 Togo — +228", "🇹🇴 Tonga — +676", "🇹🇹 Trinidad & Tobago — +1",
                    "🇹🇳 Tunisia — +216", "🇹🇷 Turkey — +90", "🇹🇲 Turkmenistan — +993", "🇹🇻 Tuvalu — +688", "🇺🇬 Uganda — +256",
                    "🇺🇦 Ukraine — +380", "🇦🇪 UAE — +971", "🇬🇧 United Kingdom — +44", "🇺🇸 United States & Canada — +1", "🇺🇾 Uruguay — +598",
                    "🇺🇿 Uzbekistan — +998", "🇻🇺 Vanuatu — +678", "🇻🇦 Vatican City — +379", "🇻🇪 Venezuela — +58", "🇻🇳 Vietnam — +84",
                    "🇾🇪 Yemen — +967", "🇿🇲 Zambia — +260", "🇿🇼 Zimbabwe — +263"
            };
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);
            TextView titleView = new TextView(this);
            titleView.setText("Select Country Code");
            titleView.setTypeface(customFont, Typeface.BOLD);
            titleView.setTextSize(20);
            titleView.setPadding(40, 50, 40, 10);
            titleView.setTextColor(Color.BLACK);
            builder.setCustomTitle(titleView);
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.item_country_code, R.id.countryCodeText, countryCodes) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView textView = view.findViewById(R.id.countryCodeText);
                    textView.setTypeface(customFont);
                    return view;
                }
            };
            builder.setAdapter(adapter, (dialog, which) -> {
                String selected = countryCodes[which];
                String flag = selected.split(" ")[0];
                String code = selected.split(" — ")[1];
                String countryName = selected.split(" — ")[0].substring(flag.length()).trim();
                countryCodeItem.setText(flag);
                countryCodeItemGet.setText(code);
                // Store countryName in a temporary variable or SharedPreferences if needed
                getSharedPreferences("TempContact", MODE_PRIVATE).edit().putString("tempCountryName", countryName).apply();
            });
            builder.setNegativeButton("Cancel", (dialog2, which) -> dialog2.dismiss());
            AlertDialog dialog = builder.create();
            dialog.setOnShowListener(d -> {
                Button cancelButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                if (cancelButton != null) {
                    cancelButton.setTypeface(customFont, Typeface.BOLD);
                    cancelButton.setTextSize(18);
                    cancelButton.setTextColor(Color.RED);
                }
            });
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
            dialog.show();
        });


        // Initialize activity result launchers
        cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                profileImage.setImageBitmap(bitmap);
                imagePath = saveBitmapToStorage(bitmap);
            }
        });

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri imageUri = result.getData().getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    profileImage.setImageBitmap(bitmap);
                    imagePath = saveBitmapToStorage(bitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        // Initialize permission launcher for camera
        requestCameraPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                    cameraLauncher.launch(cameraIntent);
                } else {
                    Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        });





        birthdayTextView.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.US, "%02d/%02d/%d", dayOfMonth, month + 1, year);
                        birthdayTextView.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });
        birthdayTextView.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });

        phoneEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background_blue);
            textPhoneColour.setTextColor(Color.BLUE);
        });
        phoneEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background_blue);
                textPhoneColour.setTextColor(Color.BLUE);
            }
        });

        nameEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));

        });
        nameEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });
        surnameEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
        });
        surnameEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });
        companyEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
        });
        companyEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });
        emailEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
        });
        emailEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });
        addressEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
        });
        addressEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });
        noteEditText.setOnClickListener(v -> {
            phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
            textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
        });
        noteEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
                textPhoneColour.setTextColor(ContextCompat.getColor(v.getContext(), R.color.GRAY));
            }
        });

        saveButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String surname = surnameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String company = companyEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String address = addressEditText.getText().toString().trim();
            String birthday = birthdayTextView.getText().toString().trim();
            String note = noteEditText.getText().toString().trim();
            String countryCode = countryCodeItemGet.getText().toString().trim();
            String countryName = getSharedPreferences("TempContact", MODE_PRIVATE).getString("tempCountryName", "India");

            if (name.isEmpty() && phone.isEmpty()) {
                Toast.makeText(this, "Please enter name and mobile number", Toast.LENGTH_SHORT).show();
                return;
            } else if (name.isEmpty()) {
                Toast.makeText(this, "Please enter name", Toast.LENGTH_SHORT).show();
                return;
            } else if (phone.isEmpty()) {
                Toast.makeText(this, "Please enter mobile number", Toast.LENGTH_SHORT).show();
                return;
            }

            String saveDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            Contact contact = new Contact(0, name, surname, phone, company, email, address, birthday, note, imagePath, saveDate, null, false, countryCode, countryName);
            long insertId = dbHelper.addContact(contact);
            if (insertId != -1) {
                Contact savedContact = dbHelper.getContactById((int) insertId);
                if (savedContact != null) {
                    SharedPreferences prefs = getSharedPreferences("MyContactsPrefs", MODE_PRIVATE);
                    if (prefs.getBoolean("csv_enabled", false)) {
                        dbHelper.appendContactToCsv(savedContact);
                    }
                    getSharedPreferences("TempContact", MODE_PRIVATE).edit().remove("tempCountryName").apply();
                    Toast.makeText(this, (name + (surname.isEmpty() ? "" : " " + surname)) + " saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error retrieving saved contact", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Error saving contact", Toast.LENGTH_SHORT).show();
            }
        });

        TextView tvBack2 = findViewById(R.id.tvBack2);
        tvBack2.setOnClickListener(v -> {
            if (!nameEditText.getText().toString().trim().isEmpty() ||
                    !surnameEditText.getText().toString().trim().isEmpty() ||
                    !phoneEditText.getText().toString().trim().isEmpty() ||
                    !companyEditText.getText().toString().trim().isEmpty() ||
                    !emailEditText.getText().toString().trim().isEmpty() ||
                    !addressEditText.getText().toString().trim().isEmpty() ||
                    !birthdayTextView.getText().toString().trim().isEmpty() ||
                    !noteEditText.getText().toString().trim().isEmpty()) {
                showConfirmationDialog(
                        "Discard Contact?",
                        "You have started creating a contact. Do you want to discard your changes and go back?",
                        () -> {
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();
                });
            } else {
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (!nameEditText.getText().toString().trim().isEmpty() ||
                !surnameEditText.getText().toString().trim().isEmpty() ||
                !phoneEditText.getText().toString().trim().isEmpty() ||
                !companyEditText.getText().toString().trim().isEmpty() ||
                !emailEditText.getText().toString().trim().isEmpty() ||
                !addressEditText.getText().toString().trim().isEmpty() ||
                !birthdayTextView.getText().toString().trim().isEmpty() ||
                !noteEditText.getText().toString().trim().isEmpty()) {
            showConfirmationDialog(
                    "Discard Contact?",
                    "You have started creating a contact. Do you want to discard your changes and go back?",
                    () -> {

                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
            });
        } else {
            super.onBackPressed();
        }

    }



    private void showConfirmationDialog(String titleText, String messageText, Runnable onConfirm) {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        dialogLayout.setPadding(50, 50, 50, 35);

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTypeface(ResourcesCompat.getFont(this, R.font.caudex), Typeface.BOLD);
        title.setPadding(0, 0, 10, 20);
        title.setTextSize(22);
        title.setTextColor(getResources().getColor(android.R.color.black));

        TextView message = new TextView(this);
        message.setText(messageText);
        message.setTypeface(ResourcesCompat.getFont(this, R.font.caudex));
        message.setTextSize(16);
        message.setPadding(0, 10, 0, 0);
        message.setTextColor(getResources().getColor(android.R.color.black));

        dialogLayout.addView(title);
        dialogLayout.addView(message);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogLayout)
                .setPositiveButton("OK", (d, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85), // 90% of screen width
                    ViewGroup.LayoutParams.WRAP_CONTENT // Height: wrap content
            );

            // Set dialog background and button text colors
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.BLUE);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);

            Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTypeface(customFont, Typeface.BOLD);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTypeface(customFont, Typeface.BOLD);
        }
    }


    private void showImagePickerDialog() {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        dialogLayout.setPadding(50, 50, 50, 35);

        TextView title = new TextView(this);
        title.setText("Select Image Source");
        title.setTypeface(ResourcesCompat.getFont(this, R.font.caudex), Typeface.BOLD);
        title.setPadding(0, 0, 0, 20);
        title.setTextSize(22);
        title.setTextColor(getResources().getColor(android.R.color.black));

        Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);


        // Camera Button
        Button cameraButton = new Button(this);
        cameraButton.setText("Camera");
        cameraButton.setTypeface(customFont, Typeface.BOLD); // Bold
        cameraButton.setTextSize(17); // Text size
        cameraButton.setBackgroundColor(Color.TRANSPARENT);
        cameraButton.setTextColor(Color.BLACK); // Black text
        cameraButton.setAllCaps(false);
        cameraButton.setPadding(0, 20, 0, 20);
        cameraButton.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START); // Align start
        cameraButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Gallery Button
        Button galleryButton = new Button(this);
        galleryButton.setText("Gallery");
        galleryButton.setTypeface(customFont, Typeface.BOLD); // Bold
        galleryButton.setTextSize(17); // Text size
        galleryButton.setBackgroundColor(Color.TRANSPARENT);
        galleryButton.setTextColor(Color.BLACK); // Black text
        galleryButton.setAllCaps(false);
        galleryButton.setPadding(0, 20, 0, 10);
        galleryButton.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START); // Align start
        galleryButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        dialogLayout.addView(title);
        dialogLayout.addView(cameraButton);
        dialogLayout.addView(galleryButton);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogLayout)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (negativeButton != null) {
                negativeButton.setTextColor(Color.RED);
                negativeButton.setTextSize(18); // Text size

                negativeButton.setTypeface(ResourcesCompat.getFont(this, R.font.caudex), Typeface.BOLD);
            }
        }

        // Camera action
        cameraButton.setOnClickListener(v -> {
            dialog.dismiss();
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                    cameraLauncher.launch(cameraIntent);
                } else {
                    Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        // Gallery action
        galleryButton.setOnClickListener(v -> {
            dialog.dismiss();
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(galleryIntent);
        });
    }


    private String saveBitmapToStorage(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "contact_" + System.currentTimeMillis() + ".png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}