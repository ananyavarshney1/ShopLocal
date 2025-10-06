package com.example.shoplocaluser.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shoplocaluser.adapter.ShopListAdapter
import com.example.shoplocaluser.databinding.FragmentShopListBinding
import com.example.shoplocaluser.model.Shop
import com.google.firebase.database.*

class ShopListFragment : Fragment() {
    private var shopClickListener: ShopListAdapter.OnShopClickListener? = null

    fun setOnShopClickListener(listener: ShopListAdapter.OnShopClickListener) {
        shopClickListener = listener
    }

    private lateinit var binding: FragmentShopListBinding
    private lateinit var shopAdapter: ShopListAdapter
    private val shops = mutableListOf<Shop>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentShopListBinding.inflate(inflater, container, false)
        shopAdapter = ShopListAdapter(shops, listener = object : ShopListAdapter.OnShopClickListener {
            override fun onShopClick(shopId: String) {
                shopClickListener?.onShopClick(shopId)
            }
        })
        binding.shopRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.shopRecyclerView.adapter = shopAdapter
        fetchShops()
        return binding.root
    }

    private fun fetchShops() {
        val ref = FirebaseDatabase.getInstance().reference.child("shops")
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                shops.clear()
                for (shopSnap in snapshot.children) {
                    val shop = shopSnap.getValue(Shop::class.java)
                    shop?.let { shops.add(it) }
                }
                shopAdapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
