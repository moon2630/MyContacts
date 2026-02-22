package com.example.mycontacts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.imageview.ShapeableImageView;
import java.util.List;

public class DirectCallAdapter extends RecyclerView.Adapter<DirectCallAdapter.ViewHolder> {

    private Context context;
    private List<Contact> contacts;
    private String prefix;
    private OnItemClickListener listener;
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};

    public interface OnItemClickListener {
        void onItemClick(Contact contact);
    }

    public DirectCallAdapter(Context context, List<Contact> contacts, OnItemClickListener listener) {
        this.context = context;
        this.contacts = contacts;
        this.listener = listener;
        this.prefix = "";
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.direct_call_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.nameTextView.setText(contact.getFullName());

        // Highlight matching prefix in blue
        String phoneNumber = contact.getPhoneNumber().replaceAll("[^0-9]", "");
        String displayNumber = contact.getPhoneNumber();
        if (!prefix.isEmpty() && phoneNumber.contains(prefix)) {
            SpannableString spannable = new SpannableString(displayNumber);
            String cleanDisplay = displayNumber.replaceAll("[^0-9]", "");
            int start = cleanDisplay.indexOf(prefix);
            if (start >= 0) {
                int digitCount = 0;
                int spanStart = -1;
                for (int i = 0; i < displayNumber.length(); i++) {
                    if (Character.isDigit(displayNumber.charAt(i))) {
                        if (digitCount == start) {
                            spanStart = i;
                            break;
                        }
                        digitCount++;
                    }
                }
                if (spanStart >= 0) {
                    spannable.setSpan(new ForegroundColorSpan(0xFF0000FF), spanStart, spanStart + prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            holder.phoneTextView.setText(spannable);
        } else {
            holder.phoneTextView.setText(displayNumber);
        }

        // Load contact image or set letter icon
        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            holder.imageView.setImageURI(Uri.parse(contact.getImagePath()));
        } else {
            Bitmap letterBitmap = createLetterIcon(contact.getFullName(), contact.getId());
            holder.imageView.setImageDrawable(new BitmapDrawable(context.getResources(), letterBitmap));
        }

        // Call button click
        holder.callButton.setOnClickListener(v -> listener.onItemClick(contact));
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public void updateData(List<Contact> newContacts, String prefix) {
        this.contacts = newContacts;
        this.prefix = prefix;
        notifyDataSetChanged();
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView phoneTextView;
        ShapeableImageView imageView;
        ImageView callButton;

        ViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.call_contact_name);
            phoneTextView = view.findViewById(R.id.call_contact_phone);
            imageView = view.findViewById(R.id.call_contact_image);
            callButton = view.findViewById(R.id.call_contact);
        }
    }
}