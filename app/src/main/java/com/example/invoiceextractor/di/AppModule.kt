package com.example.invoiceextractor.di

import android.content.Context
import androidx.room.Room
import com.example.invoiceextractor.data.db.AppDatabase
import com.example.invoiceextractor.ocr.FirebaseOCRService
import com.example.invoiceextractor.ocr.InvoiceParser
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for dependency injection configuration.
 * Provides singleton instances of:
 * - Room Database
 * - OCR Service
 * - Parser
 *
 * Annotated with @InstallIn(SingletonComponent::class) so dependencies
 * live as long as the application.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provide singleton Room database instance.
     * Creates or opens the existing database file.
     */
    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Clear DB on schema change (dev only)
            .build()
    }

    /**
     * Provide FirebaseOCRService singleton.
     * Requires Firebase to be initialized (usually done in manifest).
     */
    @Singleton
    @Provides
    fun provideFirebaseOCRService(
        @ApplicationContext context: Context
    ): FirebaseOCRService {
        return FirebaseOCRService(context)
    }

    /**
     * Provide InvoiceParser singleton.
     * Stateless service for parsing OCR results.
     */
    @Singleton
    @Provides
    fun provideInvoiceParser(): InvoiceParser {
        return InvoiceParser()
    }
}
