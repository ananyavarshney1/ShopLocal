package com.example.shoplocaluser

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.shoplocaluser.databinding.ActivityChooseLocationBinding

class ChooseLocationActivity : AppCompatActivity() {
    private val binding : ActivityChooseLocationBinding by lazy{
        ActivityChooseLocationBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val locationList = listOf("Delhi", "Mumbai", "Bangalore", "Lucknow", "Hyderabad")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, locationList)
        val autoCompleteTextView = binding.listOfLocation
        autoCompleteTextView.setAdapter(adapter)


        binding.nextButton.setOnClickListener {
            val selectedLocation = autoCompleteTextView.text.toString().trim()

            if (selectedLocation.isNotEmpty() && locationList.contains(selectedLocation)) {
                // Pass location
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("location", selectedLocation)
                startActivity(intent)
                finish()
            } else {
                autoCompleteTextView.error = "Please select a valid location"
            }
        }
    }
}