package com.example.noyachats.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.noyachats.data.models.User
import com.example.noyachats.databinding.ItemUserSearchBinding

class UserSearchAdapter(
    private val onClick: (User) -> Unit
) : ListAdapter<User, UserSearchAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val b: ItemUserSearchBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(user: User) {
            b.tvUsername.text = user.username
            b.tvStatus.text   = user.status.ifEmpty { "Hey there! I am using Nova Chat 🌟" }

            b.onlineIndicator.visibility =
                if (user.isOnline) View.VISIBLE else View.INVISIBLE

            if (user.avatar.isNotEmpty()) {
                Glide.with(b.root).load(user.avatar).circleCrop().into(b.ivAvatar)
            }

            b.root.setOnClickListener { onClick(user) }
            b.btnChat.setOnClickListener { onClick(user) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemUserSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(o: User, n: User) = o.id == n.id
        override fun areContentsTheSame(o: User, n: User) = o == n
    }
}
