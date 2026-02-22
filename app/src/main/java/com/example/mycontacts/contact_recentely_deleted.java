package com.example.mycontacts;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class contact_recentely_deleted extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecentlyDeletedAdapter adapter;
    private DatabaseHelper dbHelper;
    private LinearLayout emptyStateLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_recentely_deleted);

        // Set status bar color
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
        recyclerView = findViewById(R.id.recycler_view);
        emptyStateLayout = findViewById(R.id.empty_state_layout);
        dbHelper = new DatabaseHelper(this);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecentlyDeletedAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Clean up expired contacts on start
        dbHelper.cleanupExpiredContacts();

        // Load deleted contacts
        loadDeletedContacts();

        // Set up back button
        TextView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> {
            onBackPressed();
        });

        // Set up adapter callbacks
        adapter.setOnRestoreClickListener(contact -> {
            showRestoreDialog(contact);
        });

        adapter.setOnDeleteClickListener(contact -> {
            showDeleteDialog(contact);
        });
    }

    private void loadDeletedContacts() {
        List<Contact> deletedContacts = dbHelper.getDeletedContacts();

        if (deletedContacts.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
            adapter.updateData(deletedContacts);
        }
    }

    private void showRestoreDialog(Contact contact) {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        dialogLayout.setPadding(50, 50, 50, 35);

        Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);

        TextView title = new TextView(this);
        title.setText("Restore Contact");
        title.setTypeface(customFont, Typeface.BOLD);
        title.setPadding(0, 0, 10, 20);
        title.setTextSize(22);
        title.setTextColor(getResources().getColor(android.R.color.black));

        TextView message = new TextView(this);
        message.setText("Are you sure you want to restore " + contact.getFullName() + "?");
        message.setTypeface(customFont);
        message.setTextSize(16);
        message.setPadding(0, 10, 0, 0);
        message.setTextColor(getResources().getColor(android.R.color.black));

        dialogLayout.addView(title);
        dialogLayout.addView(message);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogLayout)
                .setPositiveButton("Restore", (d, which) -> {
                    if (dbHelper.restoreContact(contact.getId())) {
                        Toast.makeText(this, contact.getFullName() + " restored successfully",
                                Toast.LENGTH_SHORT).show();
                        loadDeletedContacts(); // Refresh list

                        // Send broadcast to refresh MainActivity if it's open
                        Intent refreshIntent = new Intent("com.example.mycontacts.REFRESH_CONTACTS");
                        sendBroadcast(refreshIntent);
                    } else {
                        Toast.makeText(this, "Error restoring contact",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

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
        }
    }

    private void showDeleteDialog(Contact contact) {
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        dialogLayout.setPadding(50, 50, 50, 35);

        Typeface customFont = ResourcesCompat.getFont(this, R.font.caudex);

        TextView title = new TextView(this);
        title.setText("Permanently Delete");
        title.setTypeface(customFont, Typeface.BOLD);
        title.setPadding(0, 0, 10, 20);
        title.setTextSize(22);
        title.setTextColor(getResources().getColor(android.R.color.black));

        TextView message = new TextView(this);
        message.setText("Are you sure you want to permanently delete " +
                contact.getFullName() + "? This action cannot be undone.");
        message.setTypeface(customFont);
        message.setTextSize(16);
        message.setPadding(0, 10, 0, 0);
        message.setTextColor(getResources().getColor(android.R.color.black));

        dialogLayout.addView(title);
        dialogLayout.addView(message);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogLayout)
                .setPositiveButton("Delete", (d, which) -> {
                    if (dbHelper.permanentlyDeleteContact(contact.getId())) {
                        Toast.makeText(this, contact.getFullName() + " permanently deleted",
                                Toast.LENGTH_SHORT).show();
                        loadDeletedContacts(); // Refresh list
                    } else {
                        Toast.makeText(this, "Error deleting contact",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));

            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positiveButton != null) {
                positiveButton.setTypeface(customFont, Typeface.BOLD);
                positiveButton.setTextColor(Color.RED);
            }

            if (negativeButton != null) {
                negativeButton.setTypeface(customFont, Typeface.BOLD);
                negativeButton.setTextColor(Color.BLUE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Clean up expired contacts and refresh on resume
        dbHelper.cleanupExpiredContacts();
        loadDeletedContacts();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}