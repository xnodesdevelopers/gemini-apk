package app.geminix

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : Activity() {
    companion object { var rt: GeckoRuntime? = null }

    private lateinit var session: GeckoSession
    private var canBack = false
    private var pickCb: ((List<Uri>) -> Unit)? = null
    private var permCb: GeckoSession.PermissionDelegate.Callback? = null

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = Color.parseColor("#131314")
        window.navigationBarColor = Color.parseColor("#131314")
        val view = GeckoView(this)
        setContentView(view)

        maxRefreshRate()
        val runtime = rt ?: GeckoRuntime.create(applicationContext).also {
            rt = it
            it.webExtensionController.installBuiltIn("resource://android/assets/ext/")
        }

        session = GeckoSession()
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(s: GeckoSession, v: Boolean) { canBack = v }
        }
        session.promptDelegate = object : GeckoSession.PromptDelegate {
            override fun onFilePrompt(s: GeckoSession, p: GeckoSession.PromptDelegate.FilePrompt): GeckoResult<GeckoSession.PromptDelegate.PromptResponse>? {
                val res = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
                pickCb = { uris ->
                    res.complete(when {
                        uris.isEmpty() -> p.dismiss()
                        uris.size == 1 -> p.confirm(this@MainActivity, uris[0])
                        else -> p.confirm(this@MainActivity, uris.toTypedArray())
                    })
                }
                val i = Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                    .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p.type == GeckoSession.PromptDelegate.FilePrompt.Type.MULTIPLE)
                startActivityForResult(i, 1)
                return res
            }
        }
        session.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onAndroidPermissionsRequest(s: GeckoSession, perms: Array<out String>?, cb: GeckoSession.PermissionDelegate.Callback) {
                permCb = cb
                requestPermissions(perms ?: emptyArray(), 2)
            }
            override fun onContentPermissionRequest(s: GeckoSession, p: GeckoSession.PermissionDelegate.ContentPermission): GeckoResult<Int>? =
                GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
            override fun onMediaPermissionRequest(
                s: GeckoSession, uri: String,
                video: Array<GeckoSession.PermissionDelegate.MediaSource>?,
                audio: Array<GeckoSession.PermissionDelegate.MediaSource>?,
                cb: GeckoSession.PermissionDelegate.MediaCallback
            ) { cb.grant(video?.firstOrNull(), audio?.firstOrNull()) }
        }

        session.open(runtime)
        view.setSession(session)
        session.loadUri("https://gemini.google.com/app")
    }

    @Suppress("DEPRECATION")
    private fun maxRefreshRate() {
        val d = windowManager.defaultDisplay
        val cur = d.mode
        val best = d.supportedModes
            .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
            .maxByOrNull { it.refreshRate } ?: return
        window.attributes = window.attributes.also { it.preferredDisplayModeId = best.modeId }
    }

    override fun onActivityResult(req: Int, code: Int, data: Intent?) {
        if (req == 1) {
            val out = ArrayList<Uri>()
            if (code == RESULT_OK && data != null) {
                data.clipData?.let { c -> for (i in 0 until c.itemCount) out.add(c.getItemAt(i).uri) }
                if (out.isEmpty()) data.data?.let { out.add(it) }
            }
            pickCb?.invoke(out); pickCb = null
        }
    }

    override fun onRequestPermissionsResult(req: Int, perms: Array<out String>, res: IntArray) {
        if (req == 2) {
            if (res.isNotEmpty() && res.all { it == PackageManager.PERMISSION_GRANTED }) permCb?.grant() else permCb?.reject()
            permCb = null
        }
    }

    @Deprecated("back")
    override fun onBackPressed() { if (canBack) session.goBack() else super.onBackPressed() }
}
