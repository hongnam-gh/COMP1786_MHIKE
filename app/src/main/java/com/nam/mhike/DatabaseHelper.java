package com.nam.mhike;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mhike.db";
    private static final int DATABASE_VERSION = 4;

    // HIKE TABLE
    public static final String TABLE_HIKES = "hikes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_COST = "cost";
    public static final String COLUMN_ORGANIZER = "organizer";

    // OBSERVATIONS TABLE
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String OBS_COLUMN_ID = "_id";
    public static final String OBS_COLUMN_HIKE_ID = "hike_id";
    public static final String OBS_COLUMN_OBSERVATION = "observation";
    public static final String OBS_COLUMN_TIME = "time";
    public static final String OBS_COLUMN_COMMENT = "comment";
    public static final String OBS_COLUMN_LOCATION = "location_data";
    public static final String OBS_COLUMN_IMAGE_PATH = "image_path";

    private static final String TABLE_CREATE_HIKES =
            "CREATE TABLE " + TABLE_HIKES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_PARKING + " TEXT NOT NULL, " +
                    COLUMN_LENGTH + " REAL NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_COST + " REAL NOT NULL, " +
                    COLUMN_ORGANIZER + " TEXT" +
                    ");";

    private static final String TABLE_CREATE_OBSERVATIONS =
            "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                    OBS_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    OBS_COLUMN_HIKE_ID + " INTEGER NOT NULL, " +
                    OBS_COLUMN_OBSERVATION + " TEXT NOT NULL, " +
                    OBS_COLUMN_TIME + " TEXT NOT NULL, " +
                    OBS_COLUMN_COMMENT + " TEXT, " +
                    OBS_COLUMN_LOCATION + " TEXT, " +
                    OBS_COLUMN_IMAGE_PATH + " TEXT, " +
                    " FOREIGN KEY (" + OBS_COLUMN_HIKE_ID + ") REFERENCES " +
                    TABLE_HIKES + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE_HIKES);
        db.execSQL(TABLE_CREATE_OBSERVATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_OBSERVATIONS + " ADD COLUMN " + OBS_COLUMN_LOCATION + " TEXT DEFAULT '';");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_OBSERVATIONS + " ADD COLUMN " + OBS_COLUMN_IMAGE_PATH + " TEXT DEFAULT '';");
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) db.execSQL("PRAGMA foreign_keys=ON;");
    }

    // --- HIKE METHODS ---

    public long insertHike(String name, String location, String date, String parking, double length, String difficulty, String description, double cost, String organizer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PARKING, parking);
        values.put(COLUMN_LENGTH, length);
        values.put(COLUMN_DIFFICULTY, difficulty);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_COST, cost);
        values.put(COLUMN_ORGANIZER, organizer);
        long id = db.insert(TABLE_HIKES, null, values);
        db.close();
        return id;
    }

    public Hike getHikeById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIKES,
                null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);
        Hike hike = null;
        if (cursor != null && cursor.moveToFirst()) {
            hike = cursorToHike(cursor);
        }
        if (cursor != null) cursor.close();
        db.close();
        return hike;
    }

    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HIKES, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToHike(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Hike> searchHikes(String query) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HIKES + " WHERE " + COLUMN_NAME + " LIKE ?", new String[]{"%" + query + "%"});
        if (cursor.moveToFirst()) {
            do { list.add(cursorToHike(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // --- ADVANCED SEARCH ---
    public List<Hike> searchHikesAdvanced(Boolean parking, String difficulty, double minCost) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_HIKES + " WHERE 1=1";
        List<String> args = new ArrayList<>();

        if (parking != null && parking) {
            query += " AND " + COLUMN_PARKING + " = ?";
            args.add("Yes"); // giả sử cột parking lưu "Yes"/"No"
        }

        if (difficulty != null && !difficulty.equals("Any")) {
            query += " AND " + COLUMN_DIFFICULTY + " = ?";
            args.add(difficulty);
        }

        if (minCost > 0) {
            query += " AND " + COLUMN_COST + " >= ?";
            args.add(String.valueOf(minCost));
        }

        Cursor cursor = db.rawQuery(query, args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do { list.add(cursorToHike(cursor)); } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    private Hike cursorToHike(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        String parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING));
        double length = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH));
        String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
        double cost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_COST));
        String organizer = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANIZER));
        return new Hike(id, name, location, date, parking, length, difficulty, description, cost, organizer);
    }

    public int updateHike(long id, String name, String location, String date, String parking, double length, String difficulty, String description, double cost, String organizer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PARKING, parking);
        values.put(COLUMN_LENGTH, length);
        values.put(COLUMN_DIFFICULTY, difficulty);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_COST, cost);
        values.put(COLUMN_ORGANIZER, organizer);
        int rows = db.update(TABLE_HIKES, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int deleteHike(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_HIKES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public void resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_OBSERVATIONS);
        db.execSQL("DELETE FROM " + TABLE_HIKES);
        db.close();
    }

    // --- OBSERVATION METHODS ---
    public long insertObservation(long hikeId, String observation, String time, String comment, String locationData, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(OBS_COLUMN_HIKE_ID, hikeId);
        values.put(OBS_COLUMN_OBSERVATION, observation);
        values.put(OBS_COLUMN_TIME, time);
        values.put(OBS_COLUMN_COMMENT, comment);
        values.put(OBS_COLUMN_LOCATION, locationData);
        values.put(OBS_COLUMN_IMAGE_PATH, imagePath);
        long id = db.insert(TABLE_OBSERVATIONS, null, values);
        db.close();
        return id;
    }

    public Cursor getObservationsByHike(long hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_OBSERVATIONS,
                null,
                OBS_COLUMN_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null, null, OBS_COLUMN_TIME + " DESC", null);
    }

    public Observation getObservationById(long obsId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_OBSERVATIONS, null, OBS_COLUMN_ID + "=?", new String[]{String.valueOf(obsId)}, null, null, null);
        Observation obs = null;
        if (cursor != null && cursor.moveToFirst()) {
            obs = new Observation(
                    cursor.getLong(cursor.getColumnIndexOrThrow(OBS_COLUMN_ID)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(OBS_COLUMN_HIKE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(OBS_COLUMN_OBSERVATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(OBS_COLUMN_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(OBS_COLUMN_COMMENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(OBS_COLUMN_LOCATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(OBS_COLUMN_IMAGE_PATH))
            );
        }
        if (cursor != null) cursor.close();
        db.close();
        return obs;
    }

    public int updateObservation(long obsId, String observation, String time, String comment, String locationData, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(OBS_COLUMN_OBSERVATION, observation);
        values.put(OBS_COLUMN_TIME, time);
        values.put(OBS_COLUMN_COMMENT, comment);
        values.put(OBS_COLUMN_LOCATION, locationData);
        values.put(OBS_COLUMN_IMAGE_PATH, imagePath);
        int rows = db.update(TABLE_OBSERVATIONS, values, OBS_COLUMN_ID + "=?", new String[]{String.valueOf(obsId)});
        db.close();
        return rows;
    }

    public int deleteObservation(long obsId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_OBSERVATIONS, OBS_COLUMN_ID + "=?", new String[]{String.valueOf(obsId)});
        db.close();
        return rows;
    }
}
