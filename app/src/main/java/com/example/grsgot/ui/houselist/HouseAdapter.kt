package com.example.grsgot.ui.houselist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.grsgot.databinding.ItemHouseBinding
import com.example.grsgot.domain.model.House

class HouseAdapter(
    private val onClick: (House) -> Unit
) : ListAdapter<House, HouseAdapter.HouseViewHolder>(DiffCallback) {

    inner class HouseViewHolder(
        private val binding: ItemHouseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(house: House) {
            binding.textHouseName.text = house.name
            binding.textMemberCount.text = "${house.characters.size} members"
            binding.root.setOnClickListener { onClick(house) }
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