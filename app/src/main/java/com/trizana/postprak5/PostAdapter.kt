package com.trizana.postprak5

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView
import com.bumptech.glide.Glide

class PostAdapter(
    private val posts: MutableList<PostModel>,
    private val onMenuClick: (PostModel, Int, action: String) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProfile: CircleImageView = itemView.findViewById(R.id.iv_profile_pic)
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        val ivPostImage: ImageView = itemView.findViewById(R.id.iv_post_image)
        val tvCaption: TextView = itemView.findViewById(R.id.tv_caption)
        val ivMoreOptions: ImageView = itemView.findViewById(R.id.iv_more_options)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun getItemCount(): Int = posts.size

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.tvUsername.text = post.username
        holder.tvCaption.text = post.caption

        if (!post.imagePath.isNullOrEmpty()) {
            Glide.with(holder.ivPostImage.context)
                .load(post.imagePath)
                .into(holder.ivPostImage)
            holder.ivPostImage.visibility = View.VISIBLE
        } else {
            holder.ivPostImage.setImageResource(R.drawable.ic_default_profile)
            holder.ivPostImage.visibility = View.VISIBLE
        }

        holder.ivProfile.setImageResource(R.drawable.ic_default_profile)

        holder.ivMoreOptions.setOnClickListener {
            showPostOptionsMenu(holder.ivMoreOptions, post, position)
        }
    }

    private fun showPostOptionsMenu(view: View, post: PostModel, position: Int) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.post_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    onMenuClick(post, position, "EDIT")
                    true
                }
                R.id.action_delete -> {
                    onMenuClick(post, position, "DELETE")
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    fun updatePosts(newPosts: List<PostModel>) {
        posts.clear()
        posts.addAll(newPosts)
        notifyDataSetChanged()
    }
}