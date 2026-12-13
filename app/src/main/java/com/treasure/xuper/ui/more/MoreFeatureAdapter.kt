package com.treasure.xuper.ui.more

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.treasure.xuper.databinding.ItemFeatureBinding

data class FeatureItem(
    val icon: String,
    val name: String,
)

class MoreFeatureAdapter(
    private val items: List<FeatureItem>,
    private val onClick: (FeatureItem) -> Unit,
) : RecyclerView.Adapter<MoreFeatureAdapter.FeatureViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeatureViewHolder {
        return FeatureViewHolder(
            ItemFeatureBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: FeatureViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class FeatureViewHolder(
        private val binding: ItemFeatureBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FeatureItem) {
            binding.tvFeatureIcon.text = item.icon
            binding.tvFeatureName.text = item.name
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
