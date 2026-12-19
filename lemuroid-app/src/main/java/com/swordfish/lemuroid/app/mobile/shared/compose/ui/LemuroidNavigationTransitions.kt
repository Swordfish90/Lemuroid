package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

val lemuroidNavigationEnterTransition = fadeIn(animationSpec = tween(350))
val lemuroidNavigationExitTransition = fadeOut(animationSpec = tween(350))
