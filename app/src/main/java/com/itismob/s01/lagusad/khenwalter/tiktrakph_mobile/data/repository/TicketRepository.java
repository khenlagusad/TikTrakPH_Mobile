package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Dispute;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Ticket;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.TicketStatus;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TicketRepository {

    private final DatabaseHelper dbHelper;

    public TicketRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Convert a database record into a Ticket object
    private Ticket cursorToTicket(Cursor cursor) {

        int enforcerIndex =
                cursor.getColumnIndexOrThrow("enforcer_id");

        Integer enforcerId = cursor.isNull(enforcerIndex)
                ? null
                : cursor.getInt(enforcerIndex);

        return new Ticket(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("reference_number")),
                new BigDecimal(
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("amount_due")
                        )
                ),
                cursor.getString(cursor.getColumnIndexOrThrow("plate_number")),
                cursor.getString(cursor.getColumnIndexOrThrow("license_number")),
                cursor.getInt(cursor.getColumnIndexOrThrow("violation_id")),
                enforcerId,
                cursor.getInt(cursor.getColumnIndexOrThrow("city_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("issued_at"))
        );
    }

    // Retrieve all tickets
    public List<Ticket> getAllTickets() {

        List<Ticket> result = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TICKETS,
                null,
                null,
                null,
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToTicket(cursor));
            }
        }

        return result;
    }

    // Retrieve a ticket by ID
    public Ticket getTicketById(int ticketId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TICKETS,
                null,
                "id = ?",
                new String[]{String.valueOf(ticketId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToTicket(cursor);
            }
        }

        return null;
    }

    // Retrieve tickets by driver's license number
    public List<Ticket> getTicketsByLicenseNumber(
            String licenseNumber
    ) {

        List<Ticket> result = new ArrayList<>();

        if (licenseNumber == null) {
            return result;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TICKETS,
                null,
                "license_number = ? COLLATE NOCASE",
                new String[]{licenseNumber},
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToTicket(cursor));
            }
        }

        return result;
    }

    // Retrieve tickets by vehicle plate number
    public List<Ticket> getTicketsByPlateNumber(
            String plateNumber
    ) {

        List<Ticket> result = new ArrayList<>();

        if (plateNumber == null) {
            return result;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TICKETS,
                null,
                "plate_number = ? COLLATE NOCASE",
                new String[]{plateNumber},
                null,
                null,
                "id ASC"
        )) {

            while (cursor.moveToNext()) {
                result.add(cursorToTicket(cursor));
            }
        }

        return result;
    }

    // Determine ticket status
    public TicketStatus getTicketStatus(int ticketId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] selectionArgs = {
                String.valueOf(ticketId)
        };

        // Payment takes priority over dispute status
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_PAYMENTS,
                new String[]{"id"},
                "ticket_id = ?",
                selectionArgs,
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return TicketStatus.PAID;
            }
        }

        // If there is no payment, check the dispute record
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_DISPUTES,
                new String[]{"status"},
                "ticket_id = ?",
                selectionArgs,
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                );

                if (Dispute.PENDING.equalsIgnoreCase(status)) {
                    return TicketStatus.PENDING;
                }

                if (Dispute.REJECTED.equalsIgnoreCase(status)) {
                    return TicketStatus.REJECTED;
                }

                if (Dispute.RESOLVED.equalsIgnoreCase(status)) {
                    return TicketStatus.RESOLVED;
                }
            }
        }

        // No payment and no recognized dispute status
        return TicketStatus.UNPAID;
    }
}