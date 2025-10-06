package com.example.shoplocaluser.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.shoplocaluser.databinding.ShopItemBinding
import com.example.shoplocaluser.model.Shop

class ShopListAdapter(
    private val shops: List<Shop>,
    private val listener: OnShopClickListener
) : RecyclerView.Adapter<ShopListAdapter.ShopListViewHolder>() {
    interface OnShopClickListener {
        fun onShopClick(shopId: String)
    }
    inner class ShopListViewHolder(val binding: ShopItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(shop: Shop) {
            binding.root.setOnClickListener {
                listener.onShopClick(shop.shopId ?: "")
            }
            binding.shopName.text = shop.name
            binding.shopAddress.text = shop.address
            binding.shopPhone.text = shop.phone
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShopListViewHolder {
        val binding = ShopItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ShopListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShopListViewHolder, position: Int) {
        holder.bind(shops[position])
    }

    override fun getItemCount() = shops.size
}
