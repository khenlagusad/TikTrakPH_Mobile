package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.City;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Dispute;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Enforcer;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Payment;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Ticket;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.User;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Vehicle;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.model.Violation;

public class DatabaseSeeder {

    public static void seed(SQLiteDatabase db) {

        seedUsers(db);
        seedCities(db);
        seedViolations(db);
        seedEnforcers(db);
        seedVehicles(db);
        seedTickets(db);
        seedPayments(db);
        seedDisputes(db);
    }

    // Seed users
    private static void seedUsers(SQLiteDatabase db) {

        for (User user : MockData.getUsers()) {

            ContentValues values = new ContentValues();

            values.put("id", user.getId());
            values.put("first_name", user.getFirstName());
            values.put("last_name", user.getLastName());
            values.put("username", user.getUsername());
            values.put("password_hash", user.getPasswordHash());
            values.put("phone", user.getPhone());
            values.put("license_number", user.getLicenseNumber());
            values.put("created_at", user.getCreatedAt());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_USERS,
                    null,
                    values
            );
        }
    }

    // Seed cities
    private static void seedCities(SQLiteDatabase db) {

        for (City city : MockData.getCities()) {

            ContentValues values = new ContentValues();

            values.put("id", city.getId());
            values.put("name", city.getName());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_CITIES,
                    null,
                    values
            );
        }
    }

    // Seed violations
    private static void seedViolations(SQLiteDatabase db) {

        for (Violation violation : MockData.getViolations()) {

            ContentValues values = new ContentValues();

            values.put("id", violation.getId());
            values.put("name", violation.getName());
            values.put("description", violation.getDescription());
            values.put(
                    "current_fine_amount",
                    violation.getCurrentFineAmount().toPlainString()
            );

            db.insertOrThrow(
                    DatabaseHelper.TABLE_VIOLATIONS,
                    null,
                    values
            );
        }
    }

    // Seed enforcers
    private static void seedEnforcers(SQLiteDatabase db) {

        for (Enforcer enforcer : MockData.getEnforcers()) {

            ContentValues values = new ContentValues();

            values.put("id", enforcer.getId());
            values.put("first_name", enforcer.getFirstName());
            values.put("last_name", enforcer.getLastName());
            values.put("city_id", enforcer.getCityId());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_ENFORCERS,
                    null,
                    values
            );
        }
    }

    // Seed vehicles
    private static void seedVehicles(SQLiteDatabase db) {

        for (Vehicle vehicle : MockData.getVehicles()) {

            ContentValues values = new ContentValues();

            values.put("id", vehicle.getId());
            values.put("user_id", vehicle.getUserId());
            values.put("plate_number", vehicle.getPlateNumber());
            values.put("brand", vehicle.getBrand());
            values.put("year", vehicle.getYear());
            values.put("model", vehicle.getModel());
            values.put("color", vehicle.getColor());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_VEHICLES,
                    null,
                    values
            );
        }
    }

    // Seed tickets
    private static void seedTickets(SQLiteDatabase db) {

        for (Ticket ticket : MockData.getTickets()) {

            ContentValues values = new ContentValues();

            values.put("id", ticket.getId());
            values.put("reference_number", ticket.getReferenceNumber());
            values.put(
                    "amount_due",
                    ticket.getAmountDue().toPlainString()
            );
            values.put("plate_number", ticket.getPlateNumber());
            values.put("license_number", ticket.getLicenseNumber());
            values.put("violation_id", ticket.getViolationId());
            values.put("enforcer_id", ticket.getEnforcerId());
            values.put("city_id", ticket.getCityId());
            values.put("issued_at", ticket.getIssuedAt());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_TICKETS,
                    null,
                    values
            );
        }
    }

    // Seed payments
    private static void seedPayments(SQLiteDatabase db) {

        for (Payment payment : MockData.getPayments()) {

            ContentValues values = new ContentValues();

            values.put("id", payment.getId());
            values.put("ticket_id", payment.getTicketId());
            values.put(
                    "amount_paid",
                    payment.getAmountPaid().toPlainString()
            );
            values.put("payment_date", payment.getPaymentDate());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_PAYMENTS,
                    null,
                    values
            );
        }
    }

    // Seed disputes
    private static void seedDisputes(SQLiteDatabase db) {

        for (Dispute dispute : MockData.getDisputes()) {

            ContentValues values = new ContentValues();

            values.put("id", dispute.getId());
            values.put("ticket_id", dispute.getTicketId());
            values.put("user_id", dispute.getUserId());
            values.put("title", dispute.getTitle());
            values.put("explanation", dispute.getExplanation());
            values.put("status", dispute.getStatus());
            values.put("admin_id", dispute.getAdminId());
            values.put("admin_notes", dispute.getAdminNotes());
            values.put("submitted_at", dispute.getSubmittedAt());
            values.put("reviewed_at", dispute.getReviewedAt());

            db.insertOrThrow(
                    DatabaseHelper.TABLE_DISPUTES,
                    null,
                    values
            );
        }
    }
}