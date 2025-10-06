package com.example.shoplocaluser.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.interfaces.ItemClickListener
import com.denzcoskun.imageslider.models.SlideModel
import com.example.shoplocaluser.adapter.ShopListAdapter
import com.example.shoplocaluser.databinding.FragmentHomeBinding

class HomeFragment : Fragment() , ShopListAdapter.OnShopClickListener{
    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        // Get location passed from MainActivity
        val location = arguments?.getString("location")

        val shopListFragment = ShopListFragment()
        shopListFragment.setOnShopClickListener(this)
        // Show ShopListFragment by default
        childFragmentManager.beginTransaction()
            .replace(binding.shopListContainer.id, shopListFragment)
            .commit()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(com.example.shoplocaluser.R.drawable.banner, ScaleTypes.FIT))
        val imageSlider = binding.imageSlider
        imageSlider.setImageList(imageList, ScaleTypes.FIT)

        imageSlider.setItemClickListener(object : ItemClickListener {
            override fun doubleClick(position: Int) {
                // Optional: handle double click
            }

            override fun onItemSelected(position: Int) {
                val itemMessage = "SelectedImage $position"
                Toast.makeText(requireContext(), itemMessage, Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Called when a shop is clicked
    override fun onShopClick(shopId: String) {
        val bottomSheetDialog = MenuBottomSheetFragment.newInstance(shopId)
        bottomSheetDialog.show(parentFragmentManager, "MenuBottomSheet")
    }
}
