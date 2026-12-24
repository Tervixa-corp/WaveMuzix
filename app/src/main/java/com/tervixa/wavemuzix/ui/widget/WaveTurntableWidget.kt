package com.tervixa.wavemuzix.ui.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.tervixa.wavemuzix.MainActivity
import com.tervixa.wavemuzix.data.MusicPlayer

class WaveTurntableWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val song = MusicPlayer.currentSong
        val isPlaying = MusicPlayer.isPlaying
        provideContent {
            TurntableWidgetContent(
                title = song?.title ?: "WaveMuzix",
                artist = song?.artist ?: "Tap to start listening",
                isPlaying = isPlaying
            )
        }
    }
}

@Composable
private fun TurntableWidgetContent(
    title: String,
    artist: String,
    isPlaying: Boolean
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(ColorProvider(Color(0xFF141418)))
            .padding(16.dp)
            .clickable(actionRunCallback<OpenWaveMuzixAction>()),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Text(
            text = "WAVEMUZIX",
            style = TextStyle(
                color = ColorProvider(Color(0xFF8B9DFF)),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = title,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFF3F3F7)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = artist,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFA0A0AE)),
                fontSize = 13.sp
            )
        )
        Spacer(GlanceModifier.height(10.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            WidgetPillButton("Prev", actionRunCallback<PrevTrackAction>())
            Spacer(GlanceModifier.width(8.dp))
            WidgetPillButton(if (isPlaying) "Pause" else "Play", actionRunCallback<TogglePlayAction>(), primary = true)
            Spacer(GlanceModifier.width(8.dp))
            WidgetPillButton("Next", actionRunCallback<NextTrackAction>())
        }
    }
}

@Composable
private fun WidgetPillButton(
    label: String,
    action: androidx.glance.action.Action,
    primary: Boolean = false
) {
    Text(
        text = label,
        modifier = GlanceModifier
            .cornerRadius(99.dp)
            .background(ColorProvider(if (primary) Color(0xFF8B9DFF) else Color(0xFF22222A)))
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .clickable(action),
        style = TextStyle(
            color = ColorProvider(if (primary) Color(0xFF11183A) else Color(0xFFF3F3F7)),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    )
}

class OpenWaveMuzixAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
    }
}

class TogglePlayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicPlayer.togglePlayPause(context)
        WaveTurntableWidget().update(context, glanceId)
    }
}

class PrevTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicPlayer.playPreviousInQueue(context)
        WaveTurntableWidget().update(context, glanceId)
    }
}

class NextTrackAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MusicPlayer.playNextInQueue(context)
        WaveTurntableWidget().update(context, glanceId)
    }
}

class WaveTurntableWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaveTurntableWidget()
}
