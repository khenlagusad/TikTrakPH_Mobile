package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tiktrakph.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_VEHICLES = "vehicles";
    public static final String TABLE_CITIES = "cities";
    public static final String TABLE_ENFORCERS = "enforcers";
    public static final String TABLE_VIOLATIONS = "violations";
    public static final String TABLE_TICKETS = "tickets";
    public static final String TABLE_PAYMENTS = "payments";
    public static final String TABLE_DISPUTES = "disputes";

    private static DatabaseHelper instance;

    private DatabaseHelper(Context context) {
        super(context.getApplicationContext(),
                DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context);
        }

        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);

        // Enable foreign key constraints
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // USERS TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "first_name TEXT NOT NULL, " +
                        "last_name TEXT NOT NULL, " +
                        "username TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                        "password_hash TEXT NOT NULL, " +
                        "phone TEXT NOT NULL UNIQUE, " +
                        "license_number TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                        "created_at TEXT NOT NULL" +
                        ")"
        );

        // CITIES TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_CITIES + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL UNIQUE" +
                        ")"
        );

        // VIOLATIONS TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_VIOLATIONS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "description TEXT, " +
                        "current_fine_amount TEXT NOT NULL" +
                        ")"
        );

        // ENFORCERS TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_ENFORCERS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "city_id INTEGER, " +
                        "FOREIGN KEY (city_id) REFERENCES " +
                        TABLE_CITIES + "(id)" +
                        ")"
        );

        // VEHICLES TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_VEHICLES + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "plate_number TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                        "brand TEXT NOT NULL, " +
                        "year INTEGER NOT NULL, " +
                        "model TEXT NOT NULL, " +
                        "color TEXT NOT NULL, " +
                        "FOREIGN KEY (user_id) REFERENCES " +
                        TABLE_USERS + "(id)" +
                        ")"
        );

        // TICKETS TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_TICKETS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "reference_number TEXT NOT NULL UNIQUE, " +
                        "amount_due TEXT NOT NULL, " +
                        "plate_number TEXT NOT NULL COLLATE NOCASE, " +
                        "license_number TEXT NOT NULL COLLATE NOCASE, " +
                        "violation_id INTEGER NOT NULL, " +
                        "enforcer_id INTEGER, " +
                        "city_id INTEGER NOT NULL, " +
                        "issued_at TEXT NOT NULL, " +
                        "FOREIGN KEY (violation_id) REFERENCES " +
                        TABLE_VIOLATIONS + "(id), " +
                        "FOREIGN KEY (enforcer_id) REFERENCES " +
                        TABLE_ENFORCERS + "(id), " +
                        "FOREIGN KEY (city_id) REFERENCES " +
                        TABLE_CITIES + "(id)" +
                        ")"
        );

        // PAYMENTS TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_PAYMENTS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ticket_id INTEGER NOT NULL UNIQUE, " +
                        "amount_paid TEXT NOT NULL, " +
                        "payment_date TEXT NOT NULL, " +
                        "FOREIGN KEY (ticket_id) REFERENCES " +
                        TABLE_TICKETS + "(id)" +
                        ")"
        );

        // DISPUTES TABLE
        db.execSQL(
                "CREATE TABLE " + TABLE_DISPUTES + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ticket_id INTEGER NOT NULL UNIQUE, " +
                        "user_id INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "explanation TEXT NOT NULL, " +
                        "status TEXT NOT NULL DEFAULT 'pending' " +
                        "CHECK(status IN ('pending', 'resolved', 'rejected')), " +
                        "admin_id INTEGER, " +
                        "admin_notes TEXT, " +
                        "submitted_at TEXT NOT NULL, " +
                        "reviewed_at TEXT, " +
                        "FOREIGN KEY (ticket_id) REFERENCES " +
                        TABLE_TICKETS + "(id), " +
                        "FOREIGN KEY (user_id) REFERENCES " +
                        TABLE_USERS + "(id)" +
                        ")"
        );

        // Indexes for faster searching
        db.execSQL(
                "CREATE INDEX idx_tickets_license ON " +
                        TABLE_TICKETS + "(license_number)"
        );

        db.execSQL(
                "CREATE INDEX idx_tickets_plate ON " +
                        TABLE_TICKETS + "(plate_number)"
        );

        db.execSQL(
                "CREATE INDEX idx_vehicles_user ON " +
                        TABLE_VEHICLES + "(user_id)"
        );

        db.execSQL(

                "CREATE INDEX idx_disputes_user ON " +
                        TABLE_DISPUTES + "(user_id)"
        );

        DatabaseSeeder.seed(db);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Future database migrations will be added here.
    }
}