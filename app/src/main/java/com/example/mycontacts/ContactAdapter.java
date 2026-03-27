package com.example.mycontacts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class ContactAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;
    private List<Object> items = new ArrayList<>();
    private Context context;
    private static final String EMOJI_GROUP = "…";
    private static final String NUMBER_GROUP = "#";
    private String searchQuery = "";

    public interface OnItemClickListener {
        void onItemClick(Contact contact);
    }

    private OnItemClickListener listener;

    public ContactAdapter(Context context, List<Contact> contacts, OnItemClickListener listener, String searchQuery) {
        this.context = context;
        this.listener = listener;
        this.searchQuery = searchQuery;
        updateContacts(contacts);
    }

    private void updateContacts(List<Contact> contacts) {
        items.clear();
        TreeMap<String, List<Contact>> groupedContacts = new TreeMap<>();
        List<Contact> emojiContacts = new ArrayList<>();
        List<Contact> numberContacts = new ArrayList<>();

        for (Contact contact : contacts) {
            String fullName = contact.getFullName();
            if (fullName.isEmpty()) continue;

            String firstChar = fullName.substring(0, 1);
            if (isEmoji(firstChar)) {
                emojiContacts.add(contact);
            } else if (Character.isDigit(firstChar.charAt(0))) {
                numberContacts.add(contact);
            } else {
                String firstLetter = firstChar.toUpperCase();
                groupedContacts.computeIfAbsent(firstLetter, k -> new ArrayList<>()).add(contact);
            }
        }

        if (!emojiContacts.isEmpty()) {
            items.add(EMOJI_GROUP);
            items.addAll(emojiContacts);
        }

        for (String letter : groupedContacts.keySet()) {
            items.add(letter);
            items.addAll(groupedContacts.get(letter));
        }

        if (!numberContacts.isEmpty()) {
            items.add(NUMBER_GROUP);
            items.addAll(numberContacts);
        }
    }

    private boolean isEmoji(String text) {
        return text.codePointCount(0, text.length()) > 1 || Character.isSurrogate(text.charAt(0));
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.contact_item, parent, false);
        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(view);
        }
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_HEADER) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            String header = (String) items.get(position);
            headerHolder.letterTextView.setText(header);
            headerHolder.letterTextView.setVisibility(View.VISIBLE);
            headerHolder.contactItemLayout.setVisibility(View.GONE);
            headerHolder.divider.setVisibility(View.GONE);
        } else {
            ContactViewHolder contactHolder = (ContactViewHolder) holder;
            Contact contact = (Contact) items.get(position);

            contactHolder.letterTextView.setVisibility(View.GONE);
            contactHolder.contactItemLayout.setVisibility(View.VISIBLE);
            contactHolder.divider.setVisibility(View.GONE);

            // Set card corner radius based on position in group
            boolean isFirstInGroup = isFirstInGroup(position);
            boolean isLastInGroup = isLastInGroup(position);

            if (isFirstInGroup && isLastInGroup) {
                // Only one item - all corners rounded
                contactHolder.cardView.setRadius(5f);
            } else if (isFirstInGroup) {
                // First item - only top corners rounded
                contactHolder.cardView.setRadius(0f);
                contactHolder.cardView.setRadius(5f);
                // For proper top-only corners, you need a custom drawable
                // This sets all corners to 5dp as fallback
            } else if (isLastInGroup) {
                // Last item - only bottom corners rounded
                contactHolder.cardView.setRadius(0f);
                contactHolder.cardView.setRadius(5f);
                // For proper bottom-only corners, you need a custom drawable
            } else {
                // Middle items - no rounded corners
                contactHolder.cardView.setRadius(0f);
            }

            // Set contact name with search highlight
            String fullName = contact.getFullName();
            if (!searchQuery.isEmpty() && fullName.toLowerCase().contains(searchQuery.toLowerCase())) {
                SpannableString spannable = new SpannableString(fullName);
                int start = fullName.toLowerCase().indexOf(searchQuery.toLowerCase());
                spannable.setSpan(new ForegroundColorSpan(0xFF0000FF), start, start + searchQuery.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                contactHolder.nameTextView.setText(spannable);
            } else {
                contactHolder.nameTextView.setText(fullName);
            }

            // Load contact image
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
                        contactHolder.contactImage.setImageBitmap(bitmap);
                        contactHolder.contactImage.setVisibility(View.VISIBLE);
                        contactHolder.initialLetter.setVisibility(View.GONE);
                    } else {
                        setupInitialLetter(contactHolder, contact);
                    }
                } catch (Exception e) {
                    Log.w("ContactAdapter", "Error loading image: " + e.getMessage());
                    setupInitialLetter(contactHolder, contact);
                }
            } else {
                setupInitialLetter(contactHolder, contact);
            }

            // Set click listener
            contactHolder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(contact);
                }
            });
        }
    }

    private String getLetterForPosition(int position) {
        for (int i = position; i >= 0; i--) {
            if (items.get(i) instanceof String) {
                return (String) items.get(i);
            }
        }
        return "";
    }

    private boolean isFirstInGroup(int position) {
        if (position == 0) return true;
        Object prevItem = items.get(position - 1);
        return prevItem instanceof String;
    }

    private boolean isLastInGroup(int position) {
        if (position == items.size() - 1) return true;
        Object nextItem = items.get(position + 1);
        return nextItem instanceof String;
    }

    private void setupInitialLetter(ContactViewHolder contactHolder, Contact contact) {
        String initial;
        String fullName = contact.getFullName();
        if (fullName.isEmpty()) {
            initial = "?";
        } else {
            String firstChar = fullName.substring(0, 1);
            initial = isEmoji(firstChar) ? firstChar : firstChar.toUpperCase();
        }

        contactHolder.initialLetter.setText(initial);
        contactHolder.initialLetter.setVisibility(View.VISIBLE);
        contactHolder.contactImage.setVisibility(View.GONE);

        GradientDrawable background = new GradientDrawable();
        int[] colors = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};
        background.setColor(colors[Math.abs(contact.getId()) % colors.length]);
        background.setShape(GradientDrawable.OVAL);
        contactHolder.initialLetter.setBackground(background);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public Object getItem(int position) {
        return items.get(position);
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView letterTextView;
        LinearLayout contactItemLayout;
        View divider;

        HeaderViewHolder(View view) {
            super(view);
            letterTextView = view.findViewById(R.id.letter_header);
            contactItemLayout = view.findViewById(R.id.contact_item_layout);
            divider = view.findViewById(R.id.divider);
        }
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView contactImage;
        TextView nameTextView;
        TextView initialLetter;
        TextView letterTextView;
        LinearLayout contactItemLayout;
        View divider;
        CardView cardView;

        ContactViewHolder(View view) {
            super(view);
            contactImage = view.findViewById(R.id.contact_image);
            nameTextView = view.findViewById(R.id.contact_name);
            initialLetter = view.findViewById(R.id.initial_letter);
            letterTextView = view.findViewById(R.id.letter_header);
            contactItemLayout = view.findViewById(R.id.contact_item_layout);
            divider = view.findViewById(R.id.divider);
            cardView = view.findViewById(R.id.card_view);
        }
    }

    public void updateData(List<Contact> newContacts, String searchQuery) {
        this.searchQuery = searchQuery;
        updateContacts(newContacts);
        notifyDataSetChanged();
    }
}