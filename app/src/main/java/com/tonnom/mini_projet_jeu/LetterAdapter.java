package com.tonnom.mini_projet_jeu;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import java.util.List;

public class LetterAdapter extends BaseAdapter {
    private Context context;
    private List<String> letters;
    private OnLetterClickListener onLetterClickListener;

    public interface OnLetterClickListener {
        void onLetterClick(String letter, int position);
    }

    public LetterAdapter(Context context, List<String> letters) {
        this.context = context;
        this.letters = letters;
    }

    public void setOnLetterClickListener(OnLetterClickListener listener) {
        this.onLetterClickListener = listener;
    }

    @Override
    public int getCount() {
        return letters.size();
    }

    @Override
    public Object getItem(int position) {
        return letters.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_letter, parent, false);
        }

        Button btnLetter = convertView.findViewById(R.id.btnLetter);
        String letter = letters.get(position);

        btnLetter.setText(letter);

        btnLetter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onLetterClickListener != null) {
                    onLetterClickListener.onLetterClick(letter, position);
                }
            }
        });

        return convertView;
    }
}