package com.example.bjbo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bjbo.R
import com.example.bjbo.databinding.ItemWalletTransactionBinding
import com.example.bjbo.model.BjpayTransaction
import com.example.bjbo.util.FormatUtils

class WalletTransactionAdapter(
    private val transactions: List<BjpayTransaction>
) : RecyclerView.Adapter<WalletTransactionAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemWalletTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWalletTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = transactions[position]
        holder.binding.apply {
            tvDescription.text = item.description ?: "Transaksi BJPay"
            tvDate.text = item.created_at ?: "-"

            val formatted = FormatUtils.formatRupiah(item.amount)
            val txType = item.type.orEmpty()
            if (txType == "topup" || txType == "refund") {
                tvAmount.text = "+ $formatted"
                tvAmount.setTextColor(root.context.getColor(R.color.primary))
            } else {
                tvAmount.text = "- $formatted"
                tvAmount.setTextColor(root.context.getColor(R.color.danger_red))
            }
        }
    }

    override fun getItemCount(): Int = transactions.size
}
