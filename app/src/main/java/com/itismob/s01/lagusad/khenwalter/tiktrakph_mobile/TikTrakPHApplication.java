package com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile;

import android.app.Application;

import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.source.DatabaseHelper;
import com.itismob.s01.lagusad.khenwalter.tiktrakph_mobile.data.repository.RepositoryProvider;

public class TikTrakPHApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize SQLite database
        DatabaseHelper.getInstance(this)
                .getWritableDatabase();

        // Initialize all repositories
        RepositoryProvider.initialize(this);
    }
}