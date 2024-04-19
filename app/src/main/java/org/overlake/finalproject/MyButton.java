package org.overlake.finalproject;

import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.GridLayout;

/**
 * MyButton class that manages the button within the grid.
 */
public class MyButton extends androidx.appcompat.widget.AppCompatButton {
    public static final int[] drawables = {
            R.drawable.rectangle_button_level0,
            R.drawable.rectangle_button_level1,
            R.drawable.rectangle_button_level2,
            R.drawable.rectangle_button_level3
    };

    private final GridLayout grid;
    private final MyButtonsHash buttonsHash;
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
     * @param grid Grid layout where the button is to be placed.
     * @param text the text for that button.
     * @param x    the column index for that button.
     * @param y    the row index for that button.
     */
    public MyButton(MyButtonsHash buttonsHash, GridLayout grid, String text, int x, int y) {
        super(grid.getContext());
        this.buttonsHash = buttonsHash;
        this.grid = grid;

        isTheme = text.contains("\n");

        setTextSize(12f);
        setTextColor(Color.BLACK);
        setText(text);
        setSelected(false);

        if (isTheme) {
            setBackgroundResource(drawables[x]);
        } else {
            setOnClickListener(v -> {
                if (selected || buttonsHash.getSelectedCount() < 4) {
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

    public void remove() {
        setVisibility(View.INVISIBLE);
        setSelected(false);
        buttonsHash.remove(this.text);
        grid.removeView(this);
    }

    private void setText(String text) {
        this.text = text;

        // Highlight the top line.
        SpannableString spanString = new SpannableString(text);
        int index = text.indexOf('\n');
        spanString.setSpan(boldStyle, 0, index == -1 ? text.length() : index, 0);
        super.setText(spanString);

        if (!isTheme) {
            buttonsHash.put(text, this);
        }
    }

    public boolean getSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        if (this.selected != selected) {
            this.selected = selected;
            buttonsHash.updateSelectedCount(selected ? 1 : -1);
        }
        setBackgroundResource(selected ? R.drawable.rectangle_button_selected : R.drawable.rectangle_button_unselected);
    }

    public boolean startSwap(MyButton other) {
        if (other != this) {
            Animation first = moveTo(other);
            Animation second = other.moveTo(this);
            buttonsHash.updateAnimation(1);
            buttonsHash.updateAnimation(1);
            startAnimation(first);
            other.startAnimation(second);
            return true;
        }
        return false;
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
        buttonsHash.updateAnimation(-1);
    }
}