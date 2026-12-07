package com.homeautomation.threed.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.homeautomation.threed.model.Room
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import kotlin.math.abs

class FloorPlanProcessor {

    init {
        System.loadLibrary("opencv_java4")
    }

    fun detectRooms(bitmap: Bitmap): List<Room> {
        // Convert bitmap to OpenCV Mat
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)

        // Convert to grayscale
        val gray = Mat()
        Imgproc.cvtColor(mat, gray, Imgproc.COLOR_RGB2GRAY)

        // Threshold to find walls
        val binary = Mat()
        Imgproc.threshold(gray, binary, 100.0, 255.0, Imgproc.THRESH_BINARY_INV)

        // Find contours
        val contours = ArrayList<MatOfPoint>()
        val hierarchy = Mat()
        Imgproc.findContours(binary, contours, hierarchy, 
            Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        val rooms = mutableListOf<Room>()
        var roomId = 1

        for (contour in contours) {
            val area = Imgproc.contourArea(contour)
            if (area > 1000) { // Filter small contours
                val rect = Imgproc.boundingRect(contour)

                // Estimate real-world dimensions (assuming 10px = 1m)
                val widthMeters = rect.width / 10f
                val heightMeters = rect.height / 10f

                rooms.add(Room(
                    id = "room_$roomId",
                    name = "Room $roomId",
                    width = widthMeters,
                    length = heightMeters,
                    height = 2.4f, // Standard ceiling height
                    x = rect.x.toFloat(),
                    y = rect.y.toFloat()
                ))
                roomId++
            }
        }

        // Cleanup
        mat.release()
        gray.release()
        binary.release()

        return rooms
    }
}
