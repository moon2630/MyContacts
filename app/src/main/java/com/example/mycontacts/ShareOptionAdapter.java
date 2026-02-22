package com.example.mycontacts;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.mycontacts.R;

public class ShareOptionAdapter extends ArrayAdapter<String> {

    private final Context context;
    private final String[] options;
    private final int[] icons;
    private final Typeface font;

    public ShareOptionAdapter(Context context, String[] options, int[] icons, Typeface font) {
        super(context, R.layout.share_option_item, options);
        this.context = context;
        this.options = options;
        this.icons = icons;
        this.font = font;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = LayoutInflater.from(context).inflate(R.layout.share_option_item, parent, false);
        TextView textView = row.findViewById(R.id.optionTextView);
        ImageView iconView = row.findViewById(R.id.iconImageView);

        textView.setText(options[position]);
        textView.setTypeface(font);
        textView.setTextSize(18);
        iconView.setImageResource(icons[position]);
        return row;
    }
}
