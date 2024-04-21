package org.overlake.finalproject;

import android.view.View;
import android.widget.Button;

import java.util.List;
import java.util.Random;

/**
 * Utilities class that contains helper functions.
 */
public class Utilities {
    private static final Random random = new Random();

    /**
     * Get a random item from the list.
     *
     * @param lst list of items (and must be not empty).
     * @param <E> is the item type of the list.
     * @return a random item removed from the list.
     */
    public static <E> E removeRandomItem(List<E> lst) {
        return lst.remove(random.nextInt(lst.size()));
    }


    /**
     * With custom button resources, select the background depending on the state of the button.
     *
     * @param button  button to be enabled or disabled.
     * @param enabled the state of the button.
     */
    public static void updateEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setBackgroundResource(enabled ?
                R.drawable.rectangle_button_default :
                R.drawable.rectangle_button_selected);
    }

    /**
     * Update visibility of the button.
     *
     * @param button  button to be made visible or invisible.
     * @param visible true if the button should be visible.
     */
    public static void updateVisibility(Button button, boolean visible) {
        button.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }
}