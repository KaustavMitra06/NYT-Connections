package org.overlake.finalproject;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Create a word group with the level of difficulty.
 */
public class WordGroup {
    private static final String DATABASE_NAME = "FinalProjectDB.db";
    public final int level;
    public final String theme;
    public final String[] words;

    /**
     * Initialize a word group with a difficulty level and a set of options.
     *
     * @param theme category description
     * @param level difficulty level
     * @param words needs to be formatted as: word#1, word#2, word#3, word#4
     */
    public WordGroup(String theme, int level, String words) {
        this.level = level;
        this.theme = theme + "\n" + words;
        this.words = words.split(",");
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
        List<WordGroup> wordGroups;
        try (DatabaseWrapper db = new DatabaseWrapper(context, DATABASE_NAME, false);
             SQLiteDatabase writeDB = db.getWritableDatabase();
             Cursor cursor = writeDB.rawQuery("SELECT * FROM Connections", null)) {

            cursor.moveToFirst();

            int categoryIndex = cursor.getColumnIndex("category");
            int difficultyIndex = cursor.getColumnIndex("difficulty");
            int wordsIndex = cursor.getColumnIndex("words");

            wordGroups = new ArrayList<>();
            do {
                wordGroups.add(new WordGroup(
                        cursor.getString(categoryIndex),
                        cursor.getInt(difficultyIndex) - 1,
                        cursor.getString(wordsIndex)));
            } while (cursor.moveToNext());
        }

        List<WordGroup> wordGroupSelected = new ArrayList<>();
        while (wordGroupSelected.size() < 4) {
            WordGroup wordGroup = Utilities.removeRandomItem(wordGroups);
            if (wordGroup.canAdd(wordGroupSelected)) {
                wordGroupSelected.add(wordGroup);
            }
        }

        return wordGroupSelected.toArray(new WordGroup[0]);
    }
}