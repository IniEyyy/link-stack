package com.ey.linkstack

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

const val DEFAULT_HEADER =
    "Summarize the links and content below. Give a short summary of each item, then one overall takeaway."

/** Numbered list, oldest first. Media can't travel as text, so it appears as a labelled line. */
fun buildText(items: List<Item>, header: String?): String {
    val sb = StringBuilder()
    if (!header.isNullOrBlank()) sb.append(header.trim()).append("\n\n")
    items.forEachIndexed { i, item ->
        val body = if (item.kind == Kind.MEDIA) {
            val type = item.mime?.substringBefore('/') ?: "file"
            "[$type] ${item.name ?: ""}".trim()
        } else {
            item.text.trim()
        }
        sb.append(i + 1).append(". ").append(body).append("\n")
    }
    return sb.toString().trimEnd()
}

fun copyItems(ctx: Context, items: List<Item>, header: String?) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("LinkStack", buildText(items, header)))
    Toast.makeText(ctx, "Copied ${items.size} item(s)", Toast.LENGTH_SHORT).show()
}

/** Sends text plus any media files to another app (e.g. an AI chat app). */
fun shareItems(ctx: Context, items: List<Item>, header: String?) {
    val text = buildText(items, header)
    val uris = ArrayList<Uri>()
    items.filter { it.kind == Kind.MEDIA }.forEach { item ->
        item.filePath?.let { p ->
            uris.add(FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", File(p)))
        }
    }
    val intent = if (uris.isEmpty()) {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "*/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    ctx.startActivity(Intent.createChooser(intent, "Send to"))
}
