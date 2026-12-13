package com.treasure.xuper.ui.chat

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.treasure.xuper.R

class ChatAdapter : RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    private val items = mutableListOf<ChatUiMessage>()

    fun submitList(newItems: List<ChatUiMessage>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)

        fun bind(message: ChatUiMessage) {
            tvMessage.text = message.text
            val isUser = message.role == ChatUiMessage.Role.USER
            tvMessage.setBackgroundResource(
                if (isUser) R.drawable.bg_user_bubble else R.drawable.bg_assistant_bubble
            )
            tvMessage.setTextColor(
                itemView.context.getColor(
                    if (isUser) R.color.white else R.color.black
                )
            )
            val layoutParams = tvMessage.layoutParams as FrameLayout.LayoutParams
            layoutParams.gravity = if (isUser) Gravity.END else Gravity.START
            tvMessage.layoutParams = layoutParams
        }
    }
}
