package org.overlake.finalproject;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Create a word group with the level of difficulty.
 */
public class WordGroup {
    private static final String DATABASE_NAME = "FinalProjectDB.db";
    public final int level;
    public final String theme;
    public final String themeWithWords;
    public final String[] words;
    public final int used;

    /**
     * Initialize a word group with a difficulty level and a set of options.
     *
     * @param theme category description
     * @param level difficulty level
     * @param words needs to be formatted as: word#1, word#2, word#3, word#4
     * @param used  number of times used
     */
    public WordGroup(String theme, int level, String words, int used) {
        this.level = level;
        this.themeWithWords = theme + "\n" + words;
        this.theme = theme;
        this.words = words.split(",");
        this.used = used;
        for (int i = 0; i < this.words.length; i++) {
            this.words[i] = this.words[i].trim();
        }

        if (this.words.length != 4) {
            throw new IllegalArgumentException("Four words needs to be comma separated.");
        }
        if (level < 0 || level > 3) {
            throw new IllegalArgumentException("Level needs to be in the range [0..3].");
        }
    }

    /**
     * When selecting themes from the database, check that the selection spans all 4 levels,
     * and the words are all unique.
     *
     * @param wordGroups list of word groups that have been selected.
     * @return true if the current word group can be added.
     */
    public boolean canAdd(List<WordGroup> wordGroups) {
        for (WordGroup group : wordGroups) {
            if (group.level == level) {
                return false;
            }
            for (String word : group.words) {
                if (Arrays.asList(words).contains(word)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Load all word groups from the database and provide a random selection of 4 word groups
     * that are from different levels and have distinct words.
     *
     * @param context application context.
     * @return word groups to run a game.
     */
    public static WordGroup[] loadFromDatabase(Context context) {
        try (DatabaseWrapper db = new DatabaseWrapper(context, DATABASE_NAME, false);
             SQLiteDatabase writeDB = db.getWritableDatabase();
             Cursor cursor = writeDB.rawQuery(context.getString(R.string.sql_select_words), null)) {

            cursor.moveToFirst();

            int categoryIndex = cursor.getColumnIndex("category");
            int difficultyIndex = cursor.getColumnIndex("difficulty");
            int wordsIndex = cursor.getColumnIndex("words");
            int usedIndex = cursor.getColumnIndex("used");

            // Read all the word lists into memory.
            TreeMap<Integer, List<WordGroup>> wordGroupMap = new TreeMap<>();
            do {
                WordGroup wordGroup = new WordGroup(
                        cursor.getString(categoryIndex),
                        cursor.getInt(difficultyIndex) - 1,
                        cursor.getString(wordsIndex),
                        cursor.getInt(usedIndex));
                wordGroupMap.computeIfAbsent(wordGroup.used, k -> new ArrayList<>()).add(wordGroup);
            } while (cursor.moveToNext());

            // Select words from different categories.
            List<WordGroup> wordGroupSelected = new ArrayList<>();
            for (Map.Entry<Integer, List<WordGroup>> entry : wordGroupMap.entrySet()) {
                while (wordGroupSelected.size() < 4 && !entry.getValue().isEmpty()) {
                    WordGroup wordGroup = Utilities.removeRandomItem(entry.getValue());
                    if (wordGroup.canAdd(wordGroupSelected)) {
                        wordGroupSelected.add(wordGroup);
                    }
                }
            }

            // Update used count on the words that have been selected.
            for (WordGroup wordGroup : wordGroupSelected) {
                writeDB.execSQL(context.getString(R.string.sql_update_words_used, wordGroup.theme));
            }

            return wordGroupSelected.toArray(new WordGroup[0]);
        }
    }
}