package com.swordfish.lemuroid.app.mobile.shared.background

data class BackgroundOperation(
    val title: String,
    val message: String,
    val actions: List<BackgroundOperationAction> = emptyList(),
)
