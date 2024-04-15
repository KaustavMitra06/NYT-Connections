package org.overlake.finalproject;

import android.graphics.Color;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.GridLayout;

import java.util.ArrayList;
import java.util.HashSet;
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

    private final GridLayout grid;
    private int solvedCount = -1;
    private int selectedCount;

    /**
     * Stores a description of the word group and then the individual words.
     * The word group description spans four grid cells, and the individual words span only one cell.
     */
    public class Word {
        public String text;
        public Button button;
        public boolean selected;

        // (x,y) coordinates where word is placed in the grid.
        public int x;

        // -1 if the word group is not solved.
        public int y;

        public Word(String text, int i, int j) {
            this.text = text.trim();
            x = i > 0 ? i - 1 : i;
            y = i > 0 ? j : -1;
            button = createButton(text);
            button.setTag(this);
            button.setTextSize(12f);
            button.setTextColor(Color.BLACK);
            button.setVisibility(i == 0 ? View.INVISIBLE : View.VISIBLE);
            button.setBackgroundResource(i == 0 ? drawables[j] : R.drawable.rectangle_button_unselected);
            if (i != 0) {
                // Allow only words to be clickable, not the word group.
                button.setOnClickListener(v -> {
                    if (selected || selectedCount < 4) {
                        selected = !selected;
                        selectedCount += selected ? 1 : -1;
                        v.setBackgroundResource(selected ? R.drawable.rectangle_button_selected : R.drawable.rectangle_button_unselected);
                    }
                });
            }
        }

        public boolean isFirst() {
            return text.contains("\n");
        }


        /**
         * Moves the word to the position of another word.
         *
         * @param other The position of the other word and mission object.
         * @return The animation that moves the word to the position of the other word.
         */
        public Animation moveTo(Word other) {
            final int finalX = other.x;
            final int finalY = other.y;

            Animation animation = new TranslateAnimation(
                    0, other.button.getX() - button.getX(),
                    0, other.button.getY() - button.getY());
            animation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {
                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    x = finalX;
                    y = finalY;
                    button.setLayoutParams(getLayoutParams());
                }

                @Override
                public void onAnimationRepeat(Animation animation) {
                }
            });
            animation.setDuration(1000);
            return animation;
        }

        public void swapPositions(Word other, boolean animate) {
            if (animate && other != this) {
                Animation first = moveTo(other);
                Animation second = other.moveTo(this);
                button.startAnimation(first);
                other.button.startAnimation(second);
            }
        }

        /**
         * Calculate grid location for the word. If it is the word group description, make the
         * word span four cells. Otherwise, make it span only one cell.
         *
         * @return gridlayout.LayoutParams object for the word.
         */
        public GridLayout.LayoutParams getLayoutParams() {
            GridLayout.LayoutParams layoutParams = new GridLayout.LayoutParams();
            layoutParams.width = 220; //GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.height = 220;// GridLayout.LayoutParams.WRAP_CONTENT;
            layoutParams.columnSpec = GridLayout.spec(x, getSpan(), 1.f);
            layoutParams.rowSpec = GridLayout.spec(y, 1, 1.f);
            return layoutParams;
        }

        private int getSpan() {
            return isFirst() ? 4 : 1;
        }
    }

    /**
     * Create a word group with the level of difficulty.
     */
    public class WordGroup {
        public int level;
        public Word[] words = new Word[5];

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
            for (int i = 0; i < parts.length; i++) {
                words[i] = new Word(i == 0 ? options : parts[i], i, level);
            }
        }

        public boolean getSolved() {
            return words[0].y != -1;
        }
    }

    private final WordGroup[] wordGroups = new WordGroup[4];

    public Game(GridLayout grid, String[] strings) {
        this.grid = grid;

        if (strings.length != 4) {
            throw new IllegalArgumentException("Need 4 sets of options.");
        }

        for (int i = 0; i < strings.length; i++) {
            wordGroups[i] = new WordGroup(i, strings[i]);
        }
    }

    /**
     * Pick a random word from the unsolved word groups.
     *
     * @return A random word from the unsolved word group, or null if all word groups are solved.
     */
    private Word pickRandom() {
        int x = (Math.abs(random.nextInt()) % 4) + 1;
        int y = Math.abs(random.nextInt()) % 4;
        return wordGroups[y].getSolved() ? null : wordGroups[y].words[x];
    }

    /**
     * Shuffles the positions of the words from the unsolved word groups.
     */
    public void shuffle() {
        // Ensure that you don't shuffle same words more than once.
        HashSet<Word> words = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            Word from = pickRandom();
            Word to = pickRandom();
            if (from != null && to != null && !words.contains(from) && !words.contains(to)) {
                from.swapPositions(to, true);
                words.add(from);
                words.add(to);
            }
        }
    }

    /**
     * Unselect all the selected words.
     */
    public void deselectAll() {
        for (WordGroup wordGroup : wordGroups) {
            for (Word word : wordGroup.words) {
                if (!word.isFirst()) {
                    word.selected = false;
                    word.button.setBackgroundResource(R.drawable.rectangle_button_unselected);
                }
            }
        }
        selectedCount = 0;
    }

    /**
     * Checks if selected words are in a word group.
     */
    public void submit() {
        for (WordGroup wordGroup : wordGroups) {
            if (!wordGroup.getSolved()) {
                boolean answered = true;
                for (Word word : wordGroup.words) {
                    answered = answered && (word.isFirst() || word.selected);
                }
                if (!answered) {
                    // Not all words were selected.
                    continue;
                }

                // Select words that are not on the top row where the solution is.
                // Find x indices where words are in the right position.
                solvedCount++;
                List<Word> wordsToMove = new ArrayList<>();
                HashSet<Integer> slots = new HashSet<>();
                for (Word word : wordGroup.words) {
                    if (word.isFirst()) {
                        word.y = solvedCount;
                    } else if (word.y == solvedCount) {
                        slots.add(word.x);
                    } else {
                        wordsToMove.add(word);
                    }
                }

                // Move words that are not in the top row to open slots in there.
                for (Word word : wordsToMove) {
                    for (int x = 0; x < 4; x++) {
                        if (!slots.contains(x)) {
                            slots.add(x);
                            Word other = findWord(x, solvedCount);
                            word.swapPositions(other, true);
                            break;
                        }
                    }
                }

                // Make the words invisible and the word group theme visible.
                grid.postDelayed(() -> {
                    for (Word word : wordGroup.words) {
                        word.button.setVisibility(word.isFirst() ? View.VISIBLE : View.INVISIBLE);
                    }
                    setupGrid(grid);
                    selectedCount = 0;
                }, 1500);
            }
        }
    }

    /**
     * Sets up the grid with the word groups and their positions.
     *
     * @param grid The grid layout to add the buttons to.
     */
    public void setupGrid(GridLayout grid) {
        grid.removeAllViews();
        for (WordGroup wordGroup : wordGroups) {
            for (Word word : wordGroup.words) {
                if (word.button.getVisibility() == View.VISIBLE) {
                    grid.addView(word.button, word.getLayoutParams());
                }
            }
        }
    }

    /**
     * Creates the button for a word.
     *
     * @param text the text for that button.
     * @return button with the right colors and text.
     */
    private Button createButton(String text) {
        Button button = new Button(grid.getContext());
        button.setText(text);
        button.setTextSize(12f);
        button.setTextColor(Color.BLACK);
        button.setBackgroundResource(R.drawable.rectangle_button_unselected);
        return button;
    }

    /**
     * Finds a word in the grid based on its coordinates.
     *
     * @param x coordinate in the grid.
     * @param y coordinate in the grid.
     * @return word object if found in the grid, null otherwise.
     */
    private Word findWord(int x, int y) {
        for (WordGroup wordGroup : wordGroups) {
            for (Word word : wordGroup.words) {
                if (!word.isFirst() && word.x == x && word.y == y) {
                    return word;
                }
            }
        }
        return null;
    }
}