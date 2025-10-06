package com.example.shoplocaladmin.model

data class ShopModel(
    val shopId: String = "",
    val name: String = "",
    val ownerName: String = "",
    val address: String = "",
    val phone: String = "",
    val menu: HashMap<String, AllMenu>? = null // menu items by itemId
)
