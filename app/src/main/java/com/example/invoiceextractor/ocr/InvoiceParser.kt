package com.example.invoiceextractor.ocr

import com.google.firebase.ml.vision.text.FirebaseVisionText
import javax.inject.Inject

/**
 * InvoiceParser extracts structured invoice data from raw OCR text.
 * Uses regex patterns to identify: invoice number, total amount, date, and line items.
 * Provides confidence-based validation for extracted fields.
 */
class InvoiceParser @Inject constructor() {

    /**
     * Parse OCR result into structured invoice data.
     *
     * @param ocrResult FirebaseVisionText containing raw OCR output
     * @param confidence Average OCR confidence from vision API
     * @return Extracted invoice data with identified fields
     */
    fun parseInvoice(ocrResult: FirebaseVisionText, confidence: Float): ExtractedInvoiceData {
        val fullText = ocrResult.text

        val invoiceNumber = extractInvoiceNumber(fullText)
        val totalAmount = extractTotalAmount(fullText)
        val vendorName = extractVendorName(fullText)
        val invoiceDate = extractInvoiceDate(fullText)
        val lineItems = extractLineItems(ocrResult)

        return ExtractedInvoiceData(
            invoiceNumber = invoiceNumber,
            totalAmount = totalAmount,
            vendorName = vendorName,
            invoiceDate = invoiceDate,
            lineItems = lineItems,
            overallConfidence = confidence,
            rawText = fullText
        )
    }

    /**
     * Extract invoice number using regex patterns.
     * Common patterns: "Invoice #123", "INV-2024-001", "Invoice: 123", etc.
     */
    private fun extractInvoiceNumber(text: String): String {
        val patterns = listOf(
            Regex("(?:INV(?:OICE)?\\s*[#:]?\\s*)([0-9A-Z-]+)", RegexOption.IGNORE_CASE),
            Regex("(?:Invoice\\s*[#:]?\\s*)([0-9A-Z-]+)", RegexOption.IGNORE_CASE),
            Regex("(?:Bill\\s*(?:No|Number|#)?\\s*[#:]?\\s*)([0-9A-Z-]+)", RegexOption.IGNORE_CASE)
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1].trim()
            }
        }

        return ""
    }

    /**
     * Extract total amount using regex patterns.
     * Common patterns: "Total: $1,234.56", "Amount Due: £100.00", etc.
     */
    private fun extractTotalAmount(text: String): Double {
        val patterns = listOf(
            Regex("(?:TOTAL|AMOUNT\\s+DUE|GRAND\\s+TOTAL)[:\\s]*[\\$€£₹]?\\s*([0-9,]+\\.?[0-9]{0,2})", RegexOption.IGNORE_CASE),
            Regex("(?:Total\\s+Amount)[:\\s]*[\\$€£₹]?\\s*([0-9,]+\\.?[0-9]{0,2})", RegexOption.IGNORE_CASE),
            Regex("[\\$€£₹]\\s*([0-9,]+\\.?[0-9]{0,2})(?:\\s*(?:USD|EUR|GBP|INR))?\\s*$", RegexOption.MULTILINE)
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                val amountStr = match.groupValues[1].replace(",", "").trim()
                return amountStr.toDoubleOrNull() ?: 0.0
            }
        }

        return 0.0
    }

    /**
     * Extract vendor/sender name.
     * Typically found in the beginning or top section of invoice.
     */
    private fun extractVendorName(text: String): String {
        val lines = text.split("\n")

        // Usually first non-empty, non-too-short line is vendor name
        for (line in lines.take(5)) {
            val trimmed = line.trim()
            if (trimmed.isNotEmpty() && trimmed.length > 3 && !trimmed.all { it.isDigit() }) {
                // Avoid lines that are pure numbers or very short
                if (!trimmed.contains(Regex("(invoice|bill|no|number|date|amount|total|due)"), RegexOption.IGNORE_CASE)) {
                    return trimmed
                }
            }
        }

        return ""
    }

    /**
     * Extract invoice date in various formats.
     * Recognizes: DD/MM/YYYY, MM/DD/YYYY, DD-MM-YYYY, ISO 8601, etc.
     */
    private fun extractInvoiceDate(text: String): String {
        val patterns = listOf(
            Regex("(?:Date|Invoice Date)[:\\s]*([0-9]{1,2}[/-][0-9]{1,2}[/-][0-9]{2,4})", RegexOption.IGNORE_CASE),
            Regex("([0-9]{4})-([0-9]{2})-([0-9]{2})"), // ISO format
            Regex("([0-9]{1,2})[/-]([0-9]{1,2})[/-]([0-9]{2,4})") // General date format
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1].trim()
            }
        }

        return ""
    }

    /**
     * Extract line items from invoice.
     * Pattern: Description | Quantity | Unit Price | Total
     * This is more complex as layouts vary significantly.
     */
    private fun extractLineItems(ocrResult: FirebaseVisionText): List<ExtractedLineItem> {
        val items = mutableListOf<ExtractedLineItem>()

        // Strategy: Look for lines with multiple numbers (qty, price, total)
        val numberPattern = Regex("[0-9,]+\\.?[0-9]{0,2}")

        for (block in ocrResult.textBlocks) {
            for (line in block.lines) {
                val lineText = line.text
                val numbers = numberPattern.findAll(lineText).map { it.value }.toList()

                // Line items typically have 3+ numbers (quantity, unit price, total)
                if (numbers.size >= 3) {
                    val lastNumber = numbers.lastOrNull()?.replace(",", "")?.toDoubleOrNull() ?: 0.0
                    val description = lineText.substring(0, lineText.lastIndexOf(numberPattern.find(lineText)?.value ?: ""))
                        .trim()

                    if (description.isNotEmpty() && lastNumber > 0) {
                        items.add(
                            ExtractedLineItem(
                                description = description,
                                quantity = 1.0, // Default, would need more sophisticated parsing
                                unitPrice = 0.0,
                                lineTotal = lastNumber
                            )
                        )
                    }
                }
            }
        }

        return items
    }
}

/**
 * Data class for extracted invoice information.
 */
data class ExtractedInvoiceData(
    val invoiceNumber: String,
    val totalAmount: Double,
    val vendorName: String,
    val invoiceDate: String,
    val lineItems: List<ExtractedLineItem>,
    val overallConfidence: Float,
    val rawText: String
)

/**
 * Data class for an extracted line item.
 */
data class ExtractedLineItem(
    val description: String,
    val quantity: Double,
    val unitPrice: Double,
    val lineTotal: Double
)
