package org.overlake.finalproject;

import android.graphics.Color;
import android.widget.Button;
import android.widget.GridLayout;

public class Game {
    public GridLayout grid;

    public int[] drawables = {
        R.drawable.rectangle_button_level1,
        R.drawable.rectangle_button_level2,
        R.drawable.rectangle_button_level3,
        R.drawable.rectangle_button_level4
    };

    public class Word {
        public String text;
        public Button button;
    }

    public class WordGroup {
        public int level;
        public Word[] words = new Word[5];

        public WordGroup(int level, String options) {
            String[] parts = options.split("[,\n]");
            if (parts.length != 5) {
                throw new IllegalArgumentException("Options needs to be formatted as: theme text\nword#1, word#2, word#3, word#4");
            }
            if (level < 1 || level > 4) {
                throw new IllegalArgumentException("Level needs to be in the range [1..4].");
            }

            this.level = level;
            for (int i = 0; i < parts.length; i++) {
                words[i] = new Word();
                words[i].text = i == 0 ? options : parts[i].trim();
                words[i].button = CreateButton(words[i].text);
                if (i == 0) {
                    words[i].button.setBackgroundResource(drawables[level - 1]);
                }
            }
        }
    }

    private WordGroup[] wordGroups = new WordGroup[4];

    public void Initialize(GridLayout grid, String[] strings) {
        this.grid = grid;

        if (strings.length != 4) {
            throw new IllegalArgumentException("Need 4 sets of options.");
        }

        for (int i = 0 ; i < strings.length; i++) {
            wordGroups[i] = new WordGroup(i+1, strings[i]);
        }
    }

    private Button CreateButton(String text) {
        Button button = new Button(grid.getContext());
        button.setText(text);
        button.setTextSize(12f);
        button.setTextColor(Color.BLACK);
        button.setBackgroundResource(R.drawable.rectangle_button_unselected);
        return button;
    }
}
