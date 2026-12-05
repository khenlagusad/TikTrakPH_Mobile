
package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile;

import android.app.Application;
import android.util.Log;

import com.google.firebase.FirebaseApp;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository.RepositoryProvider;

public class TikTrakPHApplication extends Application {

    private static final String TAG = "TikTrakFirebase";

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize SQLite database
        DatabaseHelper.getInstance(this)
                .getWritableDatabase();

        // Initialize repositories
        RepositoryProvider.initialize(this);

        // Initialize Firebase
        FirebaseApp firebaseApp = FirebaseApp.initializeApp(this);

        if (firebaseApp != null) {

            Log.d(TAG, "Firebase initialized successfully");

            // Synchronize Firebase city records with SQLite
            RepositoryProvider
                    .getCityRepository()
                    .syncCitiesFromFirebase();

        } else {

            Log.e(TAG, "Firebase initialization failed");
        }
    }
}
