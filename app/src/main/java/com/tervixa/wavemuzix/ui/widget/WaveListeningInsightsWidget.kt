package com.tervixa.wavemuzix.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.tervixa.wavemuzix.data.MusicPlayer

class WaveListeningInsightsWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val queueSize = MusicPlayer.queue.size
        val activeArtist = MusicPlayer.currentSong?.artist ?: "Discover your sound"
        provideContent {
            InsightsWidgetContent(queueSize = queueSize, activeArtist = activeArtist)
        }
    }
}

@Composable
private fun InsightsWidgetContent(queueSize: Int, activeArtist: String) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(ColorProvider(Color(0xFF141418)))
            .padding(16.dp)
            .clickable(actionRunCallback<OpenWaveMuzixAction>())
    ) {
        Text(
            text = "WAVEMUZIX INSIGHTS",
            style = TextStyle(
                color = ColorProvider(Color(0xFF8B9DFF)),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = activeArtist,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFF3F3F7)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = "Active queue: $queueSize tracks • Tap for Wrapped",
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFA0A0AE)),
                fontSize = 12.sp
            )
        )
    }
}

class WaveListeningInsightsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaveListeningInsightsWidget()
}
