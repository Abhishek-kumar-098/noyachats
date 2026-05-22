package com.example.noyachats.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.noyachats.data.models.Message
import com.example.noyachats.databinding.ItemMessageReceivedBinding
import com.example.noyachats.databinding.ItemMessageSentBinding
import java.text.SimpleDateFormat
import java.util.*

class MessagesAdapter(
    private val currentUserId: String
) : ListAdapter<Message, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val SENT     = 1
        private const val RECEIVED = 2
    }

    override fun getItemViewType(position: Int) =
        if (getItem(position).senderId.id == currentUserId) SENT else RECEIVED

    inner class SentViewHolder(private val b: ItemMessageSentBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(msg: Message) {
            b.tvMessage.text = msg.content
            b.tvTime.text    = formatTime(msg.timestamp)
        }
    }

    inner class ReceivedViewHolder(private val b: ItemMessageReceivedBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(msg: Message) {
            b.tvMessage.text    = msg.content
            b.tvTime.text       = formatTime(msg.timestamp)
            b.tvSenderName.text = msg.senderId.username
            if (msg.senderId.avatar.isNotEmpty()) {
                Glide.with(b.root)
                    .load(msg.senderId.avatar)
                    .circleCrop()
                    .into(b.ivSenderAvatar)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == SENT)
            SentViewHolder(ItemMessageSentBinding.inflate(inf, parent, false))
        else
            ReceivedViewHolder(ItemMessageReceivedBinding.inflate(inf, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is SentViewHolder     -> holder.bind(getItem(position))
            is ReceivedViewHolder -> holder.bind(getItem(position))
        }
    }

    private fun formatTime(ts: String): String {
        return try {
            val sdf  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(ts) ?: return ""
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        } catch (e: Exception) { "" }
    }

    class DiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(o: Message, n: Message) = o.id == n.id
        override fun areContentsTheSame(o: Message, n: Message) = o == n
    }
}
