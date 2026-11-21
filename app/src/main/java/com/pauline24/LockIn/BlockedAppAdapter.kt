package com.pauline24.LockIn

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pauline24.LockIn.databinding.ItemBlockedAppBinding

/**
 * Renders one row per app in the "Blocked Applications" card.
 * onToggle is called with (position, isChecked) whenever the user flips a switch.
 */
class BlockedAppAdapter(
    private val onToggle: (position: Int, isBlocked: Boolean) -> Unit
) : ListAdapter<BlockedApp, BlockedAppAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBlockedAppBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class ViewHolder(private val binding: ItemBlockedAppBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(app: BlockedApp, position: Int) {
            binding.tvAppName.text = app.displayName
            binding.tvAppCategory.text = app.category
            binding.imgAppIcon.setImageResource(app.iconRes)
            binding.imgAppIcon.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(binding.root.context, app.iconBackgroundColorRes)
            )

            // Avoid triggering the listener while RecyclerView recycles/rebinds this row
            binding.switchAppBlocked.setOnCheckedChangeListener(null)
            binding.switchAppBlocked.isChecked = app.isBlocked
            binding.switchAppBlocked.setOnCheckedChangeListener { _, isChecked ->
                onToggle(position, isChecked)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<BlockedApp>() {
            override fun areItemsTheSame(old: BlockedApp, new: BlockedApp) =
                old.packageName == new.packageName

            override fun areContentsTheSame(old: BlockedApp, new: BlockedApp) =
                old == new
        }
    }
}