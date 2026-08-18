package com.example.acbademadminpanel.ui.pharmacies

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.acbademadminpanel.databinding.ItemMatchCandidateBinding
import com.example.acbademadminpanel.data.enum.FieldMatchLevel
import com.example.acbademadminpanel.data.model.MatchCandidate
import com.example.acbademadminpanel.utils.ScoreColor

class MatchCandidateAdapter(
    private val onItemClick: (MatchCandidate) -> Unit
) : ListAdapter<MatchCandidate, MatchCandidateAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemMatchCandidateBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MatchCandidate) {
            binding.tvName.text = item.pharmacy.name
            binding.tvAddress.text = item.pharmacy.address
            binding.tvPhone.text = item.pharmacy.phoneNumber
            binding.tvScore.text = "%${item.score}"

            val style = ScoreColor.styleFor(item.score)
            binding.tvScore.setTextColor(style.text)
            (binding.tvScore.background as? GradientDrawable)?.setColor(style.background)
                ?: run {
                    val drawable = GradientDrawable().apply {
                        cornerRadius = 20f
                        setColor(style.background)
                    }
                    binding.tvScore.background = drawable
                }

            bindIndicator(binding.tvNameMatch, item.fieldMatch.nameLevel)
            bindIndicator(binding.tvAddressMatch, item.fieldMatch.addressLevel)
            bindIndicator(binding.tvPhoneMatch, item.fieldMatch.phoneLevel)

            binding.root.setOnClickListener { onItemClick(item) }
        }

        private fun bindIndicator(view: android.widget.TextView, level: FieldMatchLevel) {
            val (bg, text) = when (level) {
                FieldMatchLevel.STRONG -> "#E6F4EA" to "#1E7E34"
                FieldMatchLevel.PARTIAL -> "#FFF4E5" to "#B85C00"
                FieldMatchLevel.WEAK -> "#F1F3F5" to "#ADB5BD"
            }
            val drawable = GradientDrawable().apply {
                cornerRadius = 16f
                setColor(android.graphics.Color.parseColor(bg))
            }
            view.background = drawable
            view.setTextColor(android.graphics.Color.parseColor(text))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMatchCandidateBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<MatchCandidate>() {
        override fun areItemsTheSame(oldItem: MatchCandidate, newItem: MatchCandidate) =
            oldItem.pharmacy.id == newItem.pharmacy.id

        override fun areContentsTheSame(oldItem: MatchCandidate, newItem: MatchCandidate) =
            oldItem == newItem
    }
}