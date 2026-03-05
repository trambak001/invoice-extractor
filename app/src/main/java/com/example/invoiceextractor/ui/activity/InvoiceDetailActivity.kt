package com.example.invoiceextractor.ui.activity

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.invoiceextractor.R
import com.example.invoiceextractor.model.Invoice
import com.example.invoiceextractor.ui.adapter.LineItemAdapter
import com.example.invoiceextractor.ui.viewmodel.InvoiceViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * InvoiceDetailActivity displays the extracted invoice data in detail.
 * Shows:
 * - Invoice number, date, total amount
 * - Sender and receiver details
 * - Table of line items
 * - OCR confidence score
 * - Manual review flag if applicable
 *
 * Allows user to:
 * - View all extracted fields
 * - Delete invoice
 * - Edit fields (optional enhancement)
 */
@AndroidEntryPoint
class InvoiceDetailActivity : AppCompatActivity() {

    private val viewModel: InvoiceViewModel by viewModels()
    private lateinit var lineItemRecyclerView: RecyclerView
    private lateinit var lineItemAdapter: LineItemAdapter
    private lateinit var deleteButton: Button
    private lateinit var backButton: Button

    private var currentInvoiceId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invoice_detail)

        setupViews()
        setupRecyclerView()

        // Get invoice ID from intent
        currentInvoiceId = intent.getIntExtra("INVOICE_ID", -1)

        if (currentInvoiceId != -1) {
            viewModel.getInvoiceDetail(currentInvoiceId)
            observeInvoiceDetail()
        }
    }

    /**
     * Initialize UI views.
     */
    private fun setupViews() {
        deleteButton = findViewById(R.id.btn_delete)
        backButton = findViewById(R.id.btn_back)
        lineItemRecyclerView = findViewById(R.id.line_items_recycler_view)

        deleteButton.setOnClickListener {
            if (currentInvoiceId != -1) {
                viewModel.deleteInvoice(currentInvoiceId)
                finish()
            }
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    /**
     * Setup RecyclerView for line items.
     */
    private fun setupRecyclerView() {
        lineItemAdapter = LineItemAdapter()

        lineItemRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@InvoiceDetailActivity)
            adapter = lineItemAdapter
        }
    }

    /**
     * Observe current invoice from ViewModel and update UI.
     */
    private fun observeInvoiceDetail() {
        lifecycleScope.launch {
            viewModel.currentInvoice.collect { invoice ->
                if (invoice != null) {
                    displayInvoice(invoice)
                }
            }
        }
    }

    /**
     * Display invoice data in the UI.
     */
    private fun displayInvoice(invoice: Invoice) {
        // Invoice number
        val invoiceNumberView: TextView = findViewById(R.id.invoice_number_value)
        invoiceNumberView.text = invoice.invoiceNumber.ifEmpty { "N/A" }

        // Vendor name
        val vendorNameView: TextView = findViewById(R.id.vendor_name_value)
        vendorNameView.text = invoice.vendorName.ifEmpty { "N/A" }

        // Invoice date
        val invoiceDateView: TextView = findViewById(R.id.invoice_date_value)
        invoiceDateView.text = invoice.invoiceDate.ifEmpty { "N/A" }

        // Total amount
        val totalAmountView: TextView = findViewById(R.id.total_amount_value)
        totalAmountView.text = String.format(
            "%s %.2f",
            invoice.currency,
            invoice.totalAmount
        )

        // OCR confidence
        val confidenceView: TextView = findViewById(R.id.confidence_value)
        confidenceView.text = String.format(
            "%.1f%%",
            (invoice.ocrConfidence * 100)
        )

        // Manual review flag
        val manualReviewView: TextView = findViewById(R.id.manual_review_flag)
        manualReviewView.text = if (invoice.manualReviewNeeded) {
            "⚠️ Needs Review"
        } else {
            "✓ Verified"
        }

        // Line items
        if (invoice.lineItems.isNotEmpty()) {
            lineItemAdapter.submitList(invoice.lineItems)
        }

        // Extraction timestamp
        val timestampView: TextView = findViewById(R.id.extraction_timestamp)
        val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        timestampView.text = dateFormatter.format(invoice.extractionTimestamp)
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.clearCurrentInvoice()
    }
}
