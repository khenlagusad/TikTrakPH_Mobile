package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Payment;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Ticket;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.TicketStatus;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentRepository {

    private final DatabaseHelper dbHelper;
    private final TicketRepository ticketRepository;

    public PaymentRepository(
            DatabaseHelper dbHelper,
            TicketRepository ticketRepository
    ) {
        this.dbHelper = dbHelper;
        this.ticketRepository = ticketRepository;
    }

    // Convert a database record into a Payment object
    private Payment cursorToPayment(Cursor cursor) {

        return new Payment(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("ticket_id")
                ),
                new BigDecimal(
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("amount_paid")
                        )
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("payment_date")
                )
        );
    }

    // Retrieve payment by ticket ID
    public Payment getPaymentByTicketId(int ticketId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_PAYMENTS,
                null,
                "ticket_id = ?",
                new String[]{String.valueOf(ticketId)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToPayment(cursor);
            }
        }

        return null;
    }

    // Check whether a ticket already has a payment
    public boolean hasPayment(int ticketId) {

        return getPaymentByTicketId(ticketId) != null;
    }

    // Create a new payment
    public Payment createPayment(int ticketId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.beginTransaction();

        try {

            Ticket ticket =
                    ticketRepository.getTicketById(ticketId);

            if (ticket == null) {
                return null;
            }

            TicketStatus status =
                    ticketRepository.getTicketStatus(ticketId);

            // Only Unpaid and Rejected tickets can be paid
            if (status != TicketStatus.UNPAID
                    && status != TicketStatus.REJECTED) {

                return null;
            }

            // Prevent duplicate payment records
            if (hasPayment(ticketId)) {
                return null;
            }

            String paymentDate = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            ContentValues values = new ContentValues();

            values.put("ticket_id", ticketId);

            values.put(
                    "amount_paid",
                    ticket.getAmountDue().toPlainString()
            );

            values.put("payment_date", paymentDate);

            // Insert payment into SQLite
            long newId = db.insertOrThrow(
                    DatabaseHelper.TABLE_PAYMENTS,
                    null,
                    values
            );

            Payment newPayment = new Payment(
                    (int) newId,
                    ticketId,
                    ticket.getAmountDue(),
                    paymentDate
            );

            db.setTransactionSuccessful();

            return newPayment;

        } catch (SQLiteConstraintException e) {

            return null;

        } finally {

            db.endTransaction();
        }
    }
}