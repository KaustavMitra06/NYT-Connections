package org.overlake.finalproject;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseWrapper extends SQLiteOpenHelper {

    public DatabaseWrapper(@Nullable Context context, @Nullable String name, boolean overwrite) {
        super(context, context.getApplicationInfo().dataDir + "/databases/" + name, null, 1);
        copyDatabase(context, name, overwrite);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    private void copyDatabase(Context context, String name, boolean overwrite) {
        try {
            File file = new File(context.getApplicationInfo().dataDir + "/databases/" + name);
            file.getParentFile().mkdirs();
            if (overwrite || !file.exists()) {
                // Copy file from assets.
                try (InputStream inputStream = context.getAssets().open(name)) {
                    try (OutputStream outputStream = new FileOutputStream(file.getPath())) {
                        byte[] data = new byte[inputStream.available()];
                        inputStream.read(data);
                        outputStream.write(data);
                    }
                }
            }
        } catch (Exception e) {
        }
    }
}