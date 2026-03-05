package com.example.invoiceextractor.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * AppDatabase is the Room database instance for the invoice extraction app.
 * Defines all entities and manages the SQLite database schema.
 *
 * Version: 1.0
 * Entities: InvoiceEntity, InvoiceLineItemEntity
 */
@Database(
    entities = [InvoiceEntity::class, InvoiceLineItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Get the DAO for invoice operations.
     */
    abstract fun invoiceDao(): InvoiceDao

    companion object {
        const val DATABASE_NAME = "invoice_extractor_db"
    }
}
