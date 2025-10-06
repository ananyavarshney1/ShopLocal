package com.example.shoplocaluser.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shoplocaluser.R
import com.example.shoplocaluser.adapter.NotificationAdapter
import com.example.shoplocaluser.databinding.FragmentNotificationBottomBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class NotificationBottomFragment : BottomSheetDialogFragment() {
    private lateinit var binding : FragmentNotificationBottomBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentNotificationBottomBinding.inflate(layoutInflater, container, false)
        val notifications = listOf("Your order has been cancelled",
            "Order has been taken by the driver",
            "Congrats, your order has been placed")
        val notificationImage = listOf(R.drawable.sademoji, R.drawable.icon__3_, R.drawable.group_805)

        val adapter = NotificationAdapter(ArrayList(notifications), ArrayList(notificationImage))
        binding.notificationRecyclerView.layoutManager= LinearLayoutManager(requireContext())
        binding.notificationRecyclerView.adapter= adapter
        return binding.root
    }

    companion object {
    }
}