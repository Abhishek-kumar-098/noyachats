package com.example.noyachats.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.noyachats.data.models.Room
import com.example.noyachats.databinding.ItemRoomBinding
import java.text.SimpleDateFormat
import java.util.*

class RoomsAdapter(
    private val currentUserId: String,
    private val onClick: (Room) -> Unit
) : ListAdapter<Room, RoomsAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemRoomBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(room: Room) {
            val other = room.members.firstOrNull { it.id != currentUserId }
            val displayName = if (room.type == "direct")
                other?.username ?: "Unknown" else room.name

            binding.tvName.text        = displayName
            binding.tvLastMessage.text = room.lastMessage?.content ?: "Start a conversation ✨"

            // Online indicator
            if (room.type == "direct" && other?.isOnline == true)
                binding.onlineIndicator.visibility = View.VISIBLE

            // Avatar
            val avatarUrl = if (room.type == "direct") other?.avatar else room.avatar
            if (!avatarUrl.isNullOrEmpty()) {
                Glide.with(binding.root)
                    .load(avatarUrl)
                    .circleCrop()
                    .into(binding.ivAvatar)
            }

            // Time
            room.lastMessage?.timestamp?.let {
                binding.tvTime.text = formatTime(it)
            }

            binding.root.setOnClickListener { onClick(room) }
        }

        private fun formatTime(ts: String): String {
            return try {
                val sdf  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val date = sdf.parse(ts) ?: return ""
                val diff = Date().time - date.time
                when {
                    diff < 60_000     -> "now"
                    diff < 3_600_000  -> "${diff / 60_000}m"
                    diff < 86_400_000 -> "${diff / 3_600_000}h"
                    else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
                }
            } catch (e: Exception) { "" }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Room>() {
        override fun areItemsTheSame(o: Room, n: Room) = o.id == n.id
        override fun areContentsTheSame(o: Room, n: Room) = o == n
    }
}
