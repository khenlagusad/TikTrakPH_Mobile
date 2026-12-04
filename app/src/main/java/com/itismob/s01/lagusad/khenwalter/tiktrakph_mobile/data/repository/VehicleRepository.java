package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Vehicle;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class VehicleRepository {

    private final DatabaseHelper dbHelper;

    public VehicleRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Convert a database record into a Vehicle object
    private Vehicle cursorToVehicle(Cursor cursor) {

        return new Vehicle(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("plate_number")),
                cursor.getString(cursor.getColumnIndexOrThrow("brand")),
                cursor.getInt(cursor.getColumnIndexOrThrow("year")),
                cursor.getString(cursor.getColumnIndexOrThrow("model")),
                cursor.getString(cursor.getColumnIndexOrThrow("color"))
        );
    }

    // Retrieve all vehicles
    public List<Vehicle> getAllVehicles() {

        List<Vehicle> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VEHICLES,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToVehicle(cursor));
            }
        }

        return result;
    }

    // Retrieve vehicles belonging to a specific user
    public List<Vehicle> getVehiclesByUserId(int userId) {

        List<Vehicle> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VEHICLES,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToVehicle(cursor));
            }
        }

        return result;
    }

    // Retrieve a vehicle by ID
    public Vehicle getVehicleById(int vehicleId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VEHICLES,
                null,
                "id = ?",
                new String[]{String.valueOf(vehicleId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToVehicle(cursor);
            }
        }

        return null;
    }

    // Retrieve a vehicle by plate number
    public Vehicle getVehicleByPlateNumber(String plateNumber) {

        if (plateNumber == null) {
            return null;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_VEHICLES,
                null,
                "plate_number = ? COLLATE NOCASE",
                new String[]{plateNumber},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToVehicle(cursor);
            }
        }

        return null;
    }
}