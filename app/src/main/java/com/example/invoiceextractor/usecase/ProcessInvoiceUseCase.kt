package com.example.invoiceextractor.usecase

import android.net.Uri
import com.example.invoiceextractor.data.repository.InvoiceRepository
import com.example.invoiceextractor.model.Invoice
import javax.inject.Inject

/**
 * ProcessInvoiceUseCase orchestrates the complete invoice processing flow.
 * This is the main business logic entry point for invoice extraction.
 *
 * Responsibilities:
 * 1. Accept image URI from UI
 * 2. Delegate to repository for OCR + parsing + storage
 * 3. Handle errors and return result
 */
class ProcessInvoiceUseCase @Inject constructor(
    private val invoiceRepository: InvoiceRepository
) {

    /**
     * Execute invoice processing pipeline.
     *
     * @param imageUri URI of image to process
     * @return Result containing extracted Invoice or error
     */
    suspend operator fun invoke(imageUri: Uri): Result<Invoice> {
        return try {
            invoiceRepository.processAndSaveInvoice(imageUri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
