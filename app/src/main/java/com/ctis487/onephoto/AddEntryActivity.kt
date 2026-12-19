package com.ctis487.onephoto

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.ctis487.onephoto.databinding.ActivityAddEntryBinding
import com.ctis487.onephoto.databinding.DialogBadgeBinding
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.model.Badge
import com.ctis487.onephoto.model.Entry
import com.ctis487.onephoto.retrofit.Constants
import com.ctis487.onephoto.util.DateUtil
import com.ctis487.onephoto.util.ImageStorage
import com.ctis487.onephoto.util.SoundPlayer
import com.ctis487.onephoto.util.StreakHelper
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso
import java.io.File
import java.util.Calendar

class AddEntryActivity : AppCompatActivity() {
    lateinit var binding: ActivityAddEntryBinding
    lateinit var photoDB: PhotoDB
    lateinit var date: String
    var existing: Entry? = null

    // photo chosen but not saved yet
    var pendingUri: Uri? = null
    // where the camera app writes the full-size photo
    var cameraUri: Uri? = null

    lateinit var moodChips: List<Chip>

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && cameraUri != null) {
                pendingUri = cameraUri
                showPreview()
            }
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                pendingUri = uri
                showPreview()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        photoDB = PhotoDB.getInstance(this)
        date = intent.getStringExtra(Constants.EXTRA_DATE) ?: DateUtil.today()
        existing = photoDB.entryDAO().getEntry(date)

        // the camera app can make Android recreate this activity, so keep the chosen photo
        if (savedInstanceState != null) {
            savedInstanceState.getString("pendingUri")?.let { pendingUri = Uri.parse(it) }
            savedInstanceState.getString("cameraUri")?.let { cameraUri = Uri.parse(it) }
        }

        binding.toolbar.title = if (date == DateUtil.today()) getString(R.string.todays_photo)
                                else getString(R.string.add_photo)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.tvDate.text = DateUtil.pretty(date)

        moodChips = listOf(binding.chipHappy, binding.chipCalm, binding.chipExcited,
                           binding.chipTired, binding.chipSad)

        showPrompt()

        // editing an existing day
        existing?.let { entry ->
            binding.etNote.setText(entry.note)
            for (chip in moodChips) chip.isChecked = chip.tag == entry.mood
            binding.btnSave.text = getString(R.string.save_changes)
        }
        showPreview()

        binding.btnCamera.setOnClickListener { openCamera() }
        binding.btnGallery.setOnClickListener { pickImage.launch("image/*") }
        binding.btnSave.setOnClickListener { saveEntry() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        pendingUri?.let { outState.putString("pendingUri", it.toString()) }
        cameraUri?.let { outState.putString("cameraUri", it.toString()) }
    }

    // Photo idea of the day from the JSON (changes every day)
    fun showPrompt() {
        val prompts = photoDB.promptDAO().getAllList()
        if (prompts.isEmpty()) {
            binding.cardPrompt.visibility = View.GONE
        } else {
            val dayOfYear = DateUtil.toCalendar(date).get(Calendar.DAY_OF_YEAR)
            binding.tvPrompt.text = prompts[dayOfYear % prompts.size].text
        }
    }

    fun showPreview() {
        val path = existing?.photoPath ?: ""
        when {
            pendingUri != null -> Picasso.get().load(pendingUri).fit().centerCrop().into(binding.ivPreview)
            path.isNotEmpty() -> Picasso.get().load(File(path)).fit().centerCrop().into(binding.ivPreview)
            else -> {
                binding.layoutPlaceholder.visibility = View.VISIBLE
                return
            }
        }
        binding.layoutPlaceholder.visibility = View.GONE
    }

    fun openCamera() {
        val dir = File(cacheDir, "camera")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "camera_" + System.currentTimeMillis() + ".jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraUri = uri
        try {
            takePicture.launch(uri)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_camera, Toast.LENGTH_LONG).show()
        }
    }

    fun saveEntry() {
        val oldPath = existing?.photoPath ?: ""
        if (pendingUri == null && oldPath.isEmpty()) {
            Snackbar.make(binding.root, R.string.photo_needed, Snackbar.LENGTH_SHORT).show()
            return
        }

        val oldBest = StreakHelper.bestStreak(photoDB.entryDAO().getAllDates())

        var path = oldPath
        if (pendingUri != null) {
            val newPath = ImageStorage.saveFromUri(this, pendingUri!!, date)
            if (newPath == null) {
                Snackbar.make(binding.root, R.string.photo_error, Snackbar.LENGTH_SHORT).show()
                return
            }
            ImageStorage.delete(oldPath)
            path = newPath
        }

        var mood = ""
        for (chip in moodChips) if (chip.isChecked) mood = chip.tag.toString()

        val entry = Entry(date, path, binding.etNote.text.toString().trim(), mood,
                          existing?.favourite ?: false)
        photoDB.entryDAO().insertEntry(entry)
        SoundPlayer.play(this, R.raw.shutter)

        // Did this photo unlock a new badge?
        val newBest = StreakHelper.bestStreak(photoDB.entryDAO().getAllDates())
        val earned = StreakHelper.newlyEarned(photoDB.badgeDAO().getAllList(), oldBest, newBest)
        if (earned.isNotEmpty()) {
            showBadgeDialog(earned.last())
        } else {
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    fun showBadgeDialog(badge: Badge) {
        val dialog = DialogBadgeBinding.inflate(LayoutInflater.from(this))
        dialog.tvBadgeIcon.text = badge.icon
        dialog.tvBadgeTitle.text = badge.title
        dialog.tvBadgeDescription.text = badge.description
        SoundPlayer.play(this, R.raw.badge)

        MaterialAlertDialogBuilder(this)
            .setView(dialog.root)
            .setPositiveButton(R.string.awesome, null)
            .setOnDismissListener { finish() }
            .show()
    }
}
