package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Dispute;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Ticket;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.TicketStatus;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.User;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DisputeRepository {

    private final DatabaseHelper dbHelper;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public DisputeRepository(
            DatabaseHelper dbHelper,
            TicketRepository ticketRepository,
            UserRepository userRepository
    ) {

        this.dbHelper = dbHelper;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    // Convert a database record into a Dispute object
    private Dispute cursorToDispute(Cursor cursor) {

        int adminIndex =
                cursor.getColumnIndexOrThrow("admin_id");

        Integer adminId = cursor.isNull(adminIndex)
                ? null
                : cursor.getInt(adminIndex);

        return new Dispute(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("ticket_id")
                ),
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("user_id")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("explanation")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                ),
                adminId,
                cursor.getString(
                        cursor.getColumnIndexOrThrow("admin_notes")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("submitted_at")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("reviewed_at")
                )
        );
    }

    // Retrieve a dispute by ticket ID
    public Dispute getDisputeByTicketId(int ticketId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_DISPUTES,
                null,
                "ticket_id = ?",
                new String[]{String.valueOf(ticketId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToDispute(cursor);
            }
        }

        return null;
    }

    // Retrieve all disputes submitted by a user
    public List<Dispute> getDisputesByUserId(int userId) {

        List<Dispute> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_DISPUTES,
                null,
                "user_id = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToDispute(cursor));
            }
        }

        return result;
    }

    // Submit a new dispute
    public Dispute submitDispute(
            int ticketId,
            int userId,
            String title,
            String explanation
    ) {

        // Validate required fields
        if (title == null || title.trim().isEmpty()
                || explanation == null
                || explanation.trim().isEmpty()) {

            return null;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();

        try {

            Ticket ticket =
                    ticketRepository.getTicketById(ticketId);

            User user =
                    userRepository.getUserById(userId);

            if (ticket == null || user == null) {
                return null;
            }

            // Verify that the ticket belongs to the user
            if (!ticket.getLicenseNumber().equalsIgnoreCase(
                    user.getLicenseNumber()
            )) {

                return null;
            }

            // Only unpaid tickets can be disputed
            if (ticketRepository.getTicketStatus(ticketId)
                    != TicketStatus.UNPAID) {

                return null;
            }

            // Only one dispute is allowed per ticket
            if (getDisputeByTicketId(ticketId) != null) {
                return null;
            }

            String submittedAt = getCurrentDateTime();

            ContentValues values = new ContentValues();

            values.put("ticket_id", ticketId);
            values.put("user_id", userId);
            values.put("title", title.trim());
            values.put("explanation", explanation.trim());
            values.put("status", Dispute.PENDING);

            values.putNull("admin_id");
            values.putNull("admin_notes");

            values.put("submitted_at", submittedAt);
            values.putNull("reviewed_at");

            // Insert dispute into SQLite
            long newId = db.insertOrThrow(
                    DatabaseHelper.TABLE_DISPUTES,
                    null,
                    values
            );

            Dispute newDispute = new Dispute(
                    (int) newId,
                    ticketId,
                    userId,
                    title.trim(),
                    explanation.trim(),
                    Dispute.PENDING,
                    null,
                    null,
                    submittedAt,
                    null
            );

            db.setTransactionSuccessful();

            return newDispute;

        } catch (SQLiteConstraintException e) {

            return null;

        } finally {

            db.endTransaction();
        }
    }

    // Review an existing dispute
    public boolean reviewDispute(
            int ticketId,
            String status,
            Integer adminId,
            String adminNotes
    ) {

        // A review can only resolve or reject a dispute
        if (!Dispute.RESOLVED.equalsIgnoreCase(status)
                && !Dispute.REJECTED.equalsIgnoreCase(status)) {

            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(
                "status",
                status.toLowerCase(Locale.ROOT)
        );

        if (adminId == null) {
            values.putNull("admin_id");
        } else {
            values.put("admin_id", adminId);
        }

        if (adminNotes == null) {
            values.putNull("admin_notes");
        } else {
            values.put("admin_notes", adminNotes);
        }

        values.put("reviewed_at", getCurrentDateTime());

        // Only pending disputes can be reviewed
        int rowsUpdated = db.update(
                DatabaseHelper.TABLE_DISPUTES,
                values,
                "ticket_id = ? AND status = ?",
                new String[]{
                        String.valueOf(ticketId),
                        Dispute.PENDING
                }
        );

        return rowsUpdated > 0;
    }

    // Generate current date and time
    private String getCurrentDateTime() {

        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
    }
}