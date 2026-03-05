package com.example.invoiceextractor.model

/**
 * Represents extracted invoice data from OCR processing.
 * Contains structured invoice information with OCR confidence metrics.
 */
data class Invoice(
    val id: Int = 0,
    val invoiceNumber: String,
    val vendorName: String,
    val invoiceDate: String,
    val totalAmount: Double,
    val currency: String = "USD",
    val ocrConfidence: Float,
    val extractionTimestamp: Long = System.currentTimeMillis(),
    val manualReviewNeeded: Boolean = false,
    val lineItems: List<LineItem> = emptyList(),
    val rawOcrText: String = ""
)

/**
 * Represents a single line item in an invoice.
 */
data class LineItem(
    val id: Int = 0,
    val description: String,
    val quantity: Double,
    val unitPrice: Double,
    val lineTotal: Double
)

/**
 * Result of extraction operation - either success with Invoice or error with exception.
 */
sealed class ExtractionResult {
    data class Success(val invoice: Invoice) : ExtractionResult()
    data class Error(val exception: Exception, val message: String = exception.message ?: "Unknown error") : ExtractionResult()
}

/**
 * State of the invoice extraction process - used by ViewModel.
 */
sealed class ExtractionState {
    object Idle : ExtractionState()
    object Processing : ExtractionState()
    data class Success(val invoice: Invoice) : ExtractionState()
    data class Error(val exception: Exception) : ExtractionState()
}
