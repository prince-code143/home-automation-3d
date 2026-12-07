package com.homeautomation.threed

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.homeautomation.threed.adapter.RoomAdapter
import com.homeautomation.threed.databinding.ActivityFloorPlanBinding
import com.homeautomation.threed.model.Room
import com.homeautomation.threed.utils.FloorPlanProcessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FloorPlanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFloorPlanBinding
    private lateinit var roomAdapter: RoomAdapter
    private val rooms = mutableListOf<Room>()
    private var floorPlanPath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFloorPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.btnUploadFloorPlan.setOnClickListener {
            selectImageFromGallery()
        }

        binding.btnAddRoomManual.setOnClickListener {
            addManualRoom()
        }

        binding.btnGenerate3D.setOnClickListener {
            if (rooms.isNotEmpty()) {
                val intent = Intent(this, ModelPreviewActivity::class.java)
                intent.putExtra("rooms", ArrayList(rooms))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please add at least one room", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        roomAdapter = RoomAdapter(rooms) { room, position ->
            // Open room capture activity
            val intent = Intent(this, RoomCaptureActivity::class.java)
            intent.putExtra("room", room)
            intent.putExtra("position", position)
            startActivityForResult(intent, CAPTURE_ROOM_REQUEST)
        }
        binding.rvRooms.layoutManager = LinearLayoutManager(this)
        binding.rvRooms.adapter = roomAdapter
    }

    private fun selectImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    private fun addManualRoom() {
        val dialog = RoomInputDialog.newInstance { room ->
            rooms.add(room)
            roomAdapter.notifyItemInserted(rooms.size - 1)
        }
        dialog.show(supportFragmentManager, "RoomInputDialog")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            PICK_IMAGE_REQUEST -> {
                if (resultCode == Activity.RESULT_OK && data != null) {
                    val selectedImage: Uri? = data.data
                    selectedImage?.let { uri ->
                        processFloorPlan(uri)
                    }
                }
            }
            CAPTURE_ROOM_REQUEST -> {
                if (resultCode == Activity.RESULT_OK && data != null) {
                    val position = data.getIntExtra("position", -1)
                    val updatedRoom = data.getSerializableExtra("room") as? Room
                    if (position >= 0 && updatedRoom != null) {
                        rooms[position] = updatedRoom
                        roomAdapter.notifyItemChanged(position)
                    }
                }
            }
        }
    }

    private fun processFloorPlan(uri: Uri) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)

                // Process floor plan to detect rooms
                val processor = FloorPlanProcessor()
                val detectedRooms = processor.detectRooms(bitmap)

                withContext(Dispatchers.Main) {
                    rooms.clear()
                    rooms.addAll(detectedRooms)
                    roomAdapter.notifyDataSetChanged()
                    binding.ivFloorPlanPreview.setImageBitmap(bitmap)
                    Toast.makeText(this@FloorPlanActivity, 
                        "Detected ${detectedRooms.size} rooms", 
                        Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@FloorPlanActivity, 
                        "Error processing floor plan: ${e.message}", 
                        Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
        private const val CAPTURE_ROOM_REQUEST = 2
    }
}
