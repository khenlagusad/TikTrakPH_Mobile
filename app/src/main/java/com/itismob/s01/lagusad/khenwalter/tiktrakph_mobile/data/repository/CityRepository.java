package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.City;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class CityRepository {

    private static final String TAG = "TikTrakFirebase";

    private final DatabaseHelper dbHelper;

    public CityRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    private City cursorToCity(Cursor cursor) {

        return new City(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                )
        );
    }

    public List<City> getAllCities() {

        List<City> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_CITIES,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToCity(cursor));
            }
        }

        return result;
    }

    public City getCityById(int cityId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_CITIES,
                null,
                "id = ?",
                new String[]{String.valueOf(cityId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToCity(cursor);
            }
        }

        return null;
    }

    // Retrieve city records from Firebase
    public void syncCitiesFromFirebase() {

        FirebaseFirestore.getInstance()
                .collection("cities")
                .get(Source.SERVER)
                .addOnSuccessListener(snapshot -> {

                    int syncedCount = 0;

                    for (QueryDocumentSnapshot document : snapshot) {

                        try {

                            int cityId = Integer.parseInt(
                                    document.getId()
                            );

                            String name = document.getString("name");

                            if (cityId <= 0 || name == null
                                    || name.trim().isEmpty()) {
                                continue;
                            }

                            if (saveCityLocally(cityId, name.trim())) {
                                syncedCount++;

                                Log.d(TAG,
                                        "Synced city: " + name);
                            }

                        } catch (RuntimeException e) {

                            Log.e(TAG,
                                    "Invalid city record: "
                                            + document.getId(), e);
                        }
                    }

                    Log.d(TAG,
                            "Cities synchronized: " + syncedCount);

                })
                .addOnFailureListener(e -> {

                    Log.e(TAG,
                            "City synchronization failed. "
                                    + "Using local SQLite data.", e);
                });
    }

    // Update or insert the city in SQLite
    private boolean saveCityLocally(int cityId, String name) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("id", cityId);
        values.put("name", name);

        int updatedRows = db.update(
                DatabaseHelper.TABLE_CITIES,
                values,
                "id = ?",
                new String[]{String.valueOf(cityId)}
        );

        if (updatedRows > 0) {
            return true;
        }

        return db.insertOrThrow(
                DatabaseHelper.TABLE_CITIES,
                null,
                values
        ) != -1;
    }
}
