package org.overlake.finalproject;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;

public class Game {
    public static final int[] drawables = {
            R.drawable.rectangle_button_level0,
            R.drawable.rectangle_button_level1,
            R.drawable.rectangle_button_level2,
            R.drawable.rectangle_button_level3
    };

    private Context context;
    private int selectedCount;
    public class Word {
        public String text;
        public Button button;
        public boolean selected;
        public int x;
        public int y;

        public Word(String text, int i, int j) {
            this.text = text.trim();
            x = i > 0 ? i - 1 : i;
            y = j;
            button = CreateButton(text);
            button.setTag(this);
            button.setTextSize(12f);
            button.setTextColor(Color.BLACK);
            button.setVisibility(i == 0 ? View.INVISIBLE : View.VISIBLE);
            button.setBackgroundResource(i == 0 ? drawables[j] : R.drawable.rectangle_button_unselected);
            if (i != 0) {
                button.setOnClickListener(v -> {
                    selected = !selected;
                    v.setBackgroundResource(selected ? R.drawable.rectangle_button_selected : R.drawable.rectangle_button_unselected);
                });
            }
        }

        public GridLayout.LayoutParams getLayoutParams() {
            GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams();
            layoutParams.width = 220; //GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.height = 220;// GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.columnSpec = GridLayout.spec(x, getSpan(), 1.f);
            layoutParams.rowSpec = GridLayout.spec(y, 1, 1.f);
            return layoutParams;
        }

        private int getSpan() {
            return text.contains("\n") ? 4 : 1;
        }
    }

    public class WordGroup {
        public int level;
        public Word[] words = new Word[5];

        public WordGroup(int level, String options) {
            String[] parts = options.split("[,\n]");
            if (parts.length != 5) {
                throw new IllegalArgumentException("Options needs to be formatted as: theme text\nword#1, word#2, word#3, word#4");
            }
            if (level < 0 || level > 3) {
                throw new IllegalArgumentException("Level needs to be in the range [0..3].");
            }

            this.level = level;
            for (int i = 0; i < parts.length; i++) {
                words[i] = new Word(i == 0 ? options : parts[i], i, level);
            }
        }
    }

    private WordGroup[] wordGroups = new WordGroup[4];

    public Game(Context context, String[] strings) {
        this.context = context;

        if (strings.length != 4) {
            throw new IllegalArgumentException("Need 4 sets of options.");
        }

        for (int i = 0 ; i < strings.length; i++) {
            wordGroups[i] = new WordGroup(i, strings[i]);
        }
    }

    public void shuffle() {
        /*
        Animation animation = new TranslateAnimation(0, 500,0, -500);
        animation.setDuration(1000);
        view.startAnimation(animation);
         */
    }

    public void deselectAll() {
        for (WordGroup wordGroup : wordGroups) {
            for (int j = 1; j < wordGroup.words.length; j++) {
                wordGroup.words[j].selected = false;
                wordGroup.words[j].button.setBackgroundResource(R.drawable.rectangle_button_unselected);
            }
        }
    }

    public void setupGrid(GridLayout grid) {
        grid.removeAllViews();
        for (WordGroup wordGroup : wordGroups) {
            for (Word word : wordGroup.words) {
                grid.addView(word.button, word.getLayoutParams());
            }
        }
    }

    private Button CreateButton(String text) {
        Button button = new Button(context);
        button.setText(text);
        button.setTextSize(12f);
        button.setTextColor(Color.BLACK);
        button.setBackgroundResource(R.drawable.rectangle_button_unselected);
        return button;
    }
}
