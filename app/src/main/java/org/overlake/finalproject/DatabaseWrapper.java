package org.overlake.finalproject;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Database wrapper to interact with SQLite.
 * Inspired from <a href="https://stackoverflow.com/a/13435246">StackOverflow</a> article.
 */
public class DatabaseWrapper extends SQLiteOpenHelper {
    public DatabaseWrapper(Context context, String name, boolean overwrite) {
        super(context, getFileName(context, name), null, 1);
        copyDatabase(context, name, overwrite);
    }

    /**
     * Use the prepared database from assets and not create a new one.
     *
     * @param db The database.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    /**
     * Use the prepared database and not upgrade it.
     *
     * @param db         The database.
     * @param oldVersion The old database version.
     * @param newVersion The new database version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    /**
     * Copy database from assets into the file.
     * <a href="https://stackoverflow.com/a/8052459">Reference to StackOverflow post.</a>
     *
     * @param context   Context for the app.
     * @param name      Filename of the database (includes .db).
     * @param overwrite If the database is to be overwritten.
     */
    private void copyDatabase(Context context, String name, boolean overwrite) {
        try {
            File file = new File(getFileName(context, name));
            File dir = file.getParentFile();
            if ((dir != null && dir.mkdirs()) || overwrite || !file.exists()) {
                // Copy file from assets.
                try (InputStream inputStream = context.getAssets().open(name);
                     OutputStream outputStream = new FileOutputStream(file.getPath())) {
                    byte[] data = new byte[4096];
                    int length;
                    while ((length = inputStream.read(data)) > 0) {
                        outputStream.write(data, 0, length);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Calculate filename of the database.
     *
     * @param context Application context.
     * @param name    Database filename including .db extension.
     * @return Path to the database file.
     */
    private static String getFileName(Context context, String name) {
        return context.getApplicationInfo().dataDir + "/databases/" + name;
    }
}