package com.ey.linkstack

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.IntentCompat

/** Invisible: saves whatever was shared, shows a toast, closes. You stay in the app you shared from. */
class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        val src = intent
        val appCtx = applicationContext
        Thread {
            var saved = 0
            val uris = ArrayList<Uri>()
            when (src.action) {
                Intent.ACTION_SEND ->
                    IntentCompat.getParcelableExtra(src, Intent.EXTRA_STREAM, Uri::class.java)
                        ?.let { uris.add(it) }
                Intent.ACTION_SEND_MULTIPLE ->
                    IntentCompat.getParcelableArrayListExtra(src, Intent.EXTRA_STREAM, Uri::class.java)
                        ?.let { uris.addAll(it) }
            }
            uris.forEach { if (Store.addMedia(it)) saved++ }
            val text = src.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            if (!text.isNullOrBlank()) saved += Store.addText(text)
            runOnUiThread {
                val msg = if (saved > 0) "Saved $saved item(s) to LinkStack" else "Nothing to save"
                Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
                finish()
            }
        }.start()
    }
}
