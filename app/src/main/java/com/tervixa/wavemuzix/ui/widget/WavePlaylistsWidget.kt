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
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class WavePlaylistsWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            PlaylistsWidgetContent()
        }
    }
}

@Composable
private fun PlaylistsWidgetContent() {
    val quickLists = listOf("Favorites", "Replay Mix", "Downloaded", "WaveMuzix Radio")
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(ColorProvider(Color(0xFF141418)))
            .padding(16.dp)
            .clickable(actionRunCallback<OpenWaveMuzixAction>())
    ) {
        Text(
            text = "WaveMuzix Playlists",
            style = TextStyle(
                color = ColorProvider(Color(0xFFF3F3F7)),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(10.dp))
        quickLists.forEach { name ->
            Text(
                text = name,
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(ColorProvider(Color(0xFF1E1E26)))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFE0E0EA)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(GlanceModifier.height(6.dp))
        }
    }
}

class WavePlaylistsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WavePlaylistsWidget()
}
