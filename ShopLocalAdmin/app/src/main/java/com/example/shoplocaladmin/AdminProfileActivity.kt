package com.example.shoplocaladmin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.shoplocaladmin.databinding.ActivityAdminProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminProfileActivity : AppCompatActivity() {
    private val binding: ActivityAdminProfileBinding by lazy{
        ActivityAdminProfileBinding.inflate(layoutInflater)
    }
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var adminReference: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        adminReference = database.reference.child("user")
        binding.backButton.setOnClickListener{
            finish()
        }

        binding.saveInfoButton.setOnClickListener{
            updateUserData()
        }

        binding.name.isEnabled = false
        binding.email.isEnabled = false
        binding.address.isEnabled = false
        binding.phone.isEnabled = false
        binding.password.isEnabled = false
        binding.shopName.isEnabled = false
        binding.saveInfoButton.isEnabled = false
        var isEnable = false
        binding.editButton.setOnClickListener{
            isEnable = !isEnable
            binding.name.isEnabled = isEnable
            binding.email.isEnabled = isEnable
            binding.address.isEnabled = isEnable
            binding.phone.isEnabled = isEnable
            binding.password.isEnabled = isEnable
            binding.shopName.isEnabled = isEnable
            if(isEnable){
                binding.name.requestFocus()
            }
            binding.saveInfoButton.isEnabled = isEnable

        }

        retrieveUserData()
    }

    private fun updateUserData() {

        val ownerName = binding.name.text.toString()
        val shopName = binding.shopName.text.toString()
        var updateName = binding.name.text.toString()
        var updateEmail = binding.email.text.toString()
        var updatePassword = binding.password.text.toString()
        var updatePhone = binding.phone.text.toString()
        var updateAddress = binding.address.text.toString()

        val currentUserUid = auth.currentUser?.uid
        if(currentUserUid!=null){
            val userReference = adminReference.child(currentUserUid)
            userReference.child("name").setValue(updateName)
            userReference.child("email").setValue(updateEmail)
            userReference.child("password").setValue(updatePassword)
            userReference.child("phone").setValue(updatePhone)
            userReference.child("address").setValue(updateAddress)

            val shopReference = database.reference.child("shops").child(currentUserUid)
            shopReference.child("name").setValue(shopName) // Shop name
            shopReference.child("ownerName").setValue(ownerName)
            shopReference.child("address").setValue(updateAddress)
            shopReference.child("phone").setValue(updatePhone)

            Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()

            //update the email and password for firebase authentication
            auth.currentUser?.updateEmail(updateEmail)
            auth.currentUser?.updatePassword(updatePassword)
        }else{
            Toast.makeText(this, "Profile not updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun retrieveUserData() {
        val currentUserUid  = auth.currentUser?.uid
        if(currentUserUid !=null){
            val userReference = adminReference.child(currentUserUid)
            userReference.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if(snapshot.exists()){
                        var ownerName = snapshot.child("name").getValue()
                        var email = snapshot.child("email").getValue()
                        var password = snapshot.child("password").getValue()
                        var address = snapshot.child("address").getValue()
                        var phone = snapshot.child("phone").getValue()
                        val shopName = snapshot.child("nameOfRestaurant").getValue()
                        setDataToTextView(ownerName, email, password, address, phone, shopName )
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })
        }
    }

    private fun setDataToTextView(
        ownerName: Any?,
        email: Any?,
        password: Any?,
        address: Any?,
        phone: Any?,
        shopName: Any?
    ) {
        binding.name.setText(ownerName.toString())
        binding.email.setText(email.toString())
        binding.password.setText(password.toString())
        binding.address.setText(address.toString())
        binding.phone.setText(phone.toString())
        binding.shopName.setText(shopName.toString())
    }
}