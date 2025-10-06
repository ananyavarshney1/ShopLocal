package com.example.shoplocaluser

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.shoplocaluser.databinding.ActivityDetailsBinding
import com.example.shoplocaluser.model.CartItems
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class DetailsActivity : AppCompatActivity() {
    private var foodName:String?= null
    private var foodImage:String?= null
    private var foodDescription:String?= null
    private var foodIngredients:String?= null
    private var foodPrice:String?= null
    private lateinit var auth: FirebaseAuth

    private lateinit var binding : ActivityDetailsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        foodName = intent.getStringExtra("MenuItemName")
        foodDescription = intent.getStringExtra("MenuItemDescription")
        foodIngredients = intent.getStringExtra("MenuItemIngredients")
        foodPrice = intent.getStringExtra("MenuItemPrice")
        foodImage = intent.getStringExtra("MenuItemImage")
        with(binding){
            detailFoodName.text = foodName
            detailDescription.text = foodDescription
            detailIngredients.text = foodIngredients
            Glide.with(this@DetailsActivity).load(foodImage).into(detailFoodImage)

        }
        binding.imageButton.setOnClickListener{
            finish()
        }
        binding.addItemButton.setOnClickListener{
            addItemToCart()
        }

        val userId = auth.currentUser?.uid ?: return
        val shopId = intent.getStringExtra("shopId") ?: return  // Pass shopId via intent
        listenCartStatus(userId, shopId, foodName ?: "")
    }

    private fun addItemToCart() {
        val database = FirebaseDatabase.getInstance().reference
        val userId = auth.currentUser?.uid ?: return
        val shopId = intent.getStringExtra("shopId")?:return  // Pass shopId via intent

        val cartItem = CartItems(
            foodName.toString(),
            foodPrice.toString(),
            foodDescription.toString(),
            foodImage.toString(),
            1,
            foodIngredients.toString(),
            shopId
        )

        val cartRef = database.child("user").child(userId).child("cartItems")
        cartRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var existingShopId: String? = null
                for (itemSnap in snapshot.children) {
                    val item = itemSnap.getValue(CartItems::class.java)
                    if (item?.shopId != null) {
                        existingShopId = item.shopId
                        break
                    }
                }
                if (existingShopId == null || existingShopId == shopId) {
                    cartRef.push().setValue(cartItem)
                        .addOnSuccessListener {
                            Toast.makeText(this@DetailsActivity, "Item added to cart", Toast.LENGTH_SHORT).show()
                            binding.addItemButton.text = "Added"
                            binding.addItemButton.isEnabled = false
                        }.addOnFailureListener {
                            Toast.makeText(this@DetailsActivity, "Sorry, Item not added", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    showClearCartDialog {
                        cartRef.removeValue().addOnSuccessListener {
                            cartRef.push().setValue(cartItem)
                                .addOnSuccessListener {
                                    Toast.makeText(this@DetailsActivity, "Item added to cart", Toast.LENGTH_SHORT).show()
                                    binding.addItemButton.text = "Added"
                                    binding.addItemButton.isEnabled = false
                                }.addOnFailureListener {
                                    Toast.makeText(this@DetailsActivity, "Sorry, Item not added", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showClearCartDialog(onClear: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle("Clear Cart?")
            .setMessage("Your cart contains items from another shop. Clear cart to add this item?")
            .setPositiveButton("Clear") { _, _ -> onClear() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun listenCartStatus(userId: String, shopId: String, foodName: String) {
        val cartRef = FirebaseDatabase.getInstance()
            .reference.child("user").child(userId).child("cartItems")

        cartRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var inCart = false
                for (itemSnap in snapshot.children) {
                    val item = itemSnap.getValue(CartItems::class.java)
                    if (item?.foodName == foodName && item.shopId == shopId) {
                        inCart = true
                        break
                    }
                }

                if (inCart) {
                    binding.addItemButton.text = "Added"
                    binding.addItemButton.isEnabled = false
                } else {
                    binding.addItemButton.text = "Add to Cart"
                    binding.addItemButton.isEnabled = true
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }


}