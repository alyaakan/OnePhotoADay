package com.ctis487.onephoto

/*
 * DETAIL SCREEN for one day.
 * Where it comes from:
 * - GESTURE requirement: GestureDetectorCompat + SimpleOnGestureListener, as imported in the WEEK13 Retrofit
 *   lecture example (JSONParseFromJsonKeeprHost/MainActivity). onFling = swipe to the next/previous day,
 *   onDoubleTap = mark as favourite. dispatchTouchEvent sends every touch to the detector first.
 * - Delete confirmation dialog follows the AlertDialog pattern of the WEEK14 examples (MaterialAlertDialogBuilder
 *   is the Material version of AlertDialog.Builder).
 * - Small animations use View.animate() from the Android SDK.
 */
//w14
import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GestureDetectorCompat
import com.ctis487.onephoto.databinding.ActivityDetailBinding
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.Entry
import com.ctis487.onephoto.retrofit.Constants
import com.ctis487.onephoto.util.DateUtil
import com.ctis487.onephoto.util.ImageStorage
import com.ctis487.onephoto.util.Moods
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.squareup.picasso.Picasso
import java.io.File
import kotlin.math.abs

class DetailActivity : AppCompatActivity() {
    lateinit var binding: ActivityDetailBinding
    lateinit var photoDB: PhotoDB
    lateinit var gestureDetector: GestureDetectorCompat
    lateinit var currentDate: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        photoDB = PhotoDB.getInstance(this)
        currentDate = intent.getStringExtra(Constants.EXTRA_DATE) ?: DateUtil.today()

        binding.toolbar.setNavigationOnClickListener { finish() }

        // gesture swipe left/right = next/previous day, double tap = favourite
        gestureDetector = GestureDetectorCompat(this, PhotoGestureListener())

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddEntryActivity::class.java)
            intent.putExtra(Constants.EXTRA_DATE, currentDate)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            //material design hw requirement
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete) { _, _ ->
                    val entry = photoDB.entryDAO().getEntry(currentDate)
                    if (entry != null) {
                        ImageStorage.delete(entry.photoPath)
                        photoDB.entryDAO().delEntry(entry)
                    }
                    finish()
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        // düzenlemeden dönünce güncel bilgileri yükle ai
        val entry = photoDB.entryDAO().getEntry(currentDate)
        if (entry == null) finish() else showEntry(entry)
    }

    fun showEntry(entry: Entry) {
        currentDate = entry.date
        binding.toolbar.title = if (entry.date == DateUtil.today()) getString(R.string.today)
                                else DateUtil.pretty(entry.date).substringBefore(",")
        binding.tvDate.text = DateUtil.pretty(entry.date)
        binding.tvMood.text = Moods.label(entry.mood)
        binding.tvNote.text = if (entry.note.isEmpty()) getString(R.string.no_note) else entry.note
        binding.ivFavourite.visibility = if (entry.favourite) View.VISIBLE else View.GONE

        Picasso.get().load(File(entry.photoPath)).fit().centerCrop().into(binding.ivPhoto)
    }

    // gesture işlemi
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    fun goTo(entry: Entry?, fromRight: Boolean) {
        if (entry == null) {
            val message = if (fromRight) R.string.no_newer else R.string.no_older
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            return
        }
        showEntry(entry)
        // small slide animation
        val distance = if (fromRight) 200f else -200f
        binding.cardPhoto.translationX = distance
        binding.cardPhoto.alpha = 0f
        binding.cardPhoto.animate().translationX(0f).alpha(1f).setDuration(250).start()
    }

    fun toggleFavourite() {
        val entry = photoDB.entryDAO().getEntry(currentDate) ?: return
        entry.favourite = !entry.favourite
        photoDB.entryDAO().updateEntry(entry)
        showEntry(entry)

        // heart "pop" animation
        if (entry.favourite) {
            binding.ivHeartPop.visibility = View.VISIBLE
            binding.ivHeartPop.scaleX = 0.3f
            binding.ivHeartPop.scaleY = 0.3f
            binding.ivHeartPop.alpha = 1f
            binding.ivHeartPop.animate().scaleX(1.2f).scaleY(1.2f).alpha(0f)
                .setDuration(600)
                .withEndAction { binding.ivHeartPop.visibility = View.GONE }
                .start()
        }
    }

    inner class PhotoGestureListener : SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onDoubleTap(e: MotionEvent): Boolean {
            toggleFavourite()
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent,
                             velocityX: Float, velocityY: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (abs(dx) > abs(dy) && abs(dx) > 120 && abs(velocityX) > 200) {
                if (dx < 0) {
                    // swipe left -> next (newer) day
                    goTo(photoDB.entryDAO().getNext(currentDate), true)
                } else {
                    // swipe right -> previous (older) day
                    goTo(photoDB.entryDAO().getPrevious(currentDate), false)
                }
                return true
            }
            return false
        }
    }
}
