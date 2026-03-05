package com.example.invoiceextractor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * InvoiceExtractorApp is the application entry point.
 * Annotated with @HiltAndroidApp to trigger Hilt code generation.
 * All activity/fragment/service dependencies are automatically provided.
 */
@HiltAndroidApp
class InvoiceExtractorApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase (automatic via google-services.json)
        // Other app-level initialization could go here
    }
}
