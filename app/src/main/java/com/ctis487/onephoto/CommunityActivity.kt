package com.ctis487.onephoto

/*
 * COMMUNITY SCREEN (replaces the "friends" feature of the proposal).
 * Where it comes from:
 * - Same flow as ThirdActivity in the WEEK14 RoomRetrofitOrders lecture example: download with Retrofit -> save in Room -> LiveData shows it in a
 *   RecyclerView with GridLayoutManager.
 * - Number of columns comes from res/values/integers.xml (2) and res/values-sw600dp/integers.xml (3 on tablets).
 * Requirements covered here: Retrofit JSON, Room, RecyclerView (grid layout).
 */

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
//w14 retrofitorder thirdactivity
// retrofit ile jsondan görüntüle
class CommunityActivity : AppCompatActivity() {
    lateinit var binding: ActivityCommunityBinding
    lateinit var photoDB: PhotoDB
    lateinit var adapter: PostRecyclerViewAdapter
    val postList = ArrayList<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommunityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //toolbar ai
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        photoDB = PhotoDB.getInstance(this)

        adapter = PostRecyclerViewAdapter(this, postList)

        val columns = resources.getInteger(R.integer.post_columns)
        binding.recycler.layoutManager = GridLayoutManager(this, columns)
        binding.recycler.adapter = adapter

        photoDB.postDAO().getAll().observe(this) { posts ->
            postList.clear()
            postList.addAll(posts)
            binding.layoutEmpty.visibility = if (posts.isEmpty()) View.VISIBLE else View.GONE
            adapter.notifyDataSetChanged()
        }
    }
//menü oluşturma ai
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_community, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_refresh) {
            //ai enqueue yerine birden fazla activityde kullanmak için
            DataDownloader.download(this) { ok ->
                val message = if (ok) R.string.download_ok else R.string.download_failed
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
