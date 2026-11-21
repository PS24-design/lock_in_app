package com.pauline24.LockIn

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class BlockedApp(
    val packageName: String,
    val displayName: String,
    val category: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val iconBackgroundColorRes: Int,
    var isBlocked: Boolean
)