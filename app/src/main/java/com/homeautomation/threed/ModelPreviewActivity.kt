package com.homeautomation.threed

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.Sceneform
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.*
import com.google.ar.sceneform.ux.ArFragment
import com.homeautomation.threed.databinding.ActivityModelPreviewBinding
import com.homeautomation.threed.model.Room
import com.homeautomation.threed.renderer.DollhouseRenderer

class ModelPreviewActivity : AppCompatActivity() {
    private lateinit var binding: ActivityModelPreviewBinding
    private lateinit var rooms: List<Room>
    private var arFragment: ArFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityModelPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("UNCHECKED_CAST")
        rooms = (intent.getSerializableExtra("rooms") as? ArrayList<Room>)?.toList() ?: emptyList()

        if (rooms.isEmpty()) {
            Toast.makeText(this, "No rooms to display", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Initialize 3D view
        init3DView()

        binding.btnGenerateModel.setOnClickListener {
            generate3DModel()
        }
    }

    private fun init3DView() {
        // Using OpenGL SurfaceView for dollhouse view (simplified)
        val renderer = DollhouseRenderer(this, rooms)
        binding.surfaceView.setRenderer(renderer)
    }

    private fun generate3DModel() {
        Toast.makeText(this, 
            "Generating 3D model for ${rooms.size} rooms...", 
            Toast.LENGTH_LONG).show()

        // In real implementation, this would:
        // 1. Upload images to server
        // 2. Process photogrammetry
        // 3. Download 3D mesh
        // 4. Render in AR

        // For now, show placeholder
        binding.tvStatus.text = "Status: Processing ${rooms.size} rooms..."
    }
}
