package com.example.mycontacts;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.CallLog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.imageview.ShapeableImageView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Context context;
    private List<HistoryItem> items;
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_CALL_LOG = 1;
    private static final int[] COLORS = {0xFF00BCD4, 0xFF9C27B0, 0xFFF44336, 0xFF4CAF50, 0xFFFFC107};

    public HistoryAdapter(Context context, List<HistoryItem> items) {
        this.context = context;
        this.items = new ArrayList<>(items);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader() ? TYPE_HEADER : TYPE_CALL_LOG;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.history_header_item, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.history_item, parent, false);
            return new CallLogViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        HistoryItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {

            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.headerTextView.setText(item.getHeader());
        } else if (holder instanceof CallLogViewHolder) {
            CallLogViewHolder callLogHolder = (CallLogViewHolder) holder;
            CallLogEntry callLog = item.getCallLogEntry();
            String displayText = callLog.getName() != null && !callLog.getName().isEmpty() ? callLog.getName() : callLog.getNumber();
            if (callLog.getCount() > 1) {
                displayText += " (" + callLog.getCount() + ")";
            }
            callLogHolder.numberTextView.setText(displayText);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy h:mm a", Locale.US);
            callLogHolder.dateTextView.setText(sdf.format(callLog.getDate()));

            String callTypeText;
            int textColor;
            switch (callLog.getCallType()) {
                case CallLog.Calls.INCOMING_TYPE:
                    callTypeText = "Incoming Call";
                    textColor = ContextCompat.getColor(context, android.R.color.holo_green_dark);
                    break;
                case CallLog.Calls.OUTGOING_TYPE:
                    callTypeText = "Outgoing Call";
                    textColor = ContextCompat.getColor(context, android.R.color.holo_blue_dark);
                    break;
                case CallLog.Calls.MISSED_TYPE:
                    callTypeText = "Missed Call";
                    textColor = ContextCompat.getColor(context, android.R.color.holo_red_dark);
                    break;
                default:
                    callTypeText = "Unknown";
                    textColor = ContextCompat.getColor(context, android.R.color.black);
            }
            callLogHolder.callTypeTextView.setText(callTypeText);
            callLogHolder.callTypeTextView.setTextColor(textColor);


            if (callLog.getImagePath() != null && !callLog.getImagePath().isEmpty()) {
                callLogHolder.imageView.setImageURI(android.net.Uri.parse(callLog.getImagePath()));
            } else if (callLog.getName() != null && !callLog.getName().isEmpty()) {
                Bitmap letterBitmap = createLetterIcon(callLog.getName(), position);
                callLogHolder.imageView.setImageDrawable(new BitmapDrawable(context.getResources(), letterBitmap));
            } else {
                Drawable defaultIcon = ContextCompat.getDrawable(context, R.drawable.profile_blue);
                callLogHolder.imageView.setImageDrawable(defaultIcon);
            }

            callLogHolder.callButton.setOnClickListener(v -> {
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + callLog.getNumber()));
                context.startActivity(callIntent);
            });

            callLogHolder.itemView.setOnClickListener(v -> {
                List<CallLogEntry> detailedCalls = ((contact_history) context).getDetailedCallLogs(callLog.getNumber(), callLog.getCallType(), callLog.getDate());
                StringBuilder dialogMessage = new StringBuilder();
                SimpleDateFormat dialogSdf = new SimpleDateFormat("dd/MM/yyyy h:mm a", Locale.US);

                for (CallLogEntry entry : detailedCalls) {
                    String typeText;
                    switch (entry.getCallType()) {
                        case CallLog.Calls.INCOMING_TYPE:
                            typeText = "Incoming Call";
                            break;
                        case CallLog.Calls.OUTGOING_TYPE:
                            typeText = "Outgoing Call";
                            break;
                        case CallLog.Calls.MISSED_TYPE:
                            typeText = "Missed Call";
                            break;
                        default:
                            typeText = "Unknown";
                    }
                    String nameText = entry.getName() != null && !entry.getName().isEmpty() ? entry.getName() : entry.getNumber();
                    dialogMessage.append(nameText).append(", ").append(typeText).append(", ")
                            .append(dialogSdf.format(entry.getDate())).append("\n\n");
                }

                AlertDialog.Builder builder = new AlertDialog.Builder(context);

                TextView title = new TextView(context);
                title.setText("Call Details");
                title.setPadding(40, 40, 40, 20);
                title.setTextSize(20);

                Typeface caudex = ResourcesCompat.getFont(context, R.font.caudex);

                title.setTypeface(caudex, Typeface.BOLD); // Bold with custom font
                title.setTextColor(ContextCompat.getColor(context,R.color.blue)); // Set title text color
                builder.setCustomTitle(title); // Apply custom title

                TextView messageView = new TextView(context);
                messageView.setText(dialogMessage.toString().trim());
                messageView.setPadding(40, 20, 40, 20);
                messageView.setTextSize(16);
                messageView.setTypeface(caudex, Typeface.BOLD); // Optional: bold message text too
                messageView.setTextColor(ContextCompat.getColor(context, android.R.color.black));

                builder.setView(messageView);
                builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());

                AlertDialog dialog = builder.create();

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                }

                dialog.setOnShowListener(d -> {
                    Button okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                    if (okButton != null) {
                        okButton.setTextColor(ContextCompat.getColor(context, R.color.blue));
                        okButton.setTextSize(16);
                        okButton.setTypeface(caudex, Typeface.BOLD);
                        okButton.setTypeface(caudex);
                    }
                });

                dialog.show();
            });
        }
    }
    @Override
    public int getItemCount() {
        return items.size();
    }


    public List<HistoryItem> getItems() {
        return items;
    }

    public void updateData(List<HistoryItem> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        notifyDataSetChanged();
    }

    private Bitmap createLetterIcon(String name, int position) {
        String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        int size = 128;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint backgroundPaint = new Paint();
        backgroundPaint.setAntiAlias(true);
        backgroundPaint.setColor(COLORS[position % COLORS.length]);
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

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView headerTextView;

        HeaderViewHolder(View view) {
            super(view);
            headerTextView = view.findViewById(R.id.history_header);
        }
    }

    static class CallLogViewHolder extends RecyclerView.ViewHolder {
        TextView numberTextView;
        TextView dateTextView;
        TextView callTypeTextView;
        ShapeableImageView imageView;
        ImageView callButton;

        CallLogViewHolder(View view) {
            super(view);
            numberTextView = view.findViewById(R.id.history_number);
            dateTextView = view.findViewById(R.id.history_date);
            callTypeTextView = view.findViewById(R.id.history_call_type);
            imageView = view.findViewById(R.id.history_image);
            callButton = view.findViewById(R.id.history_call);
        }
    }
}
