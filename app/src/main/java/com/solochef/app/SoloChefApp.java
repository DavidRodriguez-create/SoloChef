package com.solochef.app;

import android.app.Application;

import com.google.android.material.color.DynamicColors;
import com.solochef.app.data.Repository;

/**
 * Kicks off the one-time content seed so the browse screen has something to show by the time the
 * first frame is drawn.
 */
public class SoloChefApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
        Repository.get(this).warmUp();
    }
}
