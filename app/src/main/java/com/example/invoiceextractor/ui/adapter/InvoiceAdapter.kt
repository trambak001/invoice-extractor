package com.example.invoiceextractor.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.invoiceextractor.databinding.ItemInvoiceBinding
import com.example.invoiceextractor.model.Invoice
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * RecyclerView adapter for displaying list of invoices.
 * Handles click and delete callbacks.
 */
class InvoiceAdapter(
    private val onItemClick: (Invoice) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : ListAdapter<Invoice, InvoiceAdapter.InvoiceViewHolder>(InvoiceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceViewHolder {
        val binding = ItemInvoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InvoiceViewHolder(binding, onItemClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: InvoiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class InvoiceViewHolder(
        private val binding: ItemInvoiceBinding,
        private val onItemClick: (Invoice) -> Unit,
        private val onDeleteClick: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(invoice: Invoice) {
            binding.apply {
                invoiceNumber.text = "Invoice: ${invoice.invoiceNumber}"
                vendorName.text = "Vendor: ${invoice.vendorName}"
                totalAmount.text = "${invoice.currency} ${String.format("%.2f", invoice.totalAmount)}"

                val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                extractionDate.text = dateFormatter.format(invoice.extractionTimestamp)

                // Confidence indicator
                confidenceIndicator.text = String.format("%.0f%%", invoice.ocrConfidence * 100)

                // Manual review flag
                if (invoice.manualReviewNeeded) {
                    reviewFlag.text = "⚠️"
                } else {
                    reviewFlag.text = "✓"
                }

                // Click listeners
                root.setOnClickListener {
                    onItemClick(invoice)
                }

                deleteButton.setOnClickListener {
                    onDeleteClick(invoice.id)
                }
            }
        }
    }

    /**
     * DiffUtil callback for efficient RecyclerView updates.
     */
    private class InvoiceDiffCallback : DiffUtil.ItemCallback<Invoice>() {
        override fun areItemsTheSame(oldItem: Invoice, newItem: Invoice): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Invoice, newItem: Invoice): Boolean {
            return oldItem == newItem
        }
    }
}
