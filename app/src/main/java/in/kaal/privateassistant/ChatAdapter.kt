package `in`.kaal.privateassistant

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val list: List<ChatMsg>) : RecyclerView.Adapter<ChatAdapter.Holder>() {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val msgText: TextView = v.findViewById(R.id.msgText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = list[position]
        holder.msgText.text = item.text
        if (item.isUser) {
            holder.msgText.setBackgroundResource(R.drawable.bg_user)
        } else {
            holder.msgText.setBackgroundResource(R.drawable.bg_kaal)
        }
    }

    override fun getItemCount(): Int = list.size
}
