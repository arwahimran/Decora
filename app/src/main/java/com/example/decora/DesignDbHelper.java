package com.example.decora;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DesignDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "decora.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "designs";

    private static DesignDbHelper instance;
    private final Context appContext;

    public static synchronized DesignDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DesignDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DesignDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        appContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "prompt TEXT, "
                + "style TEXT, "
                + "original_uri TEXT, "
                + "result_uri TEXT, "
                + "favorite INTEGER DEFAULT 0, "
                + "created_at INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ---------- Create ----------
    public long insertDesign(Design d) {
        ContentValues cv = new ContentValues();
        cv.put("user_email", d.userEmail.toLowerCase());
        cv.put("title", d.title);
        cv.put("prompt", d.prompt);
        cv.put("style", d.style);
        cv.put("original_uri", d.originalUri);
        cv.put("result_uri", d.resultUri);
        cv.put("favorite", d.favorite ? 1 : 0);
        cv.put("created_at", d.createdAt);
        return getWritableDatabase().insert(TABLE, null, cv);
    }

    // ---------- Read ----------
    public List<Design> getDesigns(String email, boolean favoritesOnly) {
        List<Design> list = new ArrayList<>();
        String selection = "user_email = ?" + (favoritesOnly ? " AND favorite = 1" : "");
        try (Cursor c = getReadableDatabase().query(TABLE, null, selection,
                new String[]{email.toLowerCase()}, null, null, "created_at DESC")) {
            while (c.moveToNext()) {
                Design d = new Design();
                d.id = c.getLong(c.getColumnIndexOrThrow("id"));
                d.userEmail = c.getString(c.getColumnIndexOrThrow("user_email"));
                d.title = c.getString(c.getColumnIndexOrThrow("title"));
                d.prompt = c.getString(c.getColumnIndexOrThrow("prompt"));
                d.style = c.getString(c.getColumnIndexOrThrow("style"));
                d.originalUri = c.getString(c.getColumnIndexOrThrow("original_uri"));
                d.resultUri = c.getString(c.getColumnIndexOrThrow("result_uri"));
                d.favorite = c.getInt(c.getColumnIndexOrThrow("favorite")) == 1;
                d.createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"));
                list.add(d);
            }
        }
        return list;
    }

    // ---------- Update ----------
    public void updateTitle(long id, String title) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        getWritableDatabase().update(TABLE, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void setFavorite(long id, boolean favorite) {
        ContentValues cv = new ContentValues();
        cv.put("favorite", favorite ? 1 : 0);
        getWritableDatabase().update(TABLE, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    // ---------- Delete ----------
    public void deleteDesign(long id) {
        getWritableDatabase().delete(TABLE, "id = ?", new String[]{String.valueOf(id)});
    }

    // ---------- Sample data (once per user) ----------
    public void seedSamplesIfNeeded(String email) {
        SharedPreferences sp = appContext.getSharedPreferences("decora_seed", Context.MODE_PRIVATE);
        String key = "seeded_" + email.toLowerCase();
        if (sp.getBoolean(key, false)) return;

        String[][] samples = {
                {"Cozy Scandinavian Living Room", "Warm light wood, white walls, soft beige sofa, wool throws and plants", "Scandinavian"},
                {"Modern Minimal Bedroom", "Clean lines, neutral grey tones, hidden storage and soft ambient lighting", "Modern"},
                {"Boho Reading Corner", "Rattan chair, layered rugs, macrame wall art and warm string lights", "Boho"},
                {"Industrial Loft Kitchen", "Exposed brick, black metal shelves, concrete counters and pendant lamps", "Industrial"}
        };
        for (String[] s : samples) {
            insertDesign(new Design(email, s[0], s[1], s[2], null, null));
        }
        sp.edit().putBoolean(key, true).apply();
    }
}