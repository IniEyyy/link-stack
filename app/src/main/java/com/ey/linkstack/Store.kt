package com.ey.linkstack

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Patterns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import java.io.File

/** Single shared store: used by both the main screen and the share receiver. */
object Store {
    private lateinit var appContext: Context
    private var loaded = false
    private var lastId = 0L
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items

    @Synchronized
    fun init(context: Context) {
        if (loaded) return
        appContext = context.applicationContext
        loaded = true
        val f = File(appContext.filesDir, "items.json")
        if (f.exists()) {
            try {
                val arr = JSONArray(f.readText())
                _items.value = (0 until arr.length()).map { Item.fromJson(arr.getJSONObject(it)) }
                lastId = _items.value.maxOfOrNull { it.id } ?: 0L
            } catch (_: Exception) {
            }
        }
    }

    private fun nextId(): Long {
        val t = System.currentTimeMillis()
        lastId = if (t > lastId) t else lastId + 1
        return lastId
    }

    private fun save() {
        val arr = JSONArray()
        _items.value.forEach { arr.put(it.toJson()) }
        val f = File(appContext.filesDir, "items.json")
        val tmp = File(appContext.filesDir, "items.json.tmp")
        tmp.writeText(arr.toString())
        tmp.renameTo(f)
    }

    private fun hasUrl(s: String) = Patterns.WEB_URL.matcher(s).find()
    private fun isUrl(s: String) = Patterns.WEB_URL.matcher(s).matches()

    /** Adds a link or note. If every line is a URL, each line becomes its own item. */
    @Synchronized
    fun addText(raw: String): Int {
        val text = raw.trim()
        if (text.isEmpty()) return 0
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val parts = if (lines.size > 1 && lines.all { isUrl(it) }) lines else listOf(text)
        val added = parts.map { Item(nextId(), if (hasUrl(it)) Kind.LINK else Kind.TEXT, it) }
        _items.value = _items.value + added
        save()
        return added.size
    }

    /** Copies shared media into app storage so it survives after the source app revokes access. */
    @Synchronized
    fun addMedia(uri: Uri): Boolean {
        val cr = appContext.contentResolver
        val mime = cr.getType(uri) ?: "application/octet-stream"
        var display: String? = null
        try {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) display = c.getString(0)
            }
        } catch (_: Exception) {
        }
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin"
        val id = nextId()
        val dir = File(appContext.filesDir, "media").apply { mkdirs() }
        val out = File(dir, "$id.$ext")
        try {
            val input = cr.openInputStream(uri) ?: return false
            input.use { i -> out.outputStream().use { o -> i.copyTo(o) } }
        } catch (e: Exception) {
            out.delete()
            return false
        }
        val item = Item(id, Kind.MEDIA, "", out.absolutePath, mime, display ?: out.name)
        _items.value = _items.value + item
        save()
        return true
    }

    @Synchronized
    fun delete(ids: Set<Long>) {
        val (gone, keep) = _items.value.partition { it.id in ids }
        gone.forEach { it.filePath?.let { p -> File(p).delete() } }
        _items.value = keep
        save()
    }
}
