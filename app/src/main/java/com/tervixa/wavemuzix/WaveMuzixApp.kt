package com.tervixa.wavemuzix

import android.app.Application
import android.util.Log
import com.tervixa.wavemuzix.data.SettingsManager
import com.tervixa.wavemuzix.network.MyDownloader
import org.schabi.newpipe.extractor.NewPipe
import java.io.File

class WaveMuzixApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            SettingsManager(this)
        } catch (t: Throwable) {
            Log.e("WaveMuzixApp", "Settings hydration failed", t)
        }
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                Log.e("WaveMuzixCrash", "Uncaught exception on ${thread.name}", throwable)
                File(filesDir, "last_crash.txt").writeText(
                    "Thread: ${thread.name}\n" + Log.getStackTraceString(throwable)
                )
            } catch (_: Throwable) {}
            previousHandler?.uncaughtException(thread, throwable)
        }
        try {
            NewPipe.init(MyDownloader.getInstance())
        } catch (t: Throwable) {
            Log.e("WaveMuzixApp", "NewPipe init failed", t)
        }
    }
}
