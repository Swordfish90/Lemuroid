package com.swordfish.lemuroid.app.mobile.feature.input

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.AppTheme
import com.swordfish.lemuroid.app.shared.input.InputBindingUpdater
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.lib.android.RetrogradeActivity
import timber.log.Timber
import javax.inject.Inject

open class GamePadBindingActivity : RetrogradeActivity() {
    @Inject
    lateinit var inputDeviceManager: InputDeviceManager

    private lateinit var inputBindingUpdater: InputBindingUpdater

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        inputBindingUpdater = InputBindingUpdater(inputDeviceManager, intent)

        // Drawn in the activity's own window (not a Dialog, which is a separate window that would
        // take input focus), so dispatchKeyEvent/dispatchGenericMotionEvent below see everything.
        setContent {
            AppTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable { finish() },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 420.dp).padding(24.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        tonalElevation = 6.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = inputBindingUpdater.getTitle(applicationContext),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = inputBindingUpdater.getMessage(applicationContext),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Controller keys are captured here, before anything else: this also stops the controller's
     * Back/Select button from closing the screen instead of being captured.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        Timber.i("Received key event: $event")
        val handled = inputBindingUpdater.handleKeyEvent(event)
        if (event.action == KeyEvent.ACTION_UP && handled) {
            finish()
        }
        return handled || super.dispatchKeyEvent(event)
    }

    /** Analog triggers and the d-pad (reported as axes on many controllers) can be captured too. */
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (inputBindingUpdater.handleMotionEvent(event)) {
            finish()
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    @dagger.Module
    abstract class Module
}
