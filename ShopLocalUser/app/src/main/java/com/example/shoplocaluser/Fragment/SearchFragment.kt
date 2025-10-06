package com.example.shoplocaluser.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shoplocaluser.adapter.ShopListAdapter
import com.example.shoplocaluser.databinding.FragmentSearchBinding
import com.example.shoplocaluser.model.Shop
import com.google.firebase.database.*

class SearchFragment : Fragment() {
    private lateinit var binding: FragmentSearchBinding
    private lateinit var adapter: ShopListAdapter
    private lateinit var database: FirebaseDatabase
    private val originalShops = mutableListOf<Shop>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSearchBinding.inflate(inflater, container, false)
        retrieveShops()
        setUpSearchView()
        return binding.root
    }

    private fun retrieveShops() {
        database = FirebaseDatabase.getInstance()
        val shopReference: DatabaseReference = database.reference.child("shops")
        shopReference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                originalShops.clear()
                for (shopSnapshot in snapshot.children) {
                    val shop = shopSnapshot.getValue(Shop::class.java)
                    shop?.let { originalShops.add(it) }
                }
                showAllShops()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showAllShops() {
        val filteredShops = ArrayList(originalShops)
        setAdapter(filteredShops)
    }

    private fun setAdapter(filteredShops: List<Shop>) {
        adapter = ShopListAdapter(filteredShops, object : ShopListAdapter.OnShopClickListener {
            override fun onShopClick(shopId: String) {
                // Handle shop click if needed
            }
        })
        binding.menuRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.menuRecyclerView.adapter = adapter
    }

    private fun setUpSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                filterShops(query)
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                filterShops(newText)
                return true
            }
        })
    }

    private fun filterShops(query: String) {
        val filteredShops = originalShops.filter {
            it.name?.contains(query, ignoreCase = true) == true
        }
        setAdapter(filteredShops)
    }
}
