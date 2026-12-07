package com.homeautomation.threed.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.homeautomation.threed.databinding.ItemRoomBinding
import com.homeautomation.threed.model.Room

class RoomAdapter(
    private val rooms: List<Room>,
    private val onCaptureClick: (Room, Int) -> Unit
) : RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    inner class RoomViewHolder(val binding: ItemRoomBinding) : 
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = rooms[position]
        holder.binding.tvRoomName.text = room.name
        holder.binding.tvRoomSize.text = 
            "${room.width}m x ${room.length}m x ${room.height}m"
        holder.binding.tvImageCount.text = 
            "Images: ${room.images.size}/6"

        holder.binding.btnCaptureImages.setOnClickListener {
            onCaptureClick(room, position)
        }
    }

    override fun getItemCount() = rooms.size
}
