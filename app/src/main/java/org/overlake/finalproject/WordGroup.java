package org.overlake.finalproject;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Create a word group with the level of difficulty.
 */
public class WordGroup {
    private static final Random random = new Random();
    private static final String DATABASE_NAME = "FinalProjectDB.db";
    public int level;
    public String theme;
    public String[] words;

    /**
     * Initialize a word group with a difficulty level and a set of options.
     *
     * @param theme category description
     * @param level difficulty level
     * @param words options needs to be formatted as: theme text \n word#1, word#2, word#3, word#4
     */
    public WordGroup(String theme, int level, String words) {
        this.level = level;
        this.theme = theme + "\n" + words;
        this.words = words.split(",");
        for (int i = 0; i < this.words.length; i++) {
            this.words[i] = this.words[i].trim();
        }

        if (this.words.length != 4) {
            throw new IllegalArgumentException("Words needs to be formatted as: word#1, word#2, word#3, word#4");
        }
        if (level < 0 || level > 3) {
            throw new IllegalArgumentException("Level needs to be in the range [0..3].");
        }
    }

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

    public static WordGroup[] loadFromDatabase(Context context) {
        DatabaseWrapper db = new DatabaseWrapper(context, DATABASE_NAME, false);
        SQLiteDatabase db2 = db.getWritableDatabase();
        Cursor cursor = db2.rawQuery("SELECT * FROM Connections", null);

        cursor.moveToFirst();

        int categoryIndex = cursor.getColumnIndex("category");
        int difficultyIndex = cursor.getColumnIndex("difficulty");
        int wordsIndex = cursor.getColumnIndex("words");

        List<WordGroup> wordGroups = new ArrayList<>();
        do {
            wordGroups.add(new WordGroup(
                    cursor.getString(categoryIndex),
                    cursor.getInt(difficultyIndex) - 1,
                    cursor.getString(wordsIndex)));
        } while (cursor.moveToNext());
        cursor.close();
        db.close();
        db2.close();

        List<WordGroup> wordGroupSelected = new ArrayList<>();
        while (wordGroupSelected.size() < 4) {
            WordGroup wordGroup = wordGroups.remove(random.nextInt(wordGroups.size()));
            if (wordGroup.canAdd(wordGroupSelected)) {
                wordGroupSelected.add(wordGroup);
            }
        }

        return wordGroupSelected.toArray(new WordGroup[0]);
    }
}
