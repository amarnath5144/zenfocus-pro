package com.zenfocus.pro.data.model

import android.graphics.drawable.Drawable

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean,
    val icon: Drawable? = null
)
