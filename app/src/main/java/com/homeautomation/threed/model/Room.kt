package com.homeautomation.threed.model

import android.graphics.Bitmap
import java.io.Serializable

data class Room(
    var id: String = "",
    var name: String = "",
    var width: Float = 0f, // meters
    var height: Float = 0f, // meters
    var length: Float = 0f, // meters
    var x: Float = 0f, // position in floor plan
    var y: Float = 0f,
    var images: MutableMap<String, String> = mutableMapOf(), // direction -> path
    var isProcessed: Boolean = false
) : Serializable {
    companion object {
        const val FRONT = "front"
        const val BACK = "back"
        const val LEFT = "left"
        const val RIGHT = "right"
        const val TOP = "top"
        const val BOTTOM = "bottom"

        val DIRECTIONS = listOf(FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM)
    }
}
