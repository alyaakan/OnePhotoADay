package com.ctis487.onephoto.adapter

/*
 * CALENDAR ADAPTER - "RecyclerView with two layouts" requirement.
 * Where it comes from:
 * - Adapter structure (context + ArrayList, inner ViewHolder holding the item's Binding, onCreateViewHolder /
 *   onBindViewHolder / getItemCount) is the same as CustomerRecyclerViewAdapter in the WEEK14 RoomRetrofitOrders lecture example.
 * - Two layouts: getItemViewType() returns TYPE_PHOTO or TYPE_EMPTY, and onCreateViewHolder inflates
 *   item_day_photo.xml or item_day_empty.xml. This multi-view-type technique is from the Android RecyclerView docs.
 * - Picasso loads the photo file into the ImageView (Picasso is used in the WEEK14 Orders example).
 */

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.onephoto.AddEntryActivity
import com.ctis487.onephoto.DetailActivity
import com.ctis487.onephoto.R
import com.ctis487.onephoto.databinding.ItemDayEmptyBinding
import com.ctis487.onephoto.databinding.ItemDayPhotoBinding
import com.ctis487.onephoto.model.CalendarDay
import com.ctis487.onephoto.retrofit.Constants
import com.ctis487.onephoto.util.Moods
import com.squareup.picasso.Picasso
import java.io.File
//customerrecycleradapter w14 retrofitorders
class DayRecyclerViewAdapter(
    val context: Context,
    val arr: ArrayList<CalendarDay>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    //recycler view from 2 diff layouts project requirement
    // 1 -> item_day_photo.xml  , 2. item_day_empty.xml
    companion object {
        const val TYPE_PHOTO = 1
        const val TYPE_EMPTY = 2
    }

    inner class PhotoHolder(val bindingItem: ItemDayPhotoBinding)
        : RecyclerView.ViewHolder(bindingItem.root)

    inner class EmptyHolder(val bindingItem: ItemDayEmptyBinding)
        : RecyclerView.ViewHolder(bindingItem.root)

    override fun getItemViewType(position: Int): Int {
        return if (arr[position].entry != null) TYPE_PHOTO else TYPE_EMPTY
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)
        return if (viewType == TYPE_PHOTO) {
            PhotoHolder(ItemDayPhotoBinding.inflate(inflater, viewGroup, false))
        } else {
            EmptyHolder(ItemDayEmptyBinding.inflate(inflater, viewGroup, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val selected = arr[position]

        if (holder is PhotoHolder) {
            val entry = selected.entry!!
            holder.bindingItem.tvDay.text = selected.dayNumber.toString()
            holder.bindingItem.tvMood.text = Moods.emoji(entry.mood)
            holder.bindingItem.tvFav.visibility = if (entry.favourite) View.VISIBLE else View.GONE
            //picasso w14 orderrecyclerviewadapter not url from phone retrofitorders
            Picasso.get().load(File(entry.photoPath))
                .fit().centerCrop()
                .placeholder(R.color.cell_empty)
                .into(holder.bindingItem.ivPhoto)

            holder.bindingItem.root.setOnClickListener {
                val intent = Intent(context, DetailActivity::class.java)
                intent.putExtra(Constants.EXTRA_DATE, selected.date)
                context.startActivity(intent)
            }
        } else if (holder is EmptyHolder) {
            val card = holder.bindingItem.root

            // padding cell before the 1st day of the month
            if (selected.date == "") {
                card.visibility = View.INVISIBLE
                card.setOnClickListener(null)
                return
            }
            card.visibility = View.VISIBLE
            holder.bindingItem.tvDay.text = selected.dayNumber.toString()
            holder.bindingItem.tvPlus.visibility = if (selected.isToday) View.VISIBLE else View.GONE
            //ai visual diff
            card.strokeWidth = if (selected.isToday)
                context.resources.getDimensionPixelSize(R.dimen.today_stroke) else 0
            card.alpha = if (selected.isFuture) 0.35f else 1f

            card.setOnClickListener {
                if (selected.isFuture) {
                    Toast.makeText(context, R.string.future_day, Toast.LENGTH_SHORT).show()
                } else {
                    val intent = Intent(context, AddEntryActivity::class.java)
                    intent.putExtra(Constants.EXTRA_DATE, selected.date)
                    context.startActivity(intent)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arr.size
    }
}
