package com.example.invoiceextractor.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Invoice entity representing a single extracted invoice record.
 * Stores the main invoice details extracted from OCR processing.
 */
@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "invoice_number")
    val invoiceNumber: String,

    @ColumnInfo(name = "vendor_name")
    val vendorName: String,

    @ColumnInfo(name = "invoice_date")
    val invoiceDate: String, // ISO 8601 format

    @ColumnInfo(name = "total_amount")
    val totalAmount: Double,

    @ColumnInfo(name = "currency")
    val currency: String = "USD",

    @ColumnInfo(name = "ocr_confidence")
    val ocrConfidence: Float,

    @ColumnInfo(name = "extraction_timestamp")
    val extractionTimestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "manual_review_needed")
    val manualReviewNeeded: Boolean = false,

    @ColumnInfo(name = "raw_ocr_text")
    val rawOcrText: String = "" // Store raw OCR output for troubleshooting
)
