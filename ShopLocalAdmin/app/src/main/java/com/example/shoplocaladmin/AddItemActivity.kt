package com.example.shoplocaladmin

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.shoplocaladmin.databinding.ActivityAddItemBinding
import com.example.shoplocaladmin.model.AllMenu
import com.example.shoplocaladmin.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddItemActivity : AppCompatActivity() {

    //Food item details
    private lateinit var foodName: String
    private lateinit var foodPrice: String
    private lateinit var foodDescription: String
    private var foodImageUri: Uri? = null
    private lateinit var foodIngredient: String
    private lateinit var shopId: String

    //Firebase
    private lateinit var auth : FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var binding : ActivityAddItemBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        shopId = intent.getStringExtra("SHOP_ID") ?: return // Pass shopId from previous activity
        //initialize
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        binding.addItemButton.setOnClickListener{
            //get data
            foodName = binding.foodName.text.toString().trim()
            foodPrice = binding.foodPrice.text.toString().trim()
            foodDescription = binding.description.text.toString().trim()
            foodIngredient = binding.ingredient.text.toString().trim()

            if(!(foodName.isBlank() || foodPrice.isBlank() || foodDescription.isBlank() || foodIngredient.isBlank())){
                uploadData()
                Toast.makeText(this, "Item Added Successfully", Toast.LENGTH_SHORT).show()
                finish()
            }else{
                Toast.makeText(this, "Fill all the details", Toast.LENGTH_SHORT).show()
            }
        }
        binding.selectedImage.setOnClickListener{
            pickImage.launch("image/*")
        }

        binding.backButton.setOnClickListener{
            finish()
        }
    }

    private fun uploadData() {
        val menuRef = database.getReference("shops").child(shopId).child("menu")
        val newItemKey = menuRef.push().key ?: return

        if (foodImageUri != null) {
            val file = File(foodImageUri!!.path ?: return)
            val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())

            val service = RetrofitClient.instance
            val call = service.uploadImage(
                authHeader = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFncmFpcXVhb2h3ZmV5cHhybnZuIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTY2NTkyOTQsImV4cCI6MjA3MjIzNTI5NH0.ANnzYrZJKhKhQzKvtJQKlUytcu_nizABBdOHGyl3sZc", // Replace with your actual anon key
                bucket = "menu_images", // bucket name
                filename = "${newItemKey}.jpg",
                image = requestBody
            )

            call.enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    if (response.isSuccessful) {
                        val imageUrl = "https://agraiquaohwfeypxrnvn.supabase.co/storage/v1/object/public/menu_images/${newItemKey}.jpg"
                        saveMenuItem(newItemKey, imageUrl)
                    } else {
                        Toast.makeText(this@AddItemActivity, "Image upload failed", Toast.LENGTH_SHORT).show()
                        saveMenuItem(newItemKey, null)
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Toast.makeText(this@AddItemActivity, "Image upload error: ${t.message}", Toast.LENGTH_SHORT).show()
                    saveMenuItem(newItemKey, null)
                }
            })
        } else {
            saveMenuItem(newItemKey, null)
        }
    }

    private fun saveMenuItem(key: String, imageUrl: String?) {
        val newItem = AllMenu(
            key,
            foodName = foodName,
            foodPrice = foodPrice,
            foodDescription = foodDescription,
            foodIngredient = foodIngredient,
            foodImage = imageUrl ?: "" // or null if your model allows
        )

        database.getReference("shops").child(shopId).child("menu").child(key).setValue(newItem)
            .addOnSuccessListener {
                Toast.makeText(this, "Item added successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add item", Toast.LENGTH_SHORT).show()
            }
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()){uri->
        if(uri!=null){
            binding.selectedImage.setImageURI(uri)
        }
    }
}