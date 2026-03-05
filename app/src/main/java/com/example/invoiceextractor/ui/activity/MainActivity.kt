package com.example.invoiceextractor.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.invoiceextractor.R
import com.example.invoiceextractor.model.ExtractionState
import com.example.invoiceextractor.model.Invoice
import com.example.invoiceextractor.ui.adapter.InvoiceAdapter
import com.example.invoiceextractor.ui.viewmodel.InvoiceViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * MainActivity is the main entry point of the app.
 * Displays:
 * - Two action buttons: "Capture Photo" and "Upload Invoice"
 * - RecyclerView list of previously extracted invoices
 *
 * Handles navigation to camera and file picker activities.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: InvoiceViewModel by viewModels()
    private lateinit var invoicesRecyclerView: RecyclerView
    private lateinit var invoiceAdapter: InvoiceAdapter
    private lateinit var captureButton: Button
    private lateinit var uploadButton: Button

    // === Activity Result Contracts ===

    /**
     * Register for camera activity result.
     * On success, navigates to InvoiceDetailActivity with the invoice.
     */
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val invoiceId = result.data?.getIntExtra("INVOICE_ID", -1) ?: -1
                if (invoiceId != -1) {
                    navigateToDetail(invoiceId)
                }
            }
        }

    /**
     * Register for file picker result.
     * Opens file picker for selecting images or PDFs.
     */
    private val filePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                // Process the selected file
                viewModel.processInvoiceImage(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupRecyclerView()
        observeViewModelState()
    }

    /**
     * Initialize UI views and set click listeners.
     */
    private fun setupViews() {
        captureButton = findViewById(R.id.btn_capture_photo)
        uploadButton = findViewById(R.id.btn_upload_invoice)
        invoicesRecyclerView = findViewById(R.id.invoices_recycler_view)

        captureButton.setOnClickListener {
            val intent = Intent(this, CameraActivity::class.java)
            cameraLauncher.launch(intent)
        }

        uploadButton.setOnClickListener {
            // Open file picker for images and PDFs
            filePicker.launch(arrayOf("image/*", "application/pdf"))
        }
    }

    /**
     * Setup RecyclerView with adapter for displaying invoices list.
     */
    private fun setupRecyclerView() {
        invoiceAdapter = InvoiceAdapter(
            onItemClick = { invoice ->
                navigateToDetail(invoice.id)
            },
            onDeleteClick = { invoiceId ->
                viewModel.deleteInvoice(invoiceId)
            }
        )

        invoicesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = invoiceAdapter
        }
    }

    /**
     * Observe ViewModel state and update UI accordingly.
     */
    private fun observeViewModelState() {
        lifecycleScope.launch {
            // Observe invoices list
            viewModel.invoicesList.collect { invoices ->
                invoiceAdapter.submitList(invoices)
            }
        }

        lifecycleScope.launch {
            // Observe extraction state
            viewModel.extractionState.collect { state ->
                when (state) {
                    is ExtractionState.Processing -> {
                        // Show loading indicator (optional)
                    }

                    is ExtractionState.Success -> {
                        // Navigate to detail view
                        navigateToDetail(state.invoice.id)
                        viewModel.resetExtractionState()
                    }

                    is ExtractionState.Error -> {
                        // Show error message
                        showError(state.exception.message ?: "Unknown error")
                        viewModel.resetExtractionState()
                    }

                    else -> {}
                }
            }
        }
    }

    /**
     * Navigate to invoice detail view.
     */
    private fun navigateToDetail(invoiceId: Int) {
        val intent = Intent(this, InvoiceDetailActivity::class.java).apply {
            putExtra("INVOICE_ID", invoiceId)
        }
        startActivity(intent)
    }

    /**
     * Display error message to user.
     */
    private fun showError(message: String) {
        // TODO: Implement error display (Toast, SnackBar, Dialog)
        android.util.Log.e("MainActivity", "Error: $message")
    }
}
