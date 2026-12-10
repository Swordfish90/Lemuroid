package com.swordfish.lemuroid.app.utils.android.compose

import androidx.compose.foundation.gestures.BringIntoViewSpec

internal object CenterFocusedItemSpec : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float = offset - (containerSize - size) / 2f
}
