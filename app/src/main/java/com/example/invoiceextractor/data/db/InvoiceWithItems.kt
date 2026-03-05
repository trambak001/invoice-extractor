package com.example.invoiceextractor.data.db

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Composite data class for querying an invoice with all its line items.
 * Used by Room to automatically join Invoice and InvoiceLineItem tables.
 */
data class InvoiceWithItems(
    @Embedded
    val invoice: InvoiceEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "invoice_id"
    )
    val lineItems: List<InvoiceLineItemEntity>
)
