package com.example.invoiceextractor.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) for Invoice entities.
 * Provides database operations for invoice records.
 */
@Dao
interface InvoiceDao {

    /**
     * Insert a single invoice. Replaces if conflict (same ID).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    /**
     * Insert multiple line items for an invoice.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLineItems(items: List<InvoiceLineItemEntity>)

    /**
     * Update an existing invoice.
     */
    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    /**
     * Delete a single invoice (cascades to line items via FK).
     */
    @Delete
    suspend fun deleteInvoice(invoice: InvoiceEntity)

    /**
     * Get all invoices ordered by newest first. Returns Flow for reactive updates.
     */
    @Query("SELECT * FROM invoices ORDER BY extraction_timestamp DESC")
    fun getAllInvoicesFlow(): Flow<List<InvoiceEntity>>

    /**
     * Get all invoices as a single snapshot (non-reactive).
     */
    @Query("SELECT * FROM invoices ORDER BY extraction_timestamp DESC")
    suspend fun getAllInvoices(): List<InvoiceEntity>

    /**
     * Get a single invoice by ID.
     */
    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    suspend fun getInvoiceById(invoiceId: Int): InvoiceEntity?

    /**
     * Get invoice with all related line items. Transaction ensures atomicity.
     */
    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    suspend fun getInvoiceWithItems(invoiceId: Int): InvoiceWithItems?

    /**
     * Get line items for a specific invoice.
     */
    @Query("SELECT * FROM invoice_line_items WHERE invoice_id = :invoiceId ORDER BY id")
    suspend fun getLineItemsByInvoiceId(invoiceId: Int): List<InvoiceLineItemEntity>

    /**
     * Count total number of invoices in database.
     */
    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun getInvoiceCount(): Int

    /**
     * Get all invoices flagged for manual review.
     */
    @Query("SELECT * FROM invoices WHERE manual_review_needed = 1 ORDER BY extraction_timestamp DESC")
    fun getManualReviewInvoicesFlow(): Flow<List<InvoiceEntity>>

    /**
     * Delete all invoices (use with caution).
     */
    @Query("DELETE FROM invoices")
    suspend fun deleteAllInvoices()
}
