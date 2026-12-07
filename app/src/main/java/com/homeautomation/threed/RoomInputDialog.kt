package com.homeautomation.threed

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.homeautomation.threed.databinding.DialogRoomInputBinding
import com.homeautomation.threed.model.Room
import java.util.UUID

class RoomInputDialog : DialogFragment() {
    private var _binding: DialogRoomInputBinding? = null
    private val binding get() = _binding!!
    private var listener: ((Room) -> Unit)? = null

    fun setListener(listener: (Room) -> Unit) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogRoomInputBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAddRoom.setOnClickListener {
            val name = binding.etRoomName.text.toString()
            val width = binding.etWidth.text.toString().toFloatOrNull() ?: 0f
            val length = binding.etLength.text.toString().toFloatOrNull() ?: 0f
            val height = binding.etHeight.text.toString().toFloatOrNull() ?: 2.4f

            if (name.isNotEmpty() && width > 0 && length > 0) {
                val room = Room(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    width = width,
                    length = length,
                    height = height
                )
                listener?.invoke(room)
                dismiss()
            } else {
                Toast.makeText(context, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(listener: (Room) -> Unit): RoomInputDialog {
            val dialog = RoomInputDialog()
            dialog.setListener(listener)
            return dialog
        }
    }
}
