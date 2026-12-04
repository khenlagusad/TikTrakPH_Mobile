package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.User;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserRepository {

    private final DatabaseHelper dbHelper;

    public UserRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Convert a database record into a User object
    private User cursorToUser(Cursor cursor) {

        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("first_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("last_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("username")),
                cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                cursor.getString(cursor.getColumnIndexOrThrow("license_number")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at"))
        );
    }

    // Retrieve all users
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                users.add(cursorToUser(cursor));
            }
        }

        return users;
    }

    // Retrieve a user by ID
    public User getUserById(int userId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
        }

        return null;
    }

    // Retrieve a user by username
    public User getUserByUsername(String username) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "username = ? COLLATE NOCASE",
                new String[]{username},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
        }

        return null;
    }

    // Login
    public User login(String username, String password) {

        User user = getUserByUsername(username);

        if (user != null && user.getPasswordHash().equals(password)) {
            return user;
        }

        return null;
    }

    // Check if a record exists
    private boolean recordExists(
            String selection,
            String[] selectionArgs
    ) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                new String[]{"id"},
                selection,
                selectionArgs,
                null,
                null,
                null,
                "1"
        )) {

            return cursor.moveToFirst();
        }
    }

    // Check if username already exists
    public boolean isUsernameTaken(String username) {

        return recordExists(
                "username = ? COLLATE NOCASE",
                new String[]{username}
        );
    }

    // Check if phone number already exists
    public boolean isPhoneTaken(String phone) {

        return recordExists(
                "phone = ?",
                new String[]{phone}
        );
    }

    // Check if license number already exists
    public boolean isLicenseNumberTaken(String licenseNumber) {

        return recordExists(
                "license_number = ? COLLATE NOCASE",
                new String[]{licenseNumber}
        );
    }

    // Check username excluding the current user
    public boolean isUsernameTakenByAnotherUser(
            String username,
            int currentUserId
    ) {

        return recordExists(
                "username = ? COLLATE NOCASE AND id != ?",
                new String[]{
                        username,
                        String.valueOf(currentUserId)
                }
        );
    }

    // Check phone number excluding the current user
    public boolean isPhoneTakenByAnotherUser(
            String phone,
            int currentUserId
    ) {

        return recordExists(
                "phone = ? AND id != ?",
                new String[]{
                        phone,
                        String.valueOf(currentUserId)
                }
        );
    }

    // Register a new user
    public User register(
            String firstName,
            String lastName,
            String username,
            String password,
            String phone,
            String licenseNumber
    ) {

        if (isUsernameTaken(username)
                || isPhoneTaken(phone)
                || isLicenseNumberTaken(licenseNumber)) {
            return null;
        }

        String createdAt = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        ContentValues values = new ContentValues();

        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("username", username);
        values.put("password_hash", password);
        values.put("phone", phone);
        values.put("license_number", licenseNumber);
        values.put("created_at", createdAt);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {

            long newId = db.insertOrThrow(
                    DatabaseHelper.TABLE_USERS,
                    null,
                    values
            );

            return getUserById((int) newId);

        } catch (SQLiteConstraintException e) {
            return null;
        }
    }

    // Update user profile
    public boolean updateProfile(
            int userId,
            String username,
            String phone,
            String newPassword
    ) {

        User user = getUserById(userId);

        if (user == null) {
            return false;
        }

        if (isUsernameTakenByAnotherUser(username, userId)
                || isPhoneTakenByAnotherUser(phone, userId)) {
            return false;
        }

        ContentValues values = new ContentValues();

        values.put("username", username);
        values.put("phone", phone);

        if (newPassword != null && !newPassword.isEmpty()) {
            values.put("password_hash", newPassword);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {

            int rowsUpdated = db.update(
                    DatabaseHelper.TABLE_USERS,
                    values,
                    "id = ?",
                    new String[]{String.valueOf(userId)}
            );

            if (rowsUpdated > 0) {

                // Keep the currently logged-in user updated
                User currentUser = SessionManager
                        .getInstance()
                        .getCurrentUser();

                if (currentUser != null
                        && currentUser.getId() == userId) {

                    currentUser.setUsername(username);
                    currentUser.setPhone(phone);

                    if (newPassword != null
                            && !newPassword.isEmpty()) {

                        currentUser.setPasswordHash(newPassword);
                    }
                }

                return true;
            }

            return false;

        } catch (SQLiteConstraintException e) {
            return false;
        }
    }
}