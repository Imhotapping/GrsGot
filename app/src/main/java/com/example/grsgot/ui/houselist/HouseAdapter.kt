package com.example.grsgot.ui.houselist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.grsgot.databinding.ItemHouseBinding
import com.example.grsgot.domain.model.House
import com.example.grsgot.R


class HouseAdapter(
    private val onClick: (House) -> Unit
) : ListAdapter<House, HouseAdapter.HouseViewHolder>(DiffCallback) {

    inner class HouseViewHolder(
        private val binding: ItemHouseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(house: House) {
            binding.textHouseName.text = house.name
            binding.textMemberCount.text =
                binding.root.context.getString(R.string.member_count, house.characters.size)

            val listener = android.view.View.OnClickListener { onClick(house) }
            binding.root.setOnClickListener(listener)
            binding.root.isClickable = true
            binding.root.isFocusable = true
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HouseViewHolder {
        val binding = ItemHouseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HouseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HouseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<House>() {
        override fun areItemsTheSame(oldItem: House, newItem: House) = oldItem.name == newItem.name
        override fun areContentsTheSame(oldItem: House, newItem: House) = oldItem == newItem
    }
}