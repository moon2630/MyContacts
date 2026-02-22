package com.example.mycontacts;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.provider.CalendarContract;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.animation.TranslateAnimation;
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
import android.graphics.drawable.Icon;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.animation.Animation;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class contact_details extends AppCompatActivity {
    // Colors for the background of the initial letter (same as ContactAdapter.java)
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};
    private ShapeableImageView contactImage;
    private TextView fullNameTextView, aboutNameTextView, phoneTextView, companyTextView, emailTextView,
            addressTextView, birthdayTextView, noteTextView, saveDateTextView, delete_contact, contact_update_page,
            shareContact,addContactHomeScreen;
    private LinearLayout contactCall, contactMessage, contactWhatsAppMessage;
    private DatabaseHelper dbHelper;
    private Contact contact;
    private ActivityResultLauncher<String> requestCallPermissionLauncher;
    private ActivityResultLauncher<String> requestWriteContactsPermissionLauncher;
    private ImageView favoriteIcon;

    private FusedLocationProviderClient fusedLocationClient;
    private ActivityResultLauncher<String> requestLocationPermissionLauncher;
    private ActivityResultLauncher<Intent> locationSettingsLauncher;
    private TextView numberCountryCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_details);

        // Initialize views
        contactImage = findViewById(R.id.contact_image);
        fullNameTextView = findViewById(R.id.get_Full_name);
        aboutNameTextView = findViewById(R.id.get_about_name);
        phoneTextView = findViewById(R.id.get_phoneNumber);
        companyTextView = findViewById(R.id.get_company);
        emailTextView = findViewById(R.id.get_email);
        addressTextView = findViewById(R.id.get_address);
        birthdayTextView = findViewById(R.id.get_birthday);
        noteTextView = findViewById(R.id.get_note);
        saveDateTextView = findViewById(R.id.date_contact);
        delete_contact = findViewById(R.id.delete_contact);
        shareContact = findViewById(R.id.share_contact);
        addContactHomeScreen = findViewById(R.id.add_contact_homeScreen);
        contactCall = findViewById(R.id.contact_call);
        contactMessage = findViewById(R.id.contact_message);
        contactWhatsAppMessage = findViewById(R.id.contact_whatsapp_message);
        contact_update_page = findViewById(R.id.contact_update_page);
        dbHelper = new DatabaseHelper(this);
        ConstraintLayout topLayout = findViewById(R.id.top_layout_animation);
        LinearLayout bottomLayout = findViewById(R.id.bottom_layout_animation);
        numberCountryCode = findViewById(R.id.number_country_code);




        bottomLayout.setVisibility(View.INVISIBLE);

        topLayout.post(() -> {
            // Animate top layout
            topLayout.setTranslationY(-topLayout.getHeight());
            topLayout.animate()
                    .translationY(0)
                    .setDuration(600)
                    .withEndAction(() -> {
                        // After top animation, animate bottom layout
                        bottomLayout.setVisibility(View.VISIBLE);
                        bottomLayout.setTranslationY(bottomLayout.getHeight());
                        bottomLayout.animate()
                                .translationY(0)
                                .setDuration(600)
                                .start();
                    })
                    .start();
        });


        favoriteIcon = findViewById(R.id.favorite_icon);

        favoriteIcon.setOnClickListener(v -> {
            boolean newFavoriteStatus = !contact.isFavorite();
            contact.setFavorite(newFavoriteStatus);
            if (dbHelper.toggleFavorite(contact.getId(), newFavoriteStatus)) {
                favoriteIcon.setImageResource(newFavoriteStatus ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
                Toast.makeText(this, contact.getFullName() + (newFavoriteStatus ? " added to favorites" : " removed from favorites"), Toast.LENGTH_SHORT).show();
            } else {
                contact.setFavorite(!newFavoriteStatus); // Revert on failure
                Toast.makeText(this, "Error updating favorite status", Toast.LENGTH_SHORT).show();
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestLocationPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                shareCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        });
        locationSettingsLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                shareCurrentLocation();
            } else {
                Toast.makeText(this, "Location not enabled", Toast.LENGTH_SHORT).show();
            }
        });


        TextView tvBack = findViewById(R.id.tvBack);
        tvBack.setOnClickListener(v -> {

            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });






        LinearLayout contact_share_my_location = findViewById(R.id.contact_share_my_location);
        contact_share_my_location.setOnClickListener(v -> {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                if (!isLocationEnabled()) {
                    Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    locationSettingsLauncher.launch(intent);
                    Toast.makeText(this, "Please enable location services", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    showShareOptionsDialog();
                } else {
                    requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                }
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize permission launcher for WRITE_CONTACTS
        requestWriteContactsPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                addToDeviceContacts();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        });

        // Get contact ID from intent and initialize contact
        int contactId = getIntent().getIntExtra("contact_id", -1);
        if (contactId != -1) {
            contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                // Set favorite icon after contact is initialized
                favoriteIcon.setImageResource(contact.isFavorite() ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
                favoriteIcon.setOnClickListener(v -> {
                    boolean newFavoriteStatus = !contact.isFavorite();
                    contact.setFavorite(newFavoriteStatus);
                    if (dbHelper.updateContact(contact)) {
                        favoriteIcon.setImageResource(newFavoriteStatus ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
                        Toast.makeText(this, contact.getFullName() + (newFavoriteStatus ? " added to favorites" : " removed from favorites"), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Error updating favorite status", Toast.LENGTH_SHORT).show();
                    }
                });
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


    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }


    private void shareCurrentLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            locationSettingsLauncher.launch(intent);
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                String mapsLink = String.format(Locale.US, "https://maps.google.com/?q=%f,%f", location.getLatitude(), location.getLongitude());
                Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
                smsIntent.setData(Uri.parse("smsto:" + contact.getPhoneNumber()));
                smsIntent.putExtra("sms_body", "My current location: " + mapsLink);
                try {
                    startActivity(smsIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "No SMS app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error getting location", Toast.LENGTH_SHORT).show();
        });
    }


    @SuppressLint("MissingPermission")
    private void showShareOptionsDialog() {
        String[] options = {
                "WhatsApp", "SMS", "Email", "Instagram",
                "Snapchat", "Facebook Messenger", "Bluetooth", "Google Drive"
        };

        int[] icons = {
                R.drawable.vector_whatsapp2,
                R.drawable.vector_message30,
                R.drawable.vector_email30,
                R.drawable.vector_instagram30,
                R.drawable.vector_snapchat,
                R.drawable.vector_messenger,
                R.drawable.vector_bluetooth,
                R.drawable.vector_drive
        };

        Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);

        ShareOptionAdapter adapter = new ShareOptionAdapter(this, options, icons, customFont);

        // Custom title
        TextView customTitle = new TextView(this);
        customTitle.setText("Share Location Via");
        customTitle.setTypeface(customFont, Typeface.BOLD);
        customTitle.setTextSize(22);
        customTitle.setTextColor(Color.BLACK);
        customTitle.setPadding(50, 50, 50, 30);
        customTitle.setGravity(Gravity.START);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCustomTitle(customTitle);
        builder.setAdapter(adapter, (dialogInterface, which) -> {
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    String mapsLink = String.format("https://maps.google.com/?q=%f,%f",
                            location.getLatitude(), location.getLongitude());
                    String shareText = "My current location: " + mapsLink;
                    Intent shareIntent;

                    switch (which) {
                        case 0: // WhatsApp
                            try {
                                String phoneNumber = contact.getPhoneNumber().replaceAll("[^0-9]", "");
                                if (!phoneNumber.startsWith("+")) phoneNumber = "+91" + phoneNumber;
                                String url = "https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(shareText);
                                shareIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                startActivity(shareIntent);
                            } catch (Exception e) {
                                Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 1: // SMS
                            shareIntent = new Intent(Intent.ACTION_SENDTO);
                            shareIntent.setData(Uri.parse("smsto:" + contact.getPhoneNumber()));
                            shareIntent.putExtra("sms_body", shareText);
                            try {
                                startActivity(shareIntent);
                            } catch (Exception e) {
                                Toast.makeText(this, "No SMS app found", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 2: // Email
                            shareIntent = new Intent(Intent.ACTION_SENDTO);
                            shareIntent.setData(Uri.parse("mailto:"));
                            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Current Location");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            try {
                                startActivity(Intent.createChooser(shareIntent, "Send Email"));
                            } catch (Exception e) {
                                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 3: // Instagram
                        case 4: // Snapchat
                            shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            String packageName = which == 3 ? "com.instagram.android" : "com.snapchat.android";
                            shareIntent.setPackage(packageName);
                            try {
                                startActivity(shareIntent);
                            } catch (Exception e) {
                                Toast.makeText(this, (which == 3 ? "Instagram" : "Snapchat") + " not installed", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 5: // Facebook Messenger
                            shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            shareIntent.setPackage("com.facebook.orca");
                            try {
                                startActivity(shareIntent);
                            } catch (Exception e) {
                                Toast.makeText(this, "Facebook Messenger not installed", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 6: // Bluetooth
                            shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            shareIntent.setPackage("com.android.bluetooth");
                            try {
                                startActivity(Intent.createChooser(shareIntent, "Share via Bluetooth"));
                            } catch (Exception e) {
                                Toast.makeText(this, "Bluetooth sharing not available", Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case 7: // Google Drive
                            shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            shareIntent.setPackage("com.google.android.apps.docs");
                            try {
                                startActivity(Intent.createChooser(shareIntent, "Share via Google Drive"));
                            } catch (Exception e) {
                                Toast.makeText(this, "Google Drive not installed", Toast.LENGTH_SHORT).show();
                            }
                            break;
                    }
                } else {
                    Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Error getting location", Toast.LENGTH_SHORT).show();
            });
        });

        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }


        Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (negativeButton != null && customFont != null) {
            negativeButton.setTypeface(customFont, Typeface.BOLD);
            negativeButton.setTextColor(Color.RED);
        }
    }




    private void displayContactDetails() {
        fullNameTextView.setText(contact.getFullName());
        aboutNameTextView.setText(contact.getName() != null ? contact.getName() : "");
        phoneTextView.setText(contact.getPhoneNumber() != null ? contact.getPhoneNumber() : "");
        companyTextView.setText(contact.getCompany() != null ? contact.getCompany() : "");
        emailTextView.setText(contact.getEmail() != null ? contact.getEmail() : "");
        addressTextView.setText(contact.getAddress() != null ? contact.getAddress() : "");
        birthdayTextView.setText(contact.getBirthday() != null ? contact.getBirthday() : "");
        noteTextView.setText(contact.getNote() != null ? contact.getNote() : "");


        if (numberCountryCode != null) {
            String countryCode = contact.getCountryCode() != null && !contact.getCountryCode().isEmpty() ? contact.getCountryCode() : "+91";
            numberCountryCode.setText(countryCode);
        } else {
            Log.w("ContactDetails", "numberCountryCode TextView is null");
        }
        if (contact.getSaveDate() != null && !contact.getSaveDate().isEmpty()) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = inputFormat.parse(contact.getSaveDate());
                saveDateTextView.setText(outputFormat.format(date));
            } catch (Exception e) {
                saveDateTextView.setText("");
            }
        } else {
            saveDateTextView.setText("");
        }

        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            try {
                Bitmap bitmap;
                File imageFile = new File(contact.getImagePath());
                if (imageFile.exists()) {
                    bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                } else {
                    InputStream inputStream = getContentResolver().openInputStream(Uri.parse(contact.getImagePath()));
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                }

                if (bitmap != null) {
                    contactImage.setImageBitmap(bitmap);
                    Log.d("ContactDetails", "Loaded image from: " + contact.getImagePath());
                } else {
                    Log.w("ContactDetails", "Failed to decode bitmap from: " + contact.getImagePath());
                    Bitmap letterBitmap = createLetterIcon(contact.getFullName(), contact.getId());
                    contactImage.setImageDrawable(new BitmapDrawable(getResources(), letterBitmap));
                }
            } catch (Exception e) {
                Log.w("ContactDetails", "Error loading image: " + e.getMessage());
                Bitmap letterBitmap = createLetterIcon(contact.getFullName(), contact.getId());
                contactImage.setImageDrawable(new BitmapDrawable(getResources(), letterBitmap));
            }
        } else {
            Log.d("ContactDetails", "No image path set for contact: " + contact.getFullName());
            Bitmap letterBitmap = createLetterIcon(contact.getFullName(), contact.getId());
            contactImage.setImageDrawable(new BitmapDrawable(getResources(), letterBitmap));
        }
        favoriteIcon.setImageResource(contact.isFavorite() ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
    }

    // Update contact
    private void setupClickListeners() {
        contact_update_page.setOnClickListener(v -> {
            Intent intent = new Intent(contact_details.this, contact_update.class);
            intent.putExtra("contact_id", contact.getId());
            contact.setFavorite(contact.isFavorite()); // Preserve favorite status
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            startActivity(intent);
        });


        shareContact.setOnClickListener(v -> {
            try {
                // Create VCF content
                String vcfData = "BEGIN:VCARD\n" +
                        "VERSION:3.0\n" +
                        "FN:" + contact.getFullName() + "\n" +
                        "TEL:" + contact.getPhoneNumber() + "\n" +
                        "END:VCARD";

                // Save VCF file to cache
                File vcfFile = new File(getCacheDir(), contact.getFullName().replaceAll("\\s+", "_") + ".vcf");
                FileOutputStream fos = new FileOutputStream(vcfFile);
                fos.write(vcfData.getBytes(StandardCharsets.UTF_8));
                fos.close();

                Uri vcfUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", vcfFile);

                ArrayList<Uri> uris = new ArrayList<>();
                uris.add(vcfUri);

                // Add image URI if exists
                if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
                    File imageFile = new File(contact.getImagePath());
                    if (imageFile.exists()) {
                        Uri imageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imageFile);
                        uris.add(imageUri);
                    }
                }

                Intent shareIntent = new Intent(Intent.ACTION_SEND_MULTIPLE);
                shareIntent.setType("*/*"); // general type for multiple content
                shareIntent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivity(Intent.createChooser(shareIntent, "Share Contact"));

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error sharing contact: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });


        emailTextView.setOnClickListener(v -> {
            String email = contact.getEmail();
            if (email != null && !email.isEmpty()) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + email));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Feedback");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Please provide your feedback here.");
                try {
                    startActivity(Intent.createChooser(emailIntent, "Send Feedback"));
                } catch (Exception e) {
                    Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });

        companyTextView.setOnClickListener(v -> {
            String company = contact.getCompany();
            if (company != null && !company.isEmpty()) {
                try {
                    Uri uri = Uri.parse("https://www.google.com/search?q=" + Uri.encode(company));
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.setPackage("com.google.android.googlequicksearchbox");
                    startActivity(intent);
                } catch (Exception e) {
                    try {
                        Uri uri = Uri.parse("https://www.google.com/search?q=" + Uri.encode(company));
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(intent);
                    } catch (Exception ex) {
                        Toast.makeText(this, "Unable to open Google", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(this, "Company not available", Toast.LENGTH_SHORT).show();
            }
        });

        birthdayTextView.setOnClickListener(v -> {
            String birthday = contact.getBirthday();
            if (birthday != null && !birthday.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    Date date = sdf.parse(birthday);
                    long startTime = date.getTime(); // Start time at 12:00 AM
                    long endTime = startTime + (24 * 60 * 60 * 1000) - 1; // End time at 11:59 PM

                    Intent intent = new Intent(Intent.ACTION_INSERT)
                            .setData(CalendarContract.Events.CONTENT_URI)
                            .putExtra(CalendarContract.Events.TITLE, "Birthday - " + contact.getFullName())
                            .putExtra(CalendarContract.Events.DESCRIPTION, "Celebrate " + contact.getFullName() + "'s birthday!")
                            .putExtra(CalendarContract.Events.EVENT_LOCATION, "")
                            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTime)
                            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endTime)
                            .putExtra(CalendarContract.Events.ALL_DAY, true);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Unable to open calendar", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Birthday not available", Toast.LENGTH_SHORT).show();
            }
        });
        // Add to home screen
        addContactHomeScreen.setOnClickListener(v -> {
            if (checkSelfPermission(android.Manifest.permission.WRITE_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                addToDeviceContacts();
            } else {
                requestWriteContactsPermissionLauncher.launch(android.Manifest.permission.WRITE_CONTACTS);
            }
            addToHomeScreen();
        });

        // Call contact
        requestCallPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + contact.getPhoneNumber()));
                startActivity(callIntent);
            } else {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        });

        contactCall.setOnClickListener(v -> {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                if (checkSelfPermission(android.Manifest.permission.CALL_PHONE) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + contact.getPhoneNumber()));
                    startActivity(callIntent);
                } else {
                    requestCallPermissionLauncher.launch(android.Manifest.permission.CALL_PHONE);
                }
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Send SMS
        contactMessage.setOnClickListener(v -> {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
                smsIntent.setData(Uri.parse("smsto:" + contact.getPhoneNumber()));
                startActivity(smsIntent);
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Send WhatsApp message
        contactWhatsAppMessage.setOnClickListener(v -> {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                try {
                    String phoneNumber = contact.getPhoneNumber().replaceAll("[^0-9]", "");
                    if (!phoneNumber.startsWith("+")) {
                        phoneNumber = "+91" + phoneNumber;
                    }
                    String url = "https://api.whatsapp.com/send?phone=" + phoneNumber;
                    Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
                    whatsappIntent.setData(Uri.parse(url));
                    startActivity(whatsappIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        delete_contact.setOnClickListener(v -> {
            Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);

            // Custom title
            TextView customTitle = new TextView(this);
            customTitle.setText("Delete Contact");
            customTitle.setTypeface(customFont, Typeface.BOLD);
            customTitle.setTextSize(22);
            customTitle.setTextColor(Color.BLACK);
            customTitle.setPadding(50, 50, 50, 30);
            customTitle.setGravity(Gravity.START);

            // Custom message with bold & 18sp contact name
            TextView customMessage = new TextView(this);
            customMessage.setTypeface(customFont);
            customMessage.setTextSize(15); // base text size
            customMessage.setTextColor(Color.BLACK);
            customMessage.setPadding(50, 10, 50, 30);
            customMessage.setGravity(Gravity.START);

            // Build styled message
            SpannableStringBuilder builder = new SpannableStringBuilder();
            String part1 = "Are you sure you want to delete ";
            String contactName = contact.getFullName();
            String part2 = " named contact?";

            builder.append(part1);
            int start = builder.length();
            builder.append(contactName);
            int end = builder.length();
            builder.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new AbsoluteSizeSpan(18, true), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.append(part2);

            customMessage.setText(builder);

            // Layout for title + message
            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setBackgroundColor(Color.WHITE);
            layout.addView(customTitle);
            layout.addView(customMessage);

            // Build AlertDialog
            AlertDialog.Builder builderDialog = new AlertDialog.Builder(this);
            builderDialog.setView(layout);
            long deletedId = dbHelper.addToDeletedContacts(contact);

            builderDialog.setPositiveButton("OK", (dialog, which) -> {
                if (dbHelper.deleteContact(contact.getId()) && deletedId != -1) {
                    Toast.makeText(this,
                            contact.getFullName() + " moved to Recently Deleted",
                            Toast.LENGTH_SHORT).show();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                } else {
                    Toast.makeText(this, "Error moving to Recently Deleted",
                            Toast.LENGTH_SHORT).show();
                }
            });
            builderDialog.setNegativeButton("Cancel", null);

            AlertDialog dialog = builderDialog.create();
            dialog.show();

            // Style dialog window
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                dialog.getWindow().setLayout(
                        (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
            }

            // Style buttons
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positiveButton != null) {
                positiveButton.setTypeface(customFont, Typeface.BOLD);
                positiveButton.setTextColor(Color.BLUE);
            }

            if (negativeButton != null) {
                negativeButton.setTypeface(customFont, Typeface.BOLD);
                negativeButton.setTextColor(Color.RED);
            }
        });


        TextView addressTextView = findViewById(R.id.get_address);

        addressTextView.setOnClickListener(v -> {
            String address = contact.getAddress();
            if (address != null && !address.isEmpty()) {
                try {
                    // Use a URL-based map request, more reliable
                    Uri mapUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address));
                    Intent intent = new Intent(Intent.ACTION_VIEW, mapUri);
                    intent.setPackage("com.google.android.apps.maps"); // Force Maps if installed
                    startActivity(intent);
                } catch (Exception e) {
                    // Fallback: try without forcing the package
                    try {
                        Uri fallbackUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address));
                        Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, fallbackUri);
                        startActivity(fallbackIntent);
                    } catch (Exception ex) {
                        Toast.makeText(this, "Unable to open location", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(this, "Address not available", Toast.LENGTH_SHORT).show();
            }
        });

        fullNameTextView.setOnLongClickListener(v -> {
            fullNameTextView.setHapticFeedbackEnabled(true);
            fullNameTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = fullNameTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        phoneTextView.setOnLongClickListener(v -> {
            phoneTextView.setHapticFeedbackEnabled(true);
            phoneTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = phoneTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        companyTextView.setOnLongClickListener(v -> {
            companyTextView.setHapticFeedbackEnabled(true);
            companyTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = companyTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        emailTextView.setOnLongClickListener(v -> {
            emailTextView.setHapticFeedbackEnabled(true);
            emailTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = emailTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        addressTextView.setOnLongClickListener(v -> {
            addressTextView.setHapticFeedbackEnabled(true);
            addressTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = addressTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        birthdayTextView.setOnLongClickListener(v -> {
            birthdayTextView.setHapticFeedbackEnabled(true);
            birthdayTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = birthdayTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        noteTextView.setOnLongClickListener(v -> {
            noteTextView.setHapticFeedbackEnabled(true);
            noteTextView.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            String text = noteTextView.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied text", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    private void addToDeviceContacts() {
        if (contact.getPhoneNumber() == null || contact.getPhoneNumber().isEmpty()) {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            return;
        }

        String rawPhoneNumber = contact.getPhoneNumber().replaceAll("[^0-9]", "");
        if (!rawPhoneNumber.startsWith("+")) {
            rawPhoneNumber = "+91" + rawPhoneNumber;
        }
        String formattedPhoneNumber = rawPhoneNumber;
        if (rawPhoneNumber.length() == 12) {
            formattedPhoneNumber = "[" + rawPhoneNumber.replaceFirst("(\\d{3})(\\d{5})(\\d{4})", "$1 $2 $3") + "]";
        } else {
            formattedPhoneNumber = "[" + rawPhoneNumber + "]";
        }

        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setType(ContactsContract.Contacts.CONTENT_TYPE);
        intent.putExtra(ContactsContract.Intents.Insert.NAME, contact.getFullName());
        intent.putExtra(ContactsContract.Intents.Insert.PHONE, formattedPhoneNumber);

        try {
            startActivity(intent);
            Toast.makeText(this, "Contact added to device contacts", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error adding contact to device: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addToHomeScreen() {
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
            if (shortcutManager.isRequestPinShortcutSupported()) {
                ShortcutInfo.Builder shortcutBuilder = new ShortcutInfo.Builder(this, "contact_" + contact.getId())
                        .setShortLabel(contact.getFullName())
                        .setIntent(shortcutIntent);

                if (shortcutBitmap != null) {
                    shortcutBuilder.setIcon(Icon.createWithBitmap(shortcutBitmap));
                } else {
                    shortcutBuilder.setIcon(Icon.createWithResource(this, R.mipmap.ic_launcher));
                }

                ShortcutInfo shortcut = shortcutBuilder.build();
                shortcutManager.requestPinShortcut(shortcut, null);
                Toast.makeText(this, contact.getFullName() + " added to home screen", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, contact.getFullName() + " added to home screen", Toast.LENGTH_SHORT).show();
            }
        } else {
            Intent addIntent = new Intent();
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
            addIntent.putExtra("text", contact.getFullName());

            if (shortcutBitmap != null) {
                addIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON, shortcutBitmap);
            } else {
                addIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE,
                        Intent.ShortcutIconResource.fromContext(this, R.mipmap.ic_launcher));
            }

            addIntent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");
            addIntent.putExtra("duplicate", false);
            sendBroadcast(addIntent);
            Toast.makeText(this, contact.getFullName() + " added to home screen", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap createLetterIcon(String fullName, int contactId) {
        String initial = (fullName == null || fullName.isEmpty()) ? "?" : fullName.substring(0, 1).toUpperCase();
        int size = 128;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint backgroundPaint = new Paint();
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setColor(COLORS[Math.abs(contactId) % COLORS.length]); // Use contact ID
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

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh contact details in case they were updated
        int contactId = getIntent().getIntExtra("contact_id", -1);
        if (contactId != -1) {
            contact = dbHelper.getContactById(contactId);
            if (contact != null) {
                displayContactDetails();
            }
        }
    }
}