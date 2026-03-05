package com.example.invoiceextractor.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.invoiceextractor.databinding.ItemLineItemBinding
import com.example.invoiceextractor.model.LineItem

/**
 * RecyclerView adapter for displaying invoice line items.
 */
class LineItemAdapter : ListAdapter<LineItem, LineItemAdapter.LineItemViewHolder>(LineItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineItemViewHolder {
        val binding = ItemLineItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LineItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LineItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LineItemViewHolder(
        private val binding: ItemLineItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LineItem) {
            binding.apply {
                description.text = item.description
                quantity.text = String.format("%.2f", item.quantity)
                unitPrice.text = String.format("%.2f", item.unitPrice)
                lineTotal.text = String.format("%.2f", item.lineTotal)
            }
        }
    }

    /**
     * DiffUtil callback for efficient updates.
     */
    private class LineItemDiffCallback : DiffUtil.ItemCallback<LineItem>() {
        override fun areItemsTheSame(oldItem: LineItem, newItem: LineItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LineItem, newItem: LineItem): Boolean {
            return oldItem == newItem
        }
    }
}
