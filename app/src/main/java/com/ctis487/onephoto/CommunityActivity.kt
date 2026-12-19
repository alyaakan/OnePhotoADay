package com.ctis487.onephoto

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.ctis487.onephoto.adapter.PostRecyclerViewAdapter
import com.ctis487.onephoto.databinding.ActivityCommunityBinding
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.Post
import com.ctis487.onephoto.retrofit.DataDownloader
import java.util.Calendar

// Replaces the "friends" feature: a read-only inspiration feed that comes from our JSON
class CommunityActivity : AppCompatActivity() {
    lateinit var binding: ActivityCommunityBinding
    lateinit var photoDB: PhotoDB
    lateinit var adapter: PostRecyclerViewAdapter
    val postList = ArrayList<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommunityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        photoDB = PhotoDB.getInstance(this)

        adapter = PostRecyclerViewAdapter(this, postList)
        // 2 columns on phones, 3 on tablets (values-sw600dp/integers.xml)
        val columns = resources.getInteger(R.integer.post_columns)
        binding.recycler.layoutManager = GridLayoutManager(this, columns)
        binding.recycler.adapter = adapter

        showPrompt()

        photoDB.postDAO().getAll().observe(this) { posts ->
            postList.clear()
            postList.addAll(posts)
            binding.layoutEmpty.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
            adapter.notifyDataSetChanged()
        }
    }

    fun showPrompt() {
        val prompts = photoDB.promptDAO().getAllList()
        if (prompts.isEmpty()) {
            binding.cardPrompt.visibility = View.GONE
        } else {
            binding.cardPrompt.visibility = View.VISIBLE
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            binding.tvPrompt.text = prompts[dayOfYear % prompts.size].text
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_community, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_refresh) {
            DataDownloader.download(this) { ok ->
                val message = if (ok) R.string.download_ok else R.string.download_failed
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                showPrompt()
            }
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
