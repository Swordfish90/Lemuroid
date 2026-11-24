package com.swordfish.lemuroid.app.mobile.shared.background

import android.app.PendingIntent

data class BackgroundOperationAction(
    val title: String,
    val intent: PendingIntent,
)
