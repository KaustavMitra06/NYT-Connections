package org.overlake.finalproject;

import android.graphics.Point;
import android.widget.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Map words to buttons in the grid layout.
 * When themes are solved, the 4 buttons for the words are replaced with a single button
 * that spans all the columns of the grid layout. Theme buttons are not put in the map.
 */
public class MyButtonsHash extends Hashtable<String, MyButton> {
    private final GridLayout grid;
    private final boolean isMultiPlayer;
    private final GameNotification notification;
    private final List<HashSet<String>> submitHistory;
    private int solvedCount = 0;
    private int selectedCount;
    private int animationCount;

    // List of actions that track cleanup operations after animation ends.
    public final List<BooleanSupplier> onEndAnimationActions = new ArrayList<>();

    /**
     * Create a mapping of words to buttons.
     *
     * @param grid          grid layout where the buttons are to be placed.
     * @param notification  to let the game know when states change.
     * @param wordGroups    All 4 word groups that are part of the current game.
     * @param isMultiPlayer true if multiplayer game, false if single player.
     */
    public MyButtonsHash(GridLayout grid, GameNotification notification, WordGroup[] wordGroups, boolean isMultiPlayer) {
        super();
        this.grid = grid;
        this.isMultiPlayer = isMultiPlayer;
        this.notification = notification;
        this.submitHistory = new ArrayList<>();

        String[] allWords = new String[16];
        for (int i = 0; i < wordGroups.length; i++) {
            System.arraycopy(wordGroups[i].words, 0, allWords, i * 4, 4);
        }
        addWords(allWords);
    }

    public boolean isMultiPlayer() {
        return isMultiPlayer;
    }

    /**
     * Get the number of words selected.
     *
     * @return the current count of words that are selected.
     */
    public int getSelectedCount() {
        return selectedCount;
    }

    /**
     * Update the current number of words selected and notify the change.
     *
     * @param increment either +1 or -1 to update the words selected.
     */
    public void updateSelectedCount(int increment) {
        this.selectedCount += increment;
        this.notification.onSelectedChange(this.selectedCount);
    }

    /**
     * Get the number of animations that are in progress.
     *
     * @return the current count of all animations.
     */
    public int getAnimationCount() {
        return animationCount;
    }

    /**
     * Update the current number of animations pending.
     *
     * @param increment either +1 or -1 to update the animations.
     */
    public void updateAnimation(int increment) {
        if (Math.abs(increment) != 1) {
            throw new IllegalArgumentException("Increment must be 1 or -1 for notifications.");
        }
        int prevCount = animationCount;
        animationCount += increment;

        // Notify when animation is stopped (i.e. 1 going to 0) or started (i.e. 0 going to 1).
        if (animationCount < 2 && prevCount < 2) {
            if (animationCount == 0) {
                // Animation stopped, run cleanup actions.
                while (!onEndAnimationActions.isEmpty()) {
                    onEndAnimationActions.remove(0).getAsBoolean();
                }
            }
            this.notification.onAnimation(this.animationCount > 0);
        }
    }

    /**
     * Add words to the grid by shuffling the positions where the words will go.
     *
     * @param words List of 4x4 (or 16) words.
     */
    private void addWords(String[] words) {
        // Shuffle positions where words are initially to be placed.
        List<Point> points = new ArrayList<>();
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                points.add(new Point(x, y));
            }
        }

        // Add words to random positions on the grid.
        for (String word : words) {
            Point point = Utilities.removeRandomItem(points);
            put(word, new MyButton(this, grid, word, point.x, point.y));
        }
    }

    /**
     * Remove words that have been solved. Words are expected to be on the same row.
     *
     * @param words from the theme that has been solved and put in the right row.
     */
    public void removeWords(String[] words) {
        for (String word : words) {
            MyButton button = get(word);
            if (button != null) button.remove();
        }
    }

    /**
     * Get the list of words that are selected in the grid.
     *
     * @return selected word list.
     */
    private List<String> getWordsSelected() {
        List<String> wordsSelected = new ArrayList<>();
        for (MyButton button : values()) {
            if (button.getSelected()) {
                wordsSelected.add(button.getText().toString());
            }
        }
        return wordsSelected;
    }

    /**
     * Check against the history of selections to see if a new set is selected. If it is new,
     * record the new selection.
     *
     * @return true if it is a new selection.
     */
    public boolean validSelection() {
        HashSet<String> wordsSelected = new HashSet<>(getWordsSelected());
        for (HashSet<String> oldSelection : submitHistory) {
            if (wordsSelected.containsAll(oldSelection)) {
                return false;
            }
        }
        submitHistory.add(wordsSelected);
        return true;
    }

    /**
     * Get the count of the selected words from the theme.
     *
     * @param wordGroup the words to compare the selection against.
     * @return count of selected words that are part of the theme.
     */
    public int allWordsSelected(WordGroup wordGroup) {
        int answered = 0;
        for (String word : wordGroup.words) {
            MyButton button = get(word);
            answered += button != null && button.getSelected() ? 1 : 0;
        }
        return answered;
    }

    /**
     * Start jiggling the selected buttons through animation.
     */
    public void jiggleIncorrectSelection() {
        for (MyButton button : values()) {
            if (button.getSelected()) {
                button.startJiggle();
            }
        }
    }

    /**
     * If a theme is solved, move the buttons to the solved row, replace the buttons with the
     * theme button and notify game about the newly solved row.
     *
     * @param wordGroup theme that is solved.
     */
    public void setSolved(WordGroup wordGroup) {
        solvedCount++;

        // Find row where buttons are to be placed.
        float y = Float.MAX_VALUE;
        for (MyButton button : values()) {
            y = Math.min(y, button.getY());
        }

        // Find words that are not on the correct row.
        List<String> wordsToMove = new ArrayList<>();
        for (String word : wordGroup.words) {
            MyButton button = get(word);
            if (button != null && button.getY() != y)
                wordsToMove.add(word);
        }

        // Special case of ending animation and we need to clean up word group.
        MyButtonsHash buttonsHash = this;
        onEndAnimationActions.add(() -> {
            removeWords(wordGroup.words);
            new MyButton(buttonsHash, grid, wordGroup.themeWithWords, wordGroup.level, solvedCount - 1);
            notification.onSolved(solvedCount);
            return true;
        });

        updateAnimation(1);
        for (MyButton button : values()) {
            if (button.getY() == y && !button.getSelected()) {
                MyButton other = get(wordsToMove.remove(0));
                if (other != null) other.startSwap(button);
            }
        }
        updateAnimation(-1);
    }

    public void enqueueLost(BooleanSupplier endGame) {
        updateAnimation(1);
        onEndAnimationActions.add(endGame);
        updateAnimation(-1);
    }

    /**
     * Indicate "Lost" status as a row.
     */
    public void setLostStatus() {
        String lost = grid.getResources().getString(R.string.lost_better_luck_next_time);
        new MyButton(this, grid, lost, 4, solvedCount);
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
            MyButton button1 = Utilities.removeRandomItem(buttons);
            MyButton button2 = Utilities.removeRandomItem(buttons);
            button1.startSwap(button2);
        }
    }
}