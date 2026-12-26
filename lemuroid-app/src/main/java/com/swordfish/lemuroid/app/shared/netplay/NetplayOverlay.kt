package com.swordfish.lemuroid.app.shared.netplay

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.netplay.sync.NetplayStatus
import kotlinx.coroutines.delay

/** Status of the shared game, plus the host-only buttons to save and load it. */
@Composable
fun NetplayOverlay(session: NetplayGameSession) {
    val status by session.status.collectAsState()

    // Brief messages ("saved") fade after a while; the connection states stay visible.
    var note by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(status) {
        val message = status.toNote()
        if (message != null) {
            note = message
            delay(2500)
            note = null
        }
    }

    val blocking = status is NetplayStatus.Reconnecting || status is NetplayStatus.WaitingForPeer
    val syncing = status is NetplayStatus.Syncing || status == null

    Box(modifier = Modifier.fillMaxSize()) {
        if (blocking || syncing) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.75f),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(if (blocking) blockingText(status) else R.string.netplay_game_syncing),
                        color = Color.White,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            note?.let {
                Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.75f)) {
                    Text(
                        text = stringResource(it),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (session.isHost && status is NetplayStatus.Playing || note != null && session.isHost) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { session.requestSave() }) { Text(stringResource(R.string.netplay_game_save)) }
                    Button(onClick = { session.requestLoad() }) { Text(stringResource(R.string.netplay_game_load)) }
                }
            }
        }
    }
}

@StringRes
private fun blockingText(status: NetplayStatus?): Int =
    if (status is NetplayStatus.Reconnecting) R.string.netplay_game_reconnecting else R.string.netplay_game_waiting

@StringRes
private fun NetplayStatus?.toNote(): Int? =
    when (this) {
        NetplayStatus.Saved -> R.string.netplay_game_saved
        NetplayStatus.SaveFailed -> R.string.netplay_game_save_failed
        NetplayStatus.Loaded -> R.string.netplay_game_loaded
        NetplayStatus.NothingSaved -> R.string.netplay_game_nothing_saved
        else -> null
    }
