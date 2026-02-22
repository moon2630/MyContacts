package com.example.mycontacts;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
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
import java.io.InputStream;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class contact_update extends AppCompatActivity {
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};
    private TextInputEditText nameEditText, surnameEditText, companyEditText, emailEditText, addressEditText, noteEditText, birthdayTextView;
    private TextView editImageButton, removeImageButton;
    private EditText phoneEditText;
    private ShapeableImageView contactImage;
    private AppCompatButton updateButton;
    private DatabaseHelper dbHelper;
    private Contact contact;
    private String newImagePath;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;

    private TextView countryCodeItem,countryCodeItemGet;

    private String initialName, initialSurname, initialPhone, initialCompany, initialEmail, initialAddress, initialBirthday, initialNote, initialCountryCode, initialImagePath;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_update);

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
        nameEditText = findViewById(R.id.update_name);
        surnameEditText = findViewById(R.id.update_Surname);
        phoneEditText = findViewById(R.id.update_phoneNumber);
        companyEditText = findViewById(R.id.update_company);
        emailEditText = findViewById(R.id.update_email);
        addressEditText = findViewById(R.id.update_address);
        birthdayTextView = findViewById(R.id.update_birthday);
        noteEditText = findViewById(R.id.update_note);
        contactImage = findViewById(R.id.update_contact_image);
        updateButton = findViewById(R.id.update_button);
        editImageButton = findViewById(R.id.edit_image);
        removeImageButton = findViewById(R.id.remove_image);

        dbHelper = new DatabaseHelper(this);
        countryCodeItem = findViewById(R.id.get_country_code_item);
        countryCodeItemGet = findViewById(R.id.get_country_code_item_get);
        captureInitialValues();



        countryCodeItem.setText("🇮🇳");

        countryCodeItem.setOnClickListener(v -> {
            String[] countryCodes = {
                    "🇦🇫 Afghanistan — +93", "🇦🇱 Albania — +355", "🇩🇿 Algeria — +213", "🇦🇩 Andorra — +376", "🇦🇴 Angola — +244",
                    "🇦🇬 Antigua & Barbuda — +1", "🇦🇷 Argentina — +54", "🇦🇲 Armenia — +374", "🇦🇺 Australia — +61", "🇦🇹 Austria — +43",
                    "🇦🇿 Azerbaijan — +994", "🇬🇸 Bahamas — +1", "🇧🇭 Bahrain — +973", "🇧🇩 Bangladesh — +880", "🇧🇧 Barbados — +1",
                    "🇧🇾 Belarus — +375", "🇧🇪 Belgium — +32", "🇧🇿 Belize — +501", "🇧🇯 Benin — +229", "🇧🇹 Bhutan — +975",
                    "🇧🇴 Bolivia — +591", "🇧🇦 Bosnia & Herzegovina — +387", "🇧🇼 Botswana — +267", "🇧🇷 Brazil — +55", "🇬🇳 Brunei — +673",
                    "🇧🇬 Bulgaria — +359", "🇬🇫 Burkina Faso — +226", "🇧🇮 Burundi — +257", "🇰🇭 Cambodia — +855", "🇨🇲 Cameroon — +237",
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
                contact.setCountryName(countryName);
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
                contactImage.setImageBitmap(bitmap);
                newImagePath = saveBitmapToStorage(bitmap);
                removeImageButton.setVisibility(View.VISIBLE);
            }
        });

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri imageUri = result.getData().getData();
                try {
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                    if (bitmap != null) {
                        contactImage.setImageBitmap(bitmap);
                        newImagePath = saveBitmapToStorage(bitmap);
                        if (newImagePath != null) {
                            removeImageButton.setVisibility(View.VISIBLE);
                        } else {
                            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
                            setLetterIcon();
                        }
                    } else {
                        Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                        setLetterIcon();
                    }
                } catch (IOException e) {
                    Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                    setLetterIcon();
                }
            }
        });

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


        // Get contact ID
        int contactId = getIntent().getIntExtra("contact_id", -1);
        if (contactId != -1) {
            contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                displayContactDetails();
                setupClickListeners();
            } else {
                Toast.makeText(this, "Contact not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Invalid contact ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void displayContactDetails() {
        nameEditText.setText(contact.getName() != null ? contact.getName() : "");
        surnameEditText.setText(contact.getSurname() != null ? contact.getSurname() : "");
        phoneEditText.setText(contact.getPhoneNumber() != null ? contact.getPhoneNumber() : "");
        companyEditText.setText(contact.getCompany() != null ? contact.getCompany() : "");
        emailEditText.setText(contact.getEmail() != null ? contact.getEmail() : "");
        addressEditText.setText(contact.getAddress() != null ? contact.getAddress() : "");
        birthdayTextView.setText(contact.getBirthday() != null ? contact.getBirthday() : "");
        noteEditText.setText(contact.getNote() != null ? contact.getNote() : "");

        if (countryCodeItemGet != null) {
            String countryCode = contact.getCountryCode() != null && !contact.getCountryCode().isEmpty() ? contact.getCountryCode() : "+91";
            countryCodeItemGet.setText(countryCode);
        } else {
            Log.w("ContactUpdate", "countryCodeItemGet TextView is null");
        }
        String countryName = contact.getCountryName() != null ? contact.getCountryName() : "India";
        String[] countryCodes =  {
                "🇦🇫 Afghanistan — +93", "🇦🇱 Albania — +355", "🇩🇿 Algeria — +213", "🇦🇩 Andorra — +376", "🇦🇴 Angola — +244",
                "🇦🇬 Antigua & Barbuda — +1", "🇦🇷 Argentina — +54", "🇦🇲 Armenia — +374", "🇦🇺 Australia — +61", "🇦🇹 Austria — +43",
                "🇦🇿 Azerbaijan — +994", "🇧🇸 Bahamas — +1", "🇧🇭 Bahrain — +973", "🇧🇩 Bangladesh — +880", "🇧🇧 Barbados — +1",
                "🇧🇾 Belarus — +375", "🇧🇪 Belgium — +32", "🇧🇿 Belize — +501", "🇬🇯 Benin — +229", "🇧🇹 Bhutan — +975",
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
                "🇰🇬 Kyrgyzstan — +996", "🇱🇦 Laos — +856", "🇬🇻 Latvia — +371", "🇱🇧 Lebanon — +961", "🇱🇸 Lesotho — +266",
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
        boolean flagSet = false;
        for (String code : countryCodes) {
            String[] parts = code.split(" — ");
            String flag = parts[0].split(" ")[0];
            String name = parts[0].substring(flag.length()).trim();
            if (name.equals(countryName)) {
                countryCodeItem.setText(flag);
                flagSet = true;
                break;
            }
        }
        if (!flagSet) {
            countryCodeItem.setText("🇮🇳");
        }

        newImagePath = contact.getImagePath();
        if (newImagePath != null && !newImagePath.isEmpty()) {
            try {
                Bitmap bitmap;
                File imageFile = new File(newImagePath);
                if (imageFile.exists()) {
                    bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                } else {
                    InputStream inputStream = getContentResolver().openInputStream(Uri.parse(newImagePath));
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                }
                if (bitmap != null) {
                    contactImage.setImageBitmap(bitmap);
                    removeImageButton.setVisibility(View.VISIBLE);
                } else {
                    setLetterIcon();
                }
            } catch (Exception e) {
                Log.w("ContactUpdate", "Error loading image: " + e.getMessage());
                setLetterIcon();
            }
        } else {
            setLetterIcon();
        }
    }
    private void setLetterIcon() {
        Bitmap letterBitmap = createLetterIcon(contact.getFullName(), contact.getId());
        contactImage.setImageDrawable(new BitmapDrawable(getResources(), letterBitmap));
        removeImageButton.setVisibility(View.GONE);
        newImagePath = null;
    }


    private void setupClickListeners() {

        ConstraintLayout phoneBgChange = findViewById(R.id.phone_bg_change);
        phoneBgChange.setBackgroundResource(R.drawable.edit_text_background);
        TextView textPhoneColour = findViewById(R.id.text_phone_colour);


        editImageButton.setOnClickListener(v -> showImagePickerDialog());

        removeImageButton.setOnClickListener(v -> {
            if (newImagePath != null && !newImagePath.isEmpty()) {
                File oldImage = new File(newImagePath);
                if (oldImage.exists()) {
                    oldImage.delete();
                    Log.d("ContactUpdate", "Deleted image: " + newImagePath);
                }
            }
            setLetterIcon();
            newImagePath = null;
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

        // Update button
        updateButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String surname = surnameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String company = companyEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String address = addressEditText.getText().toString().trim();
            String birthday = birthdayTextView.getText().toString().trim();
            String note = noteEditText.getText().toString().trim();
            String countryCode = countryCodeItemGet.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please enter name and mobile number", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newImagePath != null && !newImagePath.equals(contact.getImagePath()) && contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
                File oldImage = new File(contact.getImagePath());
                if (oldImage.exists()) {
                    oldImage.delete();
                    Log.d("ContactUpdate", "Deleted old image: " + contact.getImagePath());
                }
            }

            contact.setName(name);
            contact.setSurname(surname);
            contact.setPhoneNumber(phone);
            contact.setCompany(company);
            contact.setEmail(email);
            contact.setAddress(address);
            contact.setBirthday(birthday);
            contact.setNote(note);
            contact.setCountryCode(countryCode);
            contact.setImagePath(newImagePath);
            contact.setFavorite(contact.isFavorite());

            if (dbHelper.updateContact(contact)) {
                SharedPreferences prefs = getSharedPreferences("MyContactsPrefs", MODE_PRIVATE);
                if (prefs.getBoolean("csv_enabled", false)) {
                    dbHelper.updateContactInCsv(contact);
                }
                updateHomeScreenShortcut();
                Toast.makeText(this, contact.getFullName() + " updated successfully", Toast.LENGTH_SHORT).show();
                Intent resultIntent = new Intent();
                resultIntent.putExtra("contact_id", contact.getId());
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                Toast.makeText(this, "Error updating contact", Toast.LENGTH_SHORT).show();
            }
        });

        TextView tvBack2 = findViewById(R.id.tvBack3);
        tvBack2.setOnClickListener(v -> {
            if (nameEditText.getText().toString().trim().isEmpty() || phoneEditText.getText().toString().trim().isEmpty()) {
                showConfirmationDialog(
                        "Missing Required Fields",
                        "You must fill in both Name and Phone Number to return to MainActivity.",
                        () -> {}
                );
            } else if (isAnyFieldModified()) {
                showConfirmationDialog(
                        "Discard Changes?",
                        "You have unsaved changes. Are you sure you want to leave without saving?",
                        () -> {
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();
                        }
                );
            } else {
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showConfirmationDialog(
                    "Missing Required Fields",
                    "You must fill in both Name and Phone Number to return to MainActivity.",
                    () -> {}
            );
            return;
        }

        if (isAnyFieldModified()) {
            showConfirmationDialog(
                    "Discard Changes?",
                    "You have unsaved changes. Are you sure you want to leave without saving?",
                    () -> {
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }
            );
            return;
        }

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private boolean isAnyFieldModified() {
        String currentName = nameEditText.getText().toString().trim();
        String currentSurname = surnameEditText.getText().toString().trim();
        String currentPhone = phoneEditText.getText().toString().trim();
        String currentCompany = companyEditText.getText().toString().trim();
        String currentEmail = emailEditText.getText().toString().trim();
        String currentAddress = addressEditText.getText().toString().trim();
        String currentBirthday = birthdayTextView.getText().toString().trim();
        String currentNote = noteEditText.getText().toString().trim();
        String currentCountryCode = countryCodeItemGet.getText().toString().trim();
        String currentImagePath = newImagePath != null ? newImagePath : "";

        return !currentName.equals(initialName) ||
                !currentSurname.equals(initialSurname) ||
                !currentPhone.equals(initialPhone) ||
                !currentCompany.equals(initialCompany) ||
                !currentEmail.equals(initialEmail) ||
                !currentAddress.equals(initialAddress) ||
                !currentBirthday.equals(initialBirthday) ||
                !currentNote.equals(initialNote) ||
                !currentCountryCode.equals(initialCountryCode) ||
                !currentImagePath.equals(initialImagePath);
    }
    private void captureInitialValues() {
        initialName = nameEditText.getText().toString().trim();
        initialSurname = surnameEditText.getText().toString().trim();
        initialPhone = phoneEditText.getText().toString().trim();
        initialCompany = companyEditText.getText().toString().trim();
        initialEmail = emailEditText.getText().toString().trim();
        initialAddress = addressEditText.getText().toString().trim();
        initialBirthday = birthdayTextView.getText().toString().trim();
        initialNote = noteEditText.getText().toString().trim();
        initialCountryCode = countryCodeItemGet.getText().toString().trim();
        initialImagePath = newImagePath != null ? newImagePath : "";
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
        String[] options = {"Camera", "Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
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
            } else {
                Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                galleryLauncher.launch(galleryIntent);
            }
        });
        builder.show();
    }

    private String saveBitmapToStorage(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "contact_" + contact.getId() + "_" + System.currentTimeMillis() + ".png");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
            }
            String path = file.getAbsolutePath();
            Log.d("ContactUpdate", "Saved image to: " + path + ", File exists: " + new File(path).exists());
            return path;
        } catch (IOException e) {
            Log.e("ContactUpdate", "Error saving image: " + e.getMessage());
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void updateHomeScreenShortcut() {
        String shortcutId = "contact_" + contact.getId();
        Intent shortcutIntent = new Intent(getApplicationContext(), contact_details.class);
        shortcutIntent.putExtra("contact_id", contact.getId());
        shortcutIntent.setAction(Intent.ACTION_VIEW);

        Bitmap shortcutBitmap = null;
        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            Bitmap bitmap = BitmapFactory.decodeFile(contact.getImagePath());
            if (bitmap != null) {
                shortcutBitmap = Bitmap.createScaledBitmap(bitmap, 128, 128, false);
            }
        }
        if (shortcutBitmap == null) {
            shortcutBitmap = createLetterIcon(contact.getFullName(), contact.getId());
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ShortcutManager shortcutManager = getSystemService(ShortcutManager.class);
            // Check if shortcut exists
            boolean shortcutExists = false;
            List<ShortcutInfo> shortcuts = shortcutManager.getPinnedShortcuts();
            for (ShortcutInfo info : shortcuts) {
                if (info.getId().equals(shortcutId)) {
                    shortcutExists = true;
                    break;
                }
            }

            if (shortcutExists) {
                // Update existing shortcut
                ShortcutInfo.Builder shortcutBuilder = new ShortcutInfo.Builder(this, shortcutId)
                        .setShortLabel(contact.getFullName())
                        .setIntent(shortcutIntent);
                if (shortcutBitmap != null) {
                    shortcutBuilder.setIcon(Icon.createWithBitmap(shortcutBitmap));
                } else {
                    shortcutBuilder.setIcon(Icon.createWithResource(this, R.mipmap.ic_launcher));
                }
                ShortcutInfo shortcut = shortcutBuilder.build();
                shortcutManager.updateShortcuts(Collections.singletonList(shortcut));
            }
            // Do not prompt to add new shortcut
        } else {
            // For older Android versions, remove old shortcut and add new one if it exists
            Intent removeIntent = new Intent();
            removeIntent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
            removeIntent.putExtra(Intent.EXTRA_SHORTCUT_NAME, contact.getFullName());
            removeIntent.setAction("com.android.launcher.action.UNINSTALL_SHORTCUT");
            sendBroadcast(removeIntent);

            // Add updated shortcut
            Intent addIntent = new Intent();
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_NAME, contact.getFullName());
            if (shortcutBitmap != null) {
                addIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON, shortcutBitmap);
            } else {
                addIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(this, R.mipmap.ic_launcher));
            }
            addIntent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");
            addIntent.putExtra("duplicate", false);
            sendBroadcast(addIntent);
        }
    }

    private Bitmap createLetterIcon(String fullName, int contactId) {
        String initial = (fullName == null || fullName.isEmpty()) ? "?" : fullName.substring(0, 1).toUpperCase();
        int size = 128;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint backgroundPaint = new Paint();
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setColor(COLORS[contactId % COLORS.length]);
        canvas.drawRect(0, 0, size, size, backgroundPaint);
        Paint textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(size * 0.5f);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fontMetrics = textPaint.getFontMetrics();
        float y = (size / 2f) - (fontMetrics.ascent + fontMetrics.descent) / 2f;
        canvas.drawText(initial, size / 2f, y, textPaint);
        return bitmap;
    }
}