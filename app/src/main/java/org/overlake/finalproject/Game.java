package org.overlake.finalproject;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.GridLayout;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Random;

public class Game {
    public static final int[] drawables = {
            R.drawable.rectangle_button_level0,
            R.drawable.rectangle_button_level1,
            R.drawable.rectangle_button_level2,
            R.drawable.rectangle_button_level3
    };

    private static final Random random = new Random();

    /**
     * MyButton class that manages the button within the grid.
     */
    public class MyButton extends androidx.appcompat.widget.AppCompatButton {
        private final StyleSpan boldStyle = new StyleSpan(Typeface.BOLD);
        private boolean selected;
        private final boolean isTheme;
        private String text;

        // Destination text and format.
        private boolean nextSelected;
        private String nextText;

        /**
         * Creates the button for a word.
         *
         * @param context UI context.
         * @param text the text for that button.
         * @param x the column index for that button.
         * @param y the row index for that button.
         */
        public MyButton(Context context, String text, int x, int y) {
            super(context);

            isTheme = text.contains("\n");

            setTextSize(12f);
            setTextColor(Color.BLACK);
            setText(text);
            setSelected(false);

            if (isTheme) {
                setBackgroundResource(drawables[x]);
            } else {
                setOnClickListener(v -> {
                    if (selected || selectedCount < 4) {
                        setSelected(!selected);
                    }
                });
            }

            /*
             * Calculate grid location for the word. If it is the word group description, make the
             * word span four cells. Otherwise, make it span only one cell.
             */
            GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams();
            layoutParams.width = 220; // GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.height = 220; // GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.columnSpec = GridLayout.spec(isTheme ? 0 : x, isTheme ? 4 : 1, 1f);
            layoutParams.rowSpec = GridLayout.spec(y, 1, 1f);
            grid.addView(this, layoutParams);
        }

        private void setText(String text) {
            this.text = text;

            // Highlight the top line.
            SpannableString spanString = new SpannableString(text);
            int index = text.indexOf('\n');
            spanString.setSpan(boldStyle, 0, index == -1 ? text.length() : index, 0);
            super.setText(spanString);

            if (!isTheme) {
                buttons.put(text, this);
            }
        }

        public void setSelected(boolean selected) {
            if (this.selected != selected) {
                this.selected = selected;
                selectedCount += selected ? 1 : -1;
            }
            setBackgroundResource(selected ? R.drawable.rectangle_button_selected : R.drawable.rectangle_button_unselected);
        }

        public void startSwap(MyButton other) {
            if (other != this) {
                Animation first = moveTo(other);
                Animation second = other.moveTo(this);
                startAnimation(first);
                other.startAnimation(second);
            }
        }

        /**
         * Moves the word to the position of another word.
         *
         * @param other The position of the other word and mission object.
         * @return The animation that moves the word to the position of the other word.
         */
        private Animation moveTo(MyButton other) {
            nextText = other.text;
            nextSelected = other.selected;

            Animation animation = new TranslateAnimation(
                    0, other.getX() - getX(),
                    0, other.getY() - getY());
            animation.setDuration(1000);
            return animation;
        }

        @Override
        protected void onAnimationEnd() {
            super.onAnimationEnd();
            this.setText(nextText);
            this.setSelected(nextSelected);
        }
    }

    private final Hashtable<String, MyButton> buttons = new Hashtable<>();

    private final GridLayout grid;
    private int solvedCount = -1;
    private int selectedCount;

    /**
     * Create a word group with the level of difficulty.
     */
    public class WordGroup {
        public boolean solved;
        public int level;
        public String theme;
        public String[] words = new String[4];

        /**
         * Initialize a word group with a difficulty level and a set of options.
         *
         * @param level   difficulty level
         * @param options options needs to be formatted as: theme text \n word#1, word#2, word#3, word#4
         */
        public WordGroup(int level, String options) {
            String[] parts = options.split("[,\n]");
            if (parts.length != 5) {
                throw new IllegalArgumentException("Options needs to be formatted as: theme text\nword#1, word#2, word#3, word#4");
            }
            if (level < 0 || level > 3) {
                throw new IllegalArgumentException("Level needs to be in the range [0..3].");
            }

            this.level = level;
            theme = options;
            for (int i = 0; i < parts.length-1; i++) {
                words[i] = parts[i + 1];
                new MyButton(grid.getContext(), words[i], i, level);
            }
        }

        public boolean getSolved() {
            return solved;
        }

        public void setSolved() {
            solved = true;
            solvedCount++;

            float y = 1000.0f;
            for (MyButton button : buttons.values()) {
                y = Math.min(y, button.getY());
            }

            List<String> wordsToMove = new ArrayList<>();
            for (String word : words) {
                if (buttons.get(word).getY() != y)
                    wordsToMove.add(word);
            }

            for (MyButton button : buttons.values()) {
                if (button.getY() == y && !button.selected) {
                    buttons.get(wordsToMove.remove(0)).startSwap(button);
                }
            }

            grid.postDelayed(() -> {
                // Remove other buttons on this particular row.
                for (String word : words) {
                    MyButton button = buttons.remove(word);
                    if (button != null) {
                        button.setVisibility(View.INVISIBLE);
                        button.setSelected(false);
                        grid.removeView(button);
                    }
                }
                new MyButton(grid.getContext(), theme, level, solvedCount);
            }, 1500);
        }
    }

    private final WordGroup[] wordGroups = new WordGroup[4];

    public Game(GridLayout grid, String[] strings) {
        this.grid = grid;

        if (strings.length != 4) {
            throw new IllegalArgumentException("Need 4 sets of options.");
        }

        for (int i = 0 ; i < strings.length; i++) {
            wordGroups[i] = new WordGroup(i, strings[i]);
        }
    }

    /**
     * Pick a random word from the unsolved word groups.
     *
     * @return A random word from the unsolved word group, or null if all word groups are solved.
     */
    private String pickRandom() {
        int x = (Math.abs(random.nextInt()) % 4);
        int y = Math.abs(random.nextInt()) % 4;
        return wordGroups[y].getSolved() ? null : wordGroups[y].words[x];
    }

    /**
     * Shuffles the positions of the words from the unsolved word groups.
     */
    public void shuffle() {
        HashSet<String> words = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            String from = pickRandom();
            String to = pickRandom();
            if (from != null && !words.contains(from) &&
                    to != null && !words.contains(to)) {
                words.add(from);
                words.add(to);
                buttons.get(from).startSwap(buttons.get(to));
            }
        }
    }

    /**
     * Unselect all the selected words.
     */
    public void deselectAll() {
        for (MyButton button : buttons.values()) {
            button.setSelected(false);
        }
    }

    /**
     * Checks if selected words are in a word group.
     */
    public void submit() {
        for (WordGroup wordGroup : wordGroups) {
            if (!wordGroup.getSolved()) {
                boolean answered = true;
                for (String word : wordGroup.words) {
                    answered = answered && buttons.get(word).selected;
                }
                if (!answered) {
                    continue;
                }

                wordGroup.setSolved();
            }
        }
    }
}
