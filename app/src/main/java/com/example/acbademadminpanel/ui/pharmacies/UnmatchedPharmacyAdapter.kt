package com.example.acbademadminpanel.ui.pharmacies

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.acbademadminpanel.data.model.UnmatchedPharmacy
import com.example.acbademadminpanel.databinding.ItemUnmatchedPharmacyBinding

class UnmatchedPharmacyAdapter(
    private val onItemClick: (UnmatchedPharmacy) -> Unit
) : ListAdapter<UnmatchedPharmacy, UnmatchedPharmacyAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemUnmatchedPharmacyBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: UnmatchedPharmacy) {
            binding.tvName.text = item.scrapedName
            binding.tvAddress.text = item.scrapedAddress
            binding.tvPhone.text = item.scrapedPhoneNumber
            binding.tvSource.text = item.dataSource

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUnmatchedPharmacyBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<UnmatchedPharmacy>() {
        override fun areItemsTheSame(oldItem: UnmatchedPharmacy, newItem: UnmatchedPharmacy) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: UnmatchedPharmacy, newItem: UnmatchedPharmacy) =
            oldItem == newItem
    }
}