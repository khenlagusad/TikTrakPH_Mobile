package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository;

import android.content.Context;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;

public class RepositoryProvider {

    private static UserRepository userRepository;
    private static VehicleRepository vehicleRepository;
    private static TicketRepository ticketRepository;
    private static PaymentRepository paymentRepository;
    private static DisputeRepository disputeRepository;

    private static CityRepository cityRepository;
    private static ViolationRepository violationRepository;
    private static EnforcerRepository enforcerRepository;

    private RepositoryProvider() {
        // Prevent creating additional provider instances.
    }

    public static synchronized void initialize(Context context) {

        if (userRepository != null) {
            return;
        }

        DatabaseHelper dbHelper =
                DatabaseHelper.getInstance(context);

        userRepository =
                new UserRepository(dbHelper);

        vehicleRepository =
                new VehicleRepository(dbHelper);

        ticketRepository =
                new TicketRepository(dbHelper);

        paymentRepository =
                new PaymentRepository(
                        dbHelper,
                        ticketRepository
                );

        disputeRepository =
                new DisputeRepository(
                        dbHelper,
                        ticketRepository,
                        userRepository
                );

        cityRepository =
                new CityRepository(dbHelper);

        violationRepository =
                new ViolationRepository(dbHelper);

        enforcerRepository =
                new EnforcerRepository(dbHelper);
    }

    public static UserRepository getUserRepository() {
        return userRepository;
    }

    public static VehicleRepository getVehicleRepository() {
        return vehicleRepository;
    }

    public static TicketRepository getTicketRepository() {
        return ticketRepository;
    }

    public static PaymentRepository getPaymentRepository() {
        return paymentRepository;
    }

    public static DisputeRepository getDisputeRepository() {
        return disputeRepository;
    }

    public static CityRepository getCityRepository() {
        return cityRepository;
    }

    public static ViolationRepository getViolationRepository() {
        return violationRepository;
    }

    public static EnforcerRepository getEnforcerRepository() {
        return enforcerRepository;
    }
}