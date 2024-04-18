package org.overlake.finalproject;

/**
 * Create a word group with the level of difficulty.
 */
public class WordGroup {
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
        System.arraycopy(parts, 1, words, 0, parts.length - 1);
    }
}
