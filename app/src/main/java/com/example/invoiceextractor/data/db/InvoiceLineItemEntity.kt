package com.example.invoiceextractor.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Line item entity representing a single line in an invoice.
 * Multiple line items can belong to a single invoice via invoiceId FK.
 */
@Entity(
    tableName = "invoice_line_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class InvoiceLineItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Int, // Foreign key to Invoice

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit_price")
    val unitPrice: Double,

    @ColumnInfo(name = "line_total")
    val lineTotal: Double
)
