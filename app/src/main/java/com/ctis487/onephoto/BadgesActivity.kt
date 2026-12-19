package com.ctis487.onephoto

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ctis487.onephoto.adapter.BadgeRecyclerViewAdapter
import com.ctis487.onephoto.databinding.ActivityBadgesBinding
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.Badge
import com.ctis487.onephoto.retrofit.DataDownloader
import com.ctis487.onephoto.util.StreakHelper

class BadgesActivity : AppCompatActivity() {
    lateinit var binding: ActivityBadgesBinding
    lateinit var photoDB: PhotoDB
    lateinit var adapter: BadgeRecyclerViewAdapter
    val badgeList = ArrayList<Badge>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBadgesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        photoDB = PhotoDB.getInstance(this)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val best = StreakHelper.bestStreak(photoDB.entryDAO().getAllDates())
        binding.tvBest.text = resources.getQuantityString(R.plurals.days, best, best)

        adapter = BadgeRecyclerViewAdapter(this, badgeList, best)
        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.btnDownload.setOnClickListener {
            binding.btnDownload.isEnabled = false
            DataDownloader.download(this) { ok ->
                binding.btnDownload.isEnabled = true
                val message = if (ok) R.string.download_ok else R.string.download_failed
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }

        photoDB.badgeDAO().getAll().observe(this) { badges ->
            badgeList.clear()
            badgeList.addAll(badges)
            val earned = badges.count { best >= it.targetStreak }
            binding.tvStatus.text = getString(R.string.badges_earned, earned, badges.size)
            binding.layoutEmpty.visibility = if (badges.isEmpty()) View.VISIBLE else View.GONE
            adapter.notifyDataSetChanged()
        }
    }
}
