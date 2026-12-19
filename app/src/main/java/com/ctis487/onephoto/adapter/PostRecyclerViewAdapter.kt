package com.ctis487.onephoto.adapter

/*
 * COMMUNITY POSTS ADAPTER.
 * Where it comes from: same structure as ProductRecyclerViewAdapter in the WEEK14 RoomRetrofitOrders lecture example,
 * including Picasso.get().load(url).error(...).into(imageView) for the image from the internet.
 */

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.onephoto.R
import com.ctis487.onephoto.databinding.ItemPostBinding
import com.ctis487.onephoto.model.Post
import com.ctis487.onephoto.util.Moods
import com.squareup.picasso.Picasso

class PostRecyclerViewAdapter(
    val context: Context,
    val arr: ArrayList<Post>
) : RecyclerView.Adapter<PostRecyclerViewAdapter.RecyclerViewItemHolder>() {

    inner class RecyclerViewItemHolder(val bindingItem: ItemPostBinding)
        : RecyclerView.ViewHolder(bindingItem.root)

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerViewItemHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(context),
            viewGroup,
            false
        )
        return RecyclerViewItemHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerViewItemHolder, position: Int) {
        val selected = arr[position]
        holder.bindingItem.tvAuthor.text = selected.author
        holder.bindingItem.tvCaption.text = selected.caption
        holder.bindingItem.tvMood.text = Moods.emoji(selected.mood)

        Picasso.get().load(selected.imageUrl)
            .fit().centerCrop()
            .placeholder(R.color.cell_empty)
            .error(R.drawable.ic_image)
            .into(holder.bindingItem.ivPhoto)
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}
