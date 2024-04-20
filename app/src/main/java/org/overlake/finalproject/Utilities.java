package org.overlake.finalproject;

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
}