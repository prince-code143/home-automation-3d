package com.homeautomation.threed

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.homeautomation.threed.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartProject.setOnClickListener {
            startActivity(Intent(this, FloorPlanActivity::class.java))
        }

        binding.btnViewPrevious.setOnClickListener {
            // TODO: Load previous projects
        }
    }
}
