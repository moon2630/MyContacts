package com.example.mycontacts;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {
    private Context context;
    private List<Contact> contacts;
    private ContactAdapter.OnItemClickListener detailsClickListener;
    private ContactAdapter.OnItemClickListener callClickListener;
    private Contact lastClickedContact;
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};

    public interface OnItemClickListener extends ContactAdapter.OnItemClickListener {
        void onItemClick(Contact contact);
    }

    public FavoriteAdapter(Context context, List<Contact> contacts, OnItemClickListener detailsClickListener, OnItemClickListener callClickListener) {
        this.context = context;
        this.contacts = new ArrayList<>(contacts);
        this.detailsClickListener = detailsClickListener;
        this.callClickListener = callClickListener;
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.favourite_item, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.favoriteName.setText(contact.getFullName());
        holder.favoriteNumber.setText(contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty() ? contact.getPhoneNumber() : "No number");
        holder.favoriteNumber.setVisibility(View.GONE);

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
                    holder.favoriteImage.setImageBitmap(bitmap);
                    holder.favoriteImage.setVisibility(View.VISIBLE);
                    holder.favoriteInitialLetter.setVisibility(View.GONE);
                } else {
                    setupInitialLetter(holder, contact, position);
                }
            } catch (Exception e) {
                Log.w("FavoriteAdapter", "Error loading image: " + e.getMessage());
                setupInitialLetter(holder, contact, position);
            }
        } else {
            setupInitialLetter(holder, contact, position);
        }

        holder.favoriteLayout.setOnClickListener(v -> detailsClickListener.onItemClick(contact));
        holder.favoriteNumber.setOnClickListener(v -> callClickListener.onItemClick(contact));
        holder.favoriteContactCall.setOnClickListener(v -> callClickListener.onItemClick(contact));
    }




    private void setupInitialLetter(FavoriteViewHolder holder, Contact contact, int position) {
        String initial = contact.getFullName().isEmpty() ? "?" : contact.getFullName().substring(0, 1).toUpperCase();
        holder.favoriteInitialLetter.setText(initial);
        holder.favoriteInitialLetter.setVisibility(View.VISIBLE);
        holder.favoriteImage.setVisibility(View.GONE);

        GradientDrawable background = new GradientDrawable();
        background.setColor(COLORS[Math.abs(contact.getId()) % COLORS.length]); // Use contact ID
        background.setShape(GradientDrawable.OVAL);
        holder.favoriteInitialLetter.setBackground(background);
    }
    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public void updateData(List<Contact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    public Contact getLastClickedContact() {
        return lastClickedContact;
    }

    public void setLastClickedContact(Contact contact) {
        this.lastClickedContact = contact;
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView favoriteImage;
        TextView favoriteName, favoriteInitialLetter, favoriteNumber;
        RelativeLayout favoriteContactCall;
        View favoriteLayout;

        FavoriteViewHolder(View view) {
            super(view);
            favoriteImage = view.findViewById(R.id.favorite_image);
            favoriteName = view.findViewById(R.id.favorite_name);
            favoriteInitialLetter = view.findViewById(R.id.favorite_initial_letter);
            favoriteNumber = view.findViewById(R.id.favorite_number);
            favoriteContactCall = view.findViewById(R.id.favorite_contact_call);
            favoriteLayout = view.findViewById(R.id.favorite_layout);
        }
    }

}