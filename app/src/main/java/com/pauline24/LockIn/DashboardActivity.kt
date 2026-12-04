@file:Suppress("PackageName")

package com.pauline24.LockIn

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.recyclerview.widget.LinearLayoutManager
import com.pauline24.LockIn.databinding.ActivityDashboardBinding

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var keywordAdapter: BlockedKeywordAdapter

    private val blockedKeywords = mutableListOf<BlockedKeyword>()
    private var isKeywordsRevealed = false

    private val prefs by lazy {
        getSharedPreferences("VetoPrefs", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        try {
            val intent = Intent(this, VetoForegroundService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } catch (_: Exception) {}

        loadKeywords()
        setupKeywordList()
        setupActions()
    }

    override fun onResume() {
        super.onResume()
        checkAccessibilityStatus()
        updateAdapterState()
    }

    private fun updateAdapterState() {
        val strictActive = prefs.getBoolean("strict_mode_active", false) &&
                System.currentTimeMillis() < prefs.getLong("strict_mode_end_time", 0L)
        keywordAdapter.setRevealState(isKeywordsRevealed, strictActive)
    }

    private fun checkAccessibilityStatus() {
        if (isAccessibilityServiceEnabled()) {
            binding.cardAccessibilityWarning.visibility = View.GONE
        } else {
            binding.cardAccessibilityWarning.visibility = View.VISIBLE
            binding.cardAccessibilityWarning.setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedServiceName = "${packageName}/${VetoAccessibilityService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentName = splitter.next()
            if (componentName.equals(expectedServiceName, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    private fun loadKeywords() {
        val savedSet = prefs.getStringSet("blocked_keywords", null)
        if (savedSet.isNullOrEmpty()) {
            // Default seed list
            blockedKeywords.addAll(
                listOf(
                    BlockedKeyword(text = "clickbait", matchType = "Contains"),
                    BlockedKeyword(text = "gaming livestreams", matchType = "Contains"),
                    BlockedKeyword(text = "political debates", matchType = "Exact phrase"),
                    BlockedKeyword(text = "shorts rabbit hole", matchType = "Contains"),
                    BlockedKeyword(text = "spoilers", matchType = "Contains"),
                )
            )
            saveKeywords()
        } else {
            for (item in savedSet) {
                val parts = item.split("|", limit = 2)
                if (parts.size == 2) {
                    blockedKeywords.add(BlockedKeyword(text = parts[0], matchType = parts[1]))
                }
            }
        }
    }

    private fun saveKeywords() {
        val serializedSet = blockedKeywords.map { "${it.text}|${it.matchType}" }.toSet()
        prefs.edit {
            putStringSet("blocked_keywords", serializedSet)
        }
    }

    private fun setupKeywordList() {
        keywordAdapter = BlockedKeywordAdapter { keyword ->
            val strictActive = prefs.getBoolean("strict_mode_active", false) &&
                    System.currentTimeMillis() < prefs.getLong("strict_mode_end_time", 0L)
            if (strictActive) {
                Toast.makeText(this, "Cannot remove keywords while Strict Mode is active!", Toast.LENGTH_SHORT).show()
                return@BlockedKeywordAdapter
            }
            blockedKeywords.remove(keyword)
            saveKeywords()
            updateKeywordList()
        }
        binding.recyclerBlockedKeywords.layoutManager = LinearLayoutManager(this)
        binding.recyclerBlockedKeywords.adapter = keywordAdapter
        updateKeywordList()
    }

    private fun updateKeywordList() {
        keywordAdapter.submitList(blockedKeywords.toList())
        binding.tvBlockedKeywordsHeader.text = "Blocked keywords (${blockedKeywords.size})"
        updateAdapterState()
    }

    private fun setupActions() {
        binding.btnAddKeyword.setOnClickListener {
            val strictActive = prefs.getBoolean("strict_mode_active", false) &&
                    System.currentTimeMillis() < prefs.getLong("strict_mode_end_time", 0L)
            if (strictActive) {
                Toast.makeText(this, "Cannot add keywords while Strict Mode is active!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val text = binding.etNewKeyword.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "Please enter a keyword or phrase", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val matchType = if (binding.chipExact.isChecked) "Exact phrase" else "Contains"
            blockedKeywords.add(0, BlockedKeyword(text = text, matchType = matchType))
            saveKeywords()
            binding.etNewKeyword.text?.clear()
            updateKeywordList()
        }

        binding.tvToggleReveal.setOnClickListener {
            if (!isKeywordsRevealed) {
                VetoDialog.show(
                    context = this,
                    title = "Reveal Keywords?",
                    message = "Are you sure? This allows you to view your blocked keywords.",
                    iconRes = R.drawable.ic_setting_shield,
                    primaryText = "Yes, Show",
                    secondaryText = "Cancel",
                    onPrimary = {
                        isKeywordsRevealed = true
                        binding.tvToggleReveal.text = "Hide keywords"
                        updateAdapterState()
                    }
                )
            } else {
                isKeywordsRevealed = false
                binding.tvToggleReveal.text = "Show keywords"
                updateAdapterState()
            }
        }

        binding.cardStrictMode.setOnClickListener {
            val strictActive = prefs.getBoolean("strict_mode_active", false) &&
                    System.currentTimeMillis() < prefs.getLong("strict_mode_end_time", 0L)
            if (strictActive) {
                Toast.makeText(this, "Strict Mode is currently active and locked!", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, StrictModelActivity::class.java))
            }
        }

        binding.layoutYouTube.setOnClickListener {
            AppConfigBottomSheet.newInstance("YouTube").show(supportFragmentManager, "AppConfigBottomSheet")
        }
        binding.layoutInstagram.setOnClickListener {
            AppConfigBottomSheet.newInstance("Instagram").show(supportFragmentManager, "AppConfigBottomSheet")
        }
        binding.layoutTikTok.setOnClickListener {
            AppConfigBottomSheet.newInstance("TikTok").show(supportFragmentManager, "AppConfigBottomSheet")
        }
        binding.layoutTwitter.setOnClickListener {
            AppConfigBottomSheet.newInstance("X/Twitter").show(supportFragmentManager, "AppConfigBottomSheet")
        }

        binding.imgProfileAvatar.setOnClickListener {
            ProfileBottomSheet().show(supportFragmentManager, "ProfileBottomSheet")
        }

        binding.navActivity.setOnClickListener {
            startActivity(Intent(this, VetoActivityActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
    }
}