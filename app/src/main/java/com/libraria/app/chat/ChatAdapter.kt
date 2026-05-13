package com.libraria.app.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.libraria.app.data.model.ChatMessage
import com.libraria.app.databinding.ItemChatMeBinding
import com.libraria.app.databinding.ItemChatOtherBinding

class ChatAdapter(private val currentUserEmail: String) :
    ListAdapter<ChatMessage, ChatAdapter.MessageViewHolder>(DiffCallback) {

    companion object {
        private const val VIEW_TYPE_ME = 1
        private const val VIEW_TYPE_OTHER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).senderEmail == currentUserEmail) VIEW_TYPE_ME else VIEW_TYPE_OTHER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_ME) {
            MessageViewHolder.Me(ItemChatMeBinding.inflate(inflater, parent, false))
        } else {
            MessageViewHolder.Other(ItemChatOtherBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    sealed class MessageViewHolder(binding: ViewBinding) : RecyclerView.ViewHolder(binding.root) {
        abstract fun bind(message: ChatMessage)

        class Me(private val binding: ItemChatMeBinding) : MessageViewHolder(binding) {
            override fun bind(message: ChatMessage) {
                binding.tvMessage.text = message.message
            }
        }

        class Other(private val binding: ItemChatOtherBinding) : MessageViewHolder(binding) {
            override fun bind(message: ChatMessage) {
                binding.tvSender.text = message.senderName
                binding.tvMessage.text = message.message
            }
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
            oldItem == newItem
    }
}
