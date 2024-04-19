package org.overlake.finalproject;

import android.graphics.Point;
import android.widget.GridLayout;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Random;

public class MyButtonsHash extends Hashtable<String, MyButton> {
    private static final Random random = new Random();
    private final GridLayout grid;
    private final GameNotification notification;
    private int solvedCount = 0;
    private int selectedCount;
    private int animationCount;

    public MyButtonsHash(GridLayout grid, GameNotification notification, WordGroup[] wordGroups) {
        super();
        this.grid = grid;
        this.notification = notification;

        String[] allWords = new String[16];
        for (int i = 0; i < wordGroups.length; i++) {
            System.arraycopy(wordGroups[i].words, 0, allWords, i * 4, 4);
        }
        addWords(allWords);
    }

    public int getSelectedCount() {
        return selectedCount;
    }

    public void updateSelectedCount(int increment) {
        this.selectedCount += increment;
        this.notification.onSelectedChange(this.selectedCount);
    }

    public void updateAnimation(int increment) {
        this.animationCount += increment;
        if (this.animationCount < 2) {
            this.notification.onAnimation(this.animationCount > 0);
        }
    }

    public void addWords(String[] words) {
        // Shuffle positions where words are initially to be placed.
        List<Point> points = new ArrayList<>();
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                points.add(new Point(x, y));
            }
        }

        // Add words to random positions on the grid.
        for (String word : words) {
            Point point = points.remove(Math.abs(random.nextInt(points.size())));
            put(word, new MyButton(this, grid, word, point.x, point.y));
        }
    }

    public void removeWords(String[] words) {
        for (String word : words) {
            get(word).remove();
        }
    }

    public boolean areAllWordsSelected(WordGroup wordGroup) {
        boolean answered = true;
        for (String word : wordGroup.words) {
            MyButton button = get(word);
            answered = answered && button != null && button.getSelected();
        }
        return answered;
    }

    public void setSolved(WordGroup wordGroup) {
        solvedCount++;

        float y = Float.MAX_VALUE;
        for (MyButton button : values()) {
            y = Math.min(y, button.getY());
        }

        List<String> wordsToMove = new ArrayList<>();
        for (String word : wordGroup.words) {
            if (get(word).getY() != y)
                wordsToMove.add(word);
        }

        boolean anyAnimation = false;
        for (MyButton button : values()) {
            if (button.getY() == y && !button.getSelected()) {
                anyAnimation = get(wordsToMove.remove(0)).startSwap(button) || anyAnimation;
            }
        }

        grid.postDelayed(() -> {
            removeWords(wordGroup.words);
            new MyButton(this, grid, wordGroup.theme, wordGroup.level, solvedCount - 1);
            this.notification.onSolved(solvedCount);
        }, anyAnimation ? 1500 : 0);
    }

    /**
     * Unselect all the selected words.
     */
    public void deselectAll() {
        for (MyButton button : values()) {
            button.setSelected(false);
        }
    }

    /**
     * Shuffles the positions of the buttons in the grid.
     */
    public void shuffle() {
        List<MyButton> buttons = new ArrayList<>(values());

        // Now select two buttons at random from the hashset and swap.
        while (!buttons.isEmpty()) {
            MyButton button1 = buttons.remove(Math.abs(random.nextInt(buttons.size())));
            MyButton button2 = buttons.remove(Math.abs(random.nextInt(buttons.size())));
            button1.startSwap(button2);
        }
    }
}