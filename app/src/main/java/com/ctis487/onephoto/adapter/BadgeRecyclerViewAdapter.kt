package com.ctis487.onephoto.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.onephoto.R
import com.ctis487.onephoto.databinding.ItemBadgeBinding
import com.ctis487.onephoto.model.Badge

class BadgeRecyclerViewAdapter(
    val context: Context,
    val arr: ArrayList<Badge>,
    var bestStreak: Int
) : RecyclerView.Adapter<BadgeRecyclerViewAdapter.RecyclerViewItemHolder>() {

    inner class RecyclerViewItemHolder(val bindingItem: ItemBadgeBinding)
        : RecyclerView.ViewHolder(bindingItem.root)

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerViewItemHolder {
        val binding = ItemBadgeBinding.inflate(
            LayoutInflater.from(context),
            viewGroup,
            false
        )
        return RecyclerViewItemHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerViewItemHolder, position: Int) {
        val selected = arr[position]
        val earned = bestStreak >= selected.targetStreak
        val progress = minOf(bestStreak, selected.targetStreak)

        holder.bindingItem.tvIcon.text = selected.icon
        holder.bindingItem.tvTitle.text = selected.title
        holder.bindingItem.tvDescription.text = selected.description
        holder.bindingItem.progress.max = selected.targetStreak
        holder.bindingItem.progress.progress = progress
        holder.bindingItem.tvProgress.text =
            context.getString(R.string.badge_progress, progress, selected.targetStreak)

        holder.bindingItem.chipEarned.visibility = if (earned) View.VISIBLE else View.GONE
        holder.bindingItem.tvIcon.alpha = if (earned) 1f else 0.35f
        holder.bindingItem.root.strokeWidth = if (earned)
            context.resources.getDimensionPixelSize(R.dimen.today_stroke) else 0
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}
