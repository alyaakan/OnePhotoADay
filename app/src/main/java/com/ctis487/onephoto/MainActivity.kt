package com.ctis487.onephoto

/*
 * MAIN SCREEN: streak card + calendar of the month.
 * Where it comes from:
 * - Structure (View Binding, PhotoDB.getInstance, adapter + ArrayList, LiveData .observe -> notifyDataSetChanged)
 *   follows MainActivity in the WEEK14 RoomRetrofitOrders lecture example.
 * - GridLayoutManager(this, 7) is the same idea as GridLayoutManager(this, 2) in ThirdActivity of that example.
 * - Options menu (onCreateOptionsMenu / onOptionsItemSelected): standard Android menu code.
 * - Notification permission request (Android 13+): Android developer docs "Request runtime permissions",
 *   needed so the Worker's reminder notification can be shown.
 * Requirements covered here: RecyclerView (calendar), Material views (toolbar, card, extended FAB),
 * external library (Lottie flame), Worker (scheduled from here), View Binding.
 */

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.ctis487.onephoto.adapter.DayRecyclerViewAdapter
import com.ctis487.onephoto.databinding.ActivityMainBinding
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.CalendarDay
import com.ctis487.onephoto.model.Entry
import com.ctis487.onephoto.retrofit.Constants
import com.ctis487.onephoto.retrofit.DataDownloader
import com.ctis487.onephoto.util.DateUtil
import com.ctis487.onephoto.util.NotificationHelper
import com.ctis487.onephoto.util.StreakHelper
import com.ctis487.onephoto.worker.ReminderScheduler
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var photoDB: PhotoDB
    lateinit var adapter: DayRecyclerViewAdapter
    val dayList = ArrayList<CalendarDay>()
    var entryMap = HashMap<String, Entry>()

    // first day of the month that is shown
    val shownMonth: Calendar = Calendar.getInstance()

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        photoDB = PhotoDB.getInstance(this)
        shownMonth.set(Calendar.DAY_OF_MONTH, 1)

        adapter = DayRecyclerViewAdapter(this, dayList)
        binding.recycler.layoutManager = GridLayoutManager(this, 7)
        binding.recycler.adapter = adapter

        binding.btnPrevMonth.setOnClickListener {
            shownMonth.add(Calendar.MONTH, -1)
            buildMonth()
        }
        binding.btnNextMonth.setOnClickListener {
            shownMonth.add(Calendar.MONTH, 1)
            buildMonth()
        }

        binding.fabAdd.setOnClickListener {
            val today = DateUtil.today()
            val target = if (entryMap.containsKey(today)) DetailActivity::class.java
                         else AddEntryActivity::class.java
            val intent = Intent(this, target)
            intent.putExtra(Constants.EXTRA_DATE, today)
            startActivity(intent)
        }

        // Room -> UI (LiveData refreshes the calendar every time an entry changes)
        photoDB.entryDAO().getAll().observe(this) { entries ->
            entryMap.clear()
            for (entry in entries) entryMap[entry.date] = entry
            buildMonth()
            updateStreak()
        }

        // First launch: download the community posts from jsonkeeper
        if (photoDB.postDAO().getCount() == 0) {
            DataDownloader.download(this) { }
        }

        askNotificationPermission()
        NotificationHelper.createChannel(this)
        ReminderScheduler.schedule(this)
    }

    // Fills dayList with the cells of shownMonth (week starts on Monday)
    fun buildMonth() {
        val today = DateUtil.today()
        val cal = shownMonth.clone() as Calendar
        dayList.clear()

        // Calendar.SUNDAY = 1 ... SATURDAY = 7  ->  Monday = 0 ... Sunday = 6
        val offset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        for (i in 0 until offset) {
            dayList.add(CalendarDay("", 0, null, false, false))
        }

        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val key = DateUtil.toKey(cal)
            dayList.add(CalendarDay(key, day, entryMap[key], key == today, key > today))
        }

        binding.tvMonth.text = DateUtil.monthTitle(shownMonth)

        // do not allow going to future months
        val now = Calendar.getInstance()
        binding.btnNextMonth.isEnabled =
            shownMonth.get(Calendar.YEAR) * 12 + shownMonth.get(Calendar.MONTH) <
            now.get(Calendar.YEAR) * 12 + now.get(Calendar.MONTH)

        binding.tvStatus.text = if (entryMap.isEmpty()) getString(R.string.no_photos)
                                else getString(R.string.photo_count, entryMap.size)
        adapter.notifyDataSetChanged()
    }

    fun updateStreak() {
        val dates = entryMap.keys.sorted()
        val current = StreakHelper.currentStreak(dates, DateUtil.today())
        val best = StreakHelper.bestStreak(dates)

        binding.tvStreak.text = resources.getQuantityString(R.plurals.days, current, current)
        binding.tvBest.text = getString(R.string.best_streak, best)

        // Lottie flame: animate only while there is an active streak
        if (current > 0) {
            binding.lottieFlame.alpha = 1f
            binding.lottieFlame.playAnimation()
        } else {
            binding.lottieFlame.pauseAnimation()
            binding.lottieFlame.progress = 0f
            binding.lottieFlame.alpha = 0.3f
        }

        binding.fabAdd.text = if (entryMap.containsKey(DateUtil.today()))
            getString(R.string.view_today) else getString(R.string.add_today)
    }

    fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onResume() {
        super.onResume()
        // the day may have changed while the app was in the background
        buildMonth()
        updateStreak()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_community -> startActivity(Intent(this, CommunityActivity::class.java))
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }
}
