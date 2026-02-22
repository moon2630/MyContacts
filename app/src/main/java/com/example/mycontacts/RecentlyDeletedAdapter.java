package com.example.mycontacts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentlyDeletedAdapter extends RecyclerView.Adapter<RecentlyDeletedAdapter.ViewHolder> {

    private Context context;
    private List<Contact> contacts;
    private DatabaseHelper dbHelper;
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};

    // Click listeners
    public interface OnRestoreClickListener {
        void onRestoreClick(Contact contact);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Contact contact);
    }

    private OnRestoreClickListener onRestoreClickListener;
    private OnDeleteClickListener onDeleteClickListener;

    public void setOnRestoreClickListener(OnRestoreClickListener listener) {
        this.onRestoreClickListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.onDeleteClickListener = listener;
    }

    public RecentlyDeletedAdapter(Context context, List<Contact> contacts) {
        this.context = context;
        this.contacts = contacts;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recently_deleted, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);

        // Set contact name and number
        holder.contactName.setText(contact.getFullName());
        holder.contactNumber.setText(contact.getPhoneNumber() != null ? contact.getPhoneNumber() : "");

        // Set deletion date
        // In RecentlyDeletedAdapter.java, onBindViewHolder method:
        String deletedDate = dbHelper.getDeletedDate(contact.getId());
        if (!deletedDate.isEmpty()) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy h:mm a", Locale.getDefault()); // This will show 4:00 PM
                Date date = inputFormat.parse(deletedDate);
                holder.deletedDate.setText("Deleted: " + outputFormat.format(date));
            } catch (Exception e) {
                holder.deletedDate.setText("Deleted: Unknown");
            }
        } else {
            holder.deletedDate.setText("Deleted: Unknown");
        }

        // Set days remaining
        // In RecentlyDeletedAdapter.java, onBindViewHolder method:
        String expiryDate = dbHelper.getExpiryDate(contact.getId());
        if (!expiryDate.isEmpty()) {
            String daysRemaining = dbHelper.getDaysRemaining(expiryDate);

            // Format as "14 days remaining" or "Expired"
            if (daysRemaining.equals("Expired")) {
                holder.daysRemaining.setText("Expired");
                holder.daysRemaining.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            } else {
                // Remove " days" suffix if present and add " days remaining"
                String days = daysRemaining.replace(" days", "");
                holder.daysRemaining.setText(days + " days remaining");
                holder.daysRemaining.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            }
        } else {
            holder.daysRemaining.setText("Unknown");
        }

        // Set image or initial letter
        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            try {
                Bitmap bitmap;
                File imageFile = new File(contact.getImagePath());
                if (imageFile.exists()) {
                    bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
                } else {
                    InputStream inputStream = context.getContentResolver().openInputStream(Uri.parse(contact.getImagePath()));
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    inputStream.close();
                }

                if (bitmap != null) {
                    holder.contactImage.setImageBitmap(bitmap);
                    holder.contactImage.setVisibility(View.VISIBLE);
                    holder.initialLetter.setVisibility(View.GONE);
                } else {
                    setupInitialLetter(holder, contact);
                }
            } catch (Exception e) {
                Log.w("RecentlyDeletedAdapter", "Error loading image: " + e.getMessage());
                setupInitialLetter(holder, contact);
            }
        } else {
            setupInitialLetter(holder, contact);
        }

        // Set button click listeners
        holder.restoreButton.setOnClickListener(v -> {
            if (onRestoreClickListener != null) {
                onRestoreClickListener.onRestoreClick(contact);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(contact);
            }
        });
    }

    private void setupInitialLetter(ViewHolder holder, Contact contact) {
        String initial;
        String fullName = contact.getFullName();
        if (fullName.isEmpty()) {
            initial = "?";
        } else {
            initial = fullName.substring(0, 1).toUpperCase();
        }

        holder.initialLetter.setText(initial);
        holder.initialLetter.setVisibility(View.VISIBLE);
        holder.contactImage.setVisibility(View.GONE);

        // Set background color based on contact ID
        android.graphics.drawable.GradientDrawable background =
                new android.graphics.drawable.GradientDrawable();
        background.setColor(COLORS[Math.abs(contact.getId()) % COLORS.length]);
        background.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        holder.initialLetter.setBackground(background);
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public void updateData(List<Contact> newContacts) {
        this.contacts.clear();
        this.contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView contactImage;
        TextView initialLetter;
        TextView contactName;
        TextView contactNumber;
        TextView deletedDate;
        TextView daysRemaining;
        MaterialButton restoreButton;
        MaterialButton deleteButton;

        ViewHolder(View view) {
            super(view);
            contactImage = view.findViewById(R.id.contact_image);
            initialLetter = view.findViewById(R.id.initial_letter);
            contactName = view.findViewById(R.id.contact_name);
            contactNumber = view.findViewById(R.id.contact_number);
            deletedDate = view.findViewById(R.id.deleted_date);
            daysRemaining = view.findViewById(R.id.days_remaining);
            restoreButton = view.findViewById(R.id.restore_button);
            deleteButton = view.findViewById(R.id.delete_button);
        }
    }
}