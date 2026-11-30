package app.geminix

import android.app.Application
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Warm engine at process start, before the activity exists
        val s = GeckoRuntimeSettings.Builder()
            .javaScriptEnabled(true)
            .consoleOutput(false)
            .remoteDebuggingEnabled(false)
            .aboutConfigEnabled(false)
            .contentBlocking(
                ContentBlocking.Settings.Builder()
                    .antiTracking(ContentBlocking.AntiTracking.NONE)
                    .safeBrowsing(ContentBlocking.SafeBrowsing.NONE)
                    .build()
            )
            .build()
        val rt = GeckoRuntime.create(this, s)
        rt.webExtensionController.installBuiltIn("resource://android/assets/ext/")
        MainActivity.rt = rt
    }
}
