package com.homeautomation.threed

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.homeautomation.threed.databinding.ActivityRoomCaptureBinding
import com.homeautomation.threed.model.Room
import com.homeautomation.threed.utils.ImageCaptureManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class RoomCaptureActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoomCaptureBinding
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private lateinit var room: Room
    private var currentDirectionIndex = 0
    private var position: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoomCaptureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        room = intent.getSerializableExtra("room") as Room
        position = intent.getIntExtra("position", -1)

        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.tvRoomName.text = "Capture: ${room.name}"
        updateDirectionUI()

        binding.btnCapture.setOnClickListener {
            takePhoto()
        }

        binding.btnSkipDirection.setOnClickListener {
            nextDirection()
        }

        startCamera()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Toast.makeText(this, "Camera start failed: ${exc.message}", 
                    Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val photoDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val photoFile = File(
            photoDir,
            "${room.id}_${Room.DIRECTIONS[currentDirectionIndex]}_" +
            "${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Toast.makeText(baseContext, "Photo capture failed: ${exc.message}", 
                        Toast.LENGTH_SHORT).show()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val direction = Room.DIRECTIONS[currentDirectionIndex]
                    room.images[direction] = photoFile.absolutePath

                    Toast.makeText(baseContext, 
                        "$direction captured (${currentDirectionIndex + 1}/6)", 
                        Toast.LENGTH_SHORT).show()

                    nextDirection()
                }
            }
        )
    }

    private fun nextDirection() {
        currentDirectionIndex++
        if (currentDirectionIndex >= Room.DIRECTIONS.size) {
            // All directions captured
            finishCapture()
        } else {
            updateDirectionUI()
        }
    }

    private fun updateDirectionUI() {
        if (currentDirectionIndex < Room.DIRECTIONS.size) {
            val direction = Room.DIRECTIONS[currentDirectionIndex]
            binding.tvCurrentDirection.text = "Direction: ${direction.uppercase()}"
            binding.tvProgress.text = "${currentDirectionIndex + 1}/6"
            binding.progressCapture.progress = (currentDirectionIndex + 1) * 100 / 6

            // Update visual guide based on direction
            binding.ivDirectionGuide.setImageResource(
                when (direction) {
                    Room.FRONT -> R.drawable.ic_arrow_forward
                    Room.BACK -> R.drawable.ic_arrow_back
                    Room.LEFT -> R.drawable.ic_arrow_left
                    Room.RIGHT -> R.drawable.ic_arrow_right
                    Room.TOP -> R.drawable.ic_arrow_up
                    Room.BOTTOM -> R.drawable.ic_arrow_down
                    else -> R.drawable.ic_arrow_forward
                }
            )
        }
    }

    private fun finishCapture() {
        room.isProcessed = true
        val resultIntent = Intent()
        resultIntent.putExtra("room", room)
        resultIntent.putExtra("position", position)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
