package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Violation;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ViolationRepository {

    private final DatabaseHelper dbHelper;

    public ViolationRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    private Violation cursorToViolation(Cursor cursor) {

        return new Violation(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                ),
                new BigDecimal(
                        cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                        "current_fine_amount"
                                )
                        )
                )
        );
    }

    public List<Violation> getAllViolations() {

        List<Violation> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIOLATIONS,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToViolation(cursor));
            }
        }

        return result;
    }

    public Violation getViolationById(int violationId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VIOLATIONS,
                null,
                "id = ?",
                new String[]{String.valueOf(violationId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToViolation(cursor);
            }
        }

        return null;
    }
}