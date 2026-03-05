package com.example.invoiceextractor.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.invoiceextractor.data.repository.InvoiceRepository
import com.example.invoiceextractor.model.ExtractionState
import com.example.invoiceextractor.model.Invoice
import com.example.invoiceextractor.usecase.ProcessInvoiceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * InvoiceViewModel manages UI state and business logic for invoice extraction.
 * Handles state management with Kotlin StateFlow for reactive UI updates.
 *
 * Architecture: MVVM pattern - ViewModel is lifecycle-aware and survives config changes.
 * All long-running operations run on Dispatchers.IO via coroutines.
 */
@HiltViewModel
class InvoiceViewModel @Inject constructor(
    private val processInvoiceUseCase: ProcessInvoiceUseCase,
    private val invoiceRepository: InvoiceRepository
) : ViewModel() {

    // === State Flows ===

    /**
     * Extraction processing state (Idle/Processing/Success/Error)
     * UI observes this to show loading spinners, success screens, etc.
     */
    private val _extractionState = MutableStateFlow<ExtractionState>(ExtractionState.Idle)
    val extractionState: StateFlow<ExtractionState> = _extractionState.asStateFlow()

    /**
     * List of all saved invoices
     * UI updates in real-time as invoices are added/deleted
     */
    private val _invoicesList = MutableStateFlow<List<Invoice>>(emptyList())
    val invoicesList: StateFlow<List<Invoice>> = _invoicesList.asStateFlow()

    /**
     * Currently viewing invoice details
     */
    private val _currentInvoice = MutableStateFlow<Invoice?>(null)
    val currentInvoice: StateFlow<Invoice?> = _currentInvoice.asStateFlow()

    // === Initialization ===

    init {
        // Subscribe to all invoices from repository
        viewModelScope.launch {
            invoiceRepository.getAllInvoicesFlow().collect { invoices ->
                _invoicesList.value = invoices
            }
        }
    }

    // === Public Methods ===

    /**
     * Start invoice extraction from image URI.
     * Updates state to Processing, then Success or Error based on result.
     *
     * @param imageUri URI of invoice image to process
     */
    fun processInvoiceImage(imageUri: Uri) {
        viewModelScope.launch {
            _extractionState.value = ExtractionState.Processing

            val result = processInvoiceUseCase(imageUri)

            result.onSuccess { invoice ->
                _extractionState.value = ExtractionState.Success(invoice)
                _currentInvoice.value = invoice
            }

            result.onFailure { exception ->
                _extractionState.value = ExtractionState.Error(exception)
            }
        }
    }

    /**
     * Fetch invoice details by ID.
     *
     * @param invoiceId ID of invoice to load
     */
    fun getInvoiceDetail(invoiceId: Int) {
        viewModelScope.launch {
            val invoice = invoiceRepository.getInvoiceById(invoiceId)
            _currentInvoice.value = invoice
        }
    }

    /**
     * Delete an invoice from database.
     *
     * @param invoiceId ID of invoice to delete
     */
    fun deleteInvoice(invoiceId: Int) {
        viewModelScope.launch {
            invoiceRepository.deleteInvoice(invoiceId)
        }
    }

    /**
     * Reset extraction state to idle.
     * Call after user dismisses success/error dialogs.
     */
    fun resetExtractionState() {
        _extractionState.value = ExtractionState.Idle
    }

    /**
     * Clear current invoice (when returning from detail view).
     */
    fun clearCurrentInvoice() {
        _currentInvoice.value = null
    }
}
