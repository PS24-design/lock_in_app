package com.pauline24.LockIn

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.pauline24.LockIn.databinding.ActivityDashboardBinding
// BlockedApp and TimerActivity are in this same package, so no import needed for them

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var appAdapter: BlockedAppAdapter

    // Working copy of the blocked-app list. Replace the seed data below with whatever
    // your app actually persists (Room / SharedPreferences / real installed-app query).
    private val blockedApps = mutableListOf(
        BlockedApp(
            packageName = "com.instagram.android",
            displayName = "Instagram",
            category = "Social Network",
            iconRes = android.R.drawable.ic_menu_camera,
            iconBackgroundColorRes = R.color.lockin_icon_instagram,
            isBlocked = true
        ),
        BlockedApp(
            packageName = "com.zhiliaoapp.musically",
            displayName = "TikTok",
            category = "Social Network",
            iconRes = android.R.drawable.ic_media_play,
            iconBackgroundColorRes = R.color.lockin_icon_tiktok,
            isBlocked = true
        ),
        BlockedApp(
            packageName = "com.google.android.youtube",
            displayName = "YouTube",
            category = "Video / Entertainment",
            iconRes = android.R.drawable.ic_menu_slideshow,
            iconBackgroundColorRes = R.color.lockin_icon_youtube,
            isBlocked = false
        ),
        BlockedApp(
            packageName = "com.twitter.android",
            displayName = "X / Twitter",
            category = "Social & News",
            iconRes = android.R.drawable.ic_menu_share,
            iconBackgroundColorRes = R.color.lockin_icon_twitter,
            isBlocked = true
        )
    )

    // Chip id -> block duration in milliseconds
    private val durationByChipId = mapOf(
        R.id.chip1Hour to 60L * 60_000,
        R.id.chip4Hours to 4 * 60L * 60_000,
        R.id.chip8Hours to 8 * 60L * 60_000,
        R.id.chip1Day to 24 * 60L * 60_000,
        R.id.chip3Days to 3 * 24 * 60L * 60_000,
        R.id.chip7Days to 7 * 24 * 60L * 60_000
    )

    private var selectedDurationMillis: Long = durationByChipId[R.id.chip4Hours]!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAppList()
        setupDurationChips()
        setupActions()
    }

    private fun setupAppList() {
        appAdapter = BlockedAppAdapter { position, isBlocked ->
            blockedApps[position].isBlocked = isBlocked
            // TODO: persist the change (Room / SharedPreferences / your blocking service)
        }
        binding.recyclerBlockedApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerBlockedApps.adapter = appAdapter
        appAdapter.submitList(blockedApps.toList())
    }

    private fun setupDurationChips() {
        binding.chipGroupDuration.setOnCheckedStateChangeListener { _, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            durationByChipId[chipId]?.let { selectedDurationMillis = it }
        }
    }

    private fun setupActions() {
        binding.btnLock.setOnClickListener {
            val activeApps = blockedApps.filter { it.isBlocked }.map { it.packageName }.toSet()

            // TimerActivity reads its countdown from these exact SharedPreferences keys —
            // "FocusPrefs" / "duration" / "startTime" — not from Intent extras.
            getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE).edit()
                .putLong("duration", selectedDurationMillis)
                .putLong("startTime", System.currentTimeMillis())
                .putStringSet("blockedPackages", activeApps) // available if/when a blocking service needs it
                .apply()

            startActivity(Intent(this, TimerActivity::class.java))
        }

        binding.btnEmergencyUnlock.setOnClickListener {
            showEmergencyUnlockDialog()
        }

        binding.rowAdvancedSettings.setOnClickListener {
            // TODO: replace with your actual Advanced Settings screen once it exists
            // startActivity(Intent(this, AdvancedSettingsActivity::class.java))
        }
    }

    private fun showEmergencyUnlockDialog() {
        AlertDialog.Builder(this)
            .setTitle("Request Temporary Bypass")
            .setMessage(
                "This grants a strict 15-30 minute grace period. Blocks will resume automatically " +
                        "once it ends. Continue?"
            )
            .setPositiveButton("Request Bypass") { dialog, _ ->
                // TODO: kick off your real bypass/grace-period flow (e.g. pause the blocking service)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}