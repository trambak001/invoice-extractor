package com.example.invoiceextractor.data.repository

import android.net.Uri
import com.example.invoiceextractor.data.db.AppDatabase
import com.example.invoiceextractor.data.db.InvoiceEntity
import com.example.invoiceextractor.data.db.InvoiceLineItemEntity
import com.example.invoiceextractor.model.Invoice
import com.example.invoiceextractor.model.LineItem
import com.example.invoiceextractor.ocr.FirebaseOCRService
import com.example.invoiceextractor.ocr.InvoiceParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * InvoiceRepository coordinates between the Firebase OCR service and Room database.
 * Handles the complete flow: image URI → OCR → parsing → database storage.
 *
 * Architecture: Repository pattern provides single source of truth for invoice data.
 */
class InvoiceRepository @Inject constructor(
    private val database: AppDatabase,
    private val ocrService: FirebaseOCRService,
    private val invoiceParser: InvoiceParser
) {

    private val invoiceDao = database.invoiceDao()

    /**
     * Process invoice image from URI: OCR → parse → save to database.
     *
     * @param imageUri URI of the invoice image
     * @return Result with saved Invoice or error
     */
    suspend fun processAndSaveInvoice(imageUri: Uri): Result<Invoice> =
        withContext(Dispatchers.IO) {
            try {
                // Step 1: OCR recognition
                val ocrResult = ocrService.recognizeText(imageUri)

                // Step 2: Calculate OCR confidence
                val confidence = ocrService.calculateAverageConfidence(ocrResult)

                // Step 3: Parse extracted text into structured data
                val extractedData = invoiceParser.parseInvoice(ocrResult, confidence)

                // Step 4: Validate confidence threshold
                val manualReviewNeeded = confidence < 0.95f

                // Step 5: Create and save invoice entity
                val invoiceEntity = InvoiceEntity(
                    invoiceNumber = extractedData.invoiceNumber,
                    vendorName = extractedData.vendorName,
                    invoiceDate = extractedData.invoiceDate,
                    totalAmount = extractedData.totalAmount,
                    ocrConfidence = confidence,
                    manualReviewNeeded = manualReviewNeeded,
                    rawOcrText = extractedData.rawText
                )

                val invoiceId = invoiceDao.insertInvoice(invoiceEntity).toInt()

                // Step 6: Save line items if any
                if (extractedData.lineItems.isNotEmpty()) {
                    val lineItemEntities = extractedData.lineItems.map { item ->
                        InvoiceLineItemEntity(
                            invoiceId = invoiceId,
                            description = item.description,
                            quantity = item.quantity,
                            unitPrice = item.unitPrice,
                            lineTotal = item.lineTotal
                        )
                    }
                    invoiceDao.insertLineItems(lineItemEntities)
                }

                // Step 7: Return domain model
                val savedInvoice = getInvoiceById(invoiceId)
                if (savedInvoice != null) {
                    Result.success(savedInvoice)
                } else {
                    Result.failure(Exception("Failed to retrieve saved invoice"))
                }

            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Get all invoices as a reactive Flow.
     * UI can observe this for real-time updates.
     *
     * @return Flow of invoice lists
     */
    fun getAllInvoicesFlow(): Flow<List<Invoice>> {
        return invoiceDao.getAllInvoicesFlow().map { entities ->
            entities.map { entityToModel(it) }
        }
    }

    /**
     * Get a single invoice by ID with all line items.
     *
     * @param invoiceId ID of invoice to fetch
     * @return Invoice with line items or null
     */
    suspend fun getInvoiceById(invoiceId: Int): Invoice? =
        withContext(Dispatchers.IO) {
            val invoiceWithItems = invoiceDao.getInvoiceWithItems(invoiceId)
            invoiceWithItems?.let {
                invoiceWithItemsToModel(it.invoice, it.lineItems)
            }
        }

    /**
     * Delete an invoice and its line items.
     *
     * @param invoiceId ID of invoice to delete
     */
    suspend fun deleteInvoice(invoiceId: Int) =
        withContext(Dispatchers.IO) {
            val invoice = invoiceDao.getInvoiceById(invoiceId)
            if (invoice != null) {
                invoiceDao.deleteInvoice(invoice)
            }
        }

    /**
     * Get invoices flagged for manual review.
     *
     * @return Flow of invoices needing review
     */
    fun getManualReviewInvoicesFlow(): Flow<List<Invoice>> {
        return invoiceDao.getManualReviewInvoicesFlow().map { entities ->
            entities.map { entityToModel(it) }
        }
    }

    /**
     * Convert database entity to domain model (Invoice).
     */
    private fun entityToModel(entity: InvoiceEntity): Invoice {
        return Invoice(
            id = entity.id,
            invoiceNumber = entity.invoiceNumber,
            vendorName = entity.vendorName,
            invoiceDate = entity.invoiceDate,
            totalAmount = entity.totalAmount,
            currency = entity.currency,
            ocrConfidence = entity.ocrConfidence,
            extractionTimestamp = entity.extractionTimestamp,
            manualReviewNeeded = entity.manualReviewNeeded,
            rawOcrText = entity.rawOcrText
        )
    }

    /**
     * Convert entity and line items to domain model (Invoice with LineItems).
     */
    private fun invoiceWithItemsToModel(
        entity: InvoiceEntity,
        lineItems: List<InvoiceLineItemEntity>
    ): Invoice {
        return Invoice(
            id = entity.id,
            invoiceNumber = entity.invoiceNumber,
            vendorName = entity.vendorName,
            invoiceDate = entity.invoiceDate,
            totalAmount = entity.totalAmount,
            currency = entity.currency,
            ocrConfidence = entity.ocrConfidence,
            extractionTimestamp = entity.extractionTimestamp,
            manualReviewNeeded = entity.manualReviewNeeded,
            lineItems = lineItems.map { lineItem ->
                LineItem(
                    id = lineItem.id,
                    description = lineItem.description,
                    quantity = lineItem.quantity,
                    unitPrice = lineItem.unitPrice,
                    lineTotal = lineItem.lineTotal
                )
            },
            rawOcrText = entity.rawOcrText
        )
    }
}
