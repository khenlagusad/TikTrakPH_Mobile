package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Enforcer;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class EnforcerRepository {

    private final DatabaseHelper dbHelper;

    public EnforcerRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    private Enforcer cursorToEnforcer(Cursor cursor) {

        int cityIndex =
                cursor.getColumnIndexOrThrow("city_id");

        Integer cityId = cursor.isNull(cityIndex)
                ? null
                : cursor.getInt(cityIndex);

        return new Enforcer(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("first_name")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("last_name")
                ),
                cityId
        );
    }

    public List<Enforcer> getAllEnforcers() {

        List<Enforcer> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_ENFORCERS,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToEnforcer(cursor));
            }
        }

        return result;
    }

    public Enforcer getEnforcerById(int enforcerId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_ENFORCERS,
                null,
                "id = ?",
                new String[]{String.valueOf(enforcerId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToEnforcer(cursor);
            }
        }

        return null;
    }
}