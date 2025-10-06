package com.example.shoplocaluser.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.shoplocaluser.databinding.BuyAgainItemBinding

class BuyAgainAdapter(private val buyAgainFoodName:MutableList<String>,
    private val buyAgainFoodPrice:MutableList<String>,
    private val buyAgainFoodImage: MutableList<String>,
    private var requireContext: Context
):RecyclerView.Adapter<BuyAgainAdapter.BuyAgainViewHolder>() {
    inner class BuyAgainViewHolder(private val binding: BuyAgainItemBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(foodName:String, foodPrice:String, foodImage:String) {
            binding.apply{
                buyAgainFoodName.text = foodName
                buyAgainFoodPrice.text = foodPrice
                val uri = foodImage
                Glide.with(requireContext).load(foodImage).into(binding.buyAgainFoodImage)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BuyAgainViewHolder {
        val binding = BuyAgainItemBinding.inflate(LayoutInflater.from(parent.context), parent,false)
        return BuyAgainViewHolder(binding)
    }

    override fun getItemCount(): Int = buyAgainFoodName.size

    override fun onBindViewHolder(holder: BuyAgainViewHolder, position: Int) {
        holder.bind(buyAgainFoodName[position], buyAgainFoodPrice[position], buyAgainFoodImage[position])
    }
}