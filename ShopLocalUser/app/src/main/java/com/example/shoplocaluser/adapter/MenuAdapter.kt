package com.example.shoplocaluser.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.shoplocaluser.DetailsActivity
import com.example.shoplocaluser.databinding.MenuItemBinding
import com.example.shoplocaluser.model.MenuItem

class MenuAdapter(
    private val menuItems:List<MenuItem>,
    private val requireContext: Context,
    private val shopId: String
): RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = MenuItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun getItemCount(): Int = menuItems.size

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(position)
    }
    inner class MenuViewHolder(private val binding: MenuItemBinding): RecyclerView.ViewHolder(binding.root) {
        init{
            binding.root.setOnClickListener{
                val position = adapterPosition
                if(position!=RecyclerView.NO_POSITION){
                    openDetailsActivity(position)
                }
            }
        }

        private fun openDetailsActivity(position: Int) {
            val menuItem = menuItems[position]
            // intent to open details activity and pass data
            val intent = Intent(requireContext, DetailsActivity::class.java).apply{
                putExtra("MenuItemName", menuItem.foodName)
                putExtra("MenuItemImage", menuItem.foodImage)
                putExtra("MenuItemDescription", menuItem.foodDescription)
                putExtra("MenuItemIngredients", menuItem.foodIngredient)
                putExtra("MenuItemPrice", menuItem.foodPrice)
                putExtra("shopId", shopId)
            }
            //start the details activity
            requireContext.startActivity(intent)
        }

        //set data into recyclerview items
        fun bind(position: Int) {
            binding.apply{
                val menuItem = menuItems[position]
                menuFoodName.text = menuItem.foodName
                menuPrice.text = menuItem.foodPrice
                val uri = menuItem.foodImage
                Glide.with(requireContext).load(uri).into(menuImage)
            }
        }
    }
}

