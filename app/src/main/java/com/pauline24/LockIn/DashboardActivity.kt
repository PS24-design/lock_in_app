@file:Suppress("PackageName")

package com.pauline24.LockIn

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.pauline24.LockIn.databinding.ActivityDashboardBinding

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var keywordAdapter: BlockedKeywordAdapter

    private val blockedKeywords = mutableListOf<BlockedKeyword>()

    private val prefs by lazy {
        getSharedPreferences("VetoPrefs", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadKeywords()
        setupKeywordList()
        setupActions()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val user = FirebaseAuth.getInstance().currentUser
        val photoUrl = user?.photoUrl
        if (photoUrl != null) {
            Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .placeholder(android.R.drawable.ic_menu_myplaces)
                .error(android.R.drawable.ic_menu_myplaces)
                .into(binding.imgProfileAvatar)
        }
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
    }

    private fun setupActions() {
        // Load keyword filtering switch state
        val filteringEnabled = prefs.getBoolean("keyword_filtering_enabled", true)
        binding.switchKeywordFiltering.isChecked = filteringEnabled
        binding.switchKeywordFiltering.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit { putBoolean("keyword_filtering_enabled", isChecked) }
        }

        binding.btnAddKeyword.setOnClickListener {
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

        binding.imgProfileAvatar.setOnClickListener {
            ProfileBottomSheet().show(supportFragmentManager, "ProfileBottomSheet")
        }

        binding.navActivity.setOnClickListener {
            Toast.makeText(this, "Activity screen coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}
