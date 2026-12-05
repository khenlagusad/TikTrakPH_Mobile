package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.City;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class CityRepository {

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
}