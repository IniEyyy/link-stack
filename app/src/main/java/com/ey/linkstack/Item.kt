package com.ey.linkstack

import org.json.JSONObject

enum class Kind { LINK, TEXT, MEDIA }

/** id is a monotonic timestamp, so it doubles as the creation order. */
data class Item(
    val id: Long,
    val kind: Kind,
    val text: String,
    val filePath: String? = null,
    val mime: String? = null,
    val name: String? = null,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("kind", kind.name)
        put("text", text)
        put("filePath", filePath)
        put("mime", mime)
        put("name", name)
    }

    companion object {
        fun fromJson(o: JSONObject) = Item(
            id = o.getLong("id"),
            kind = Kind.valueOf(o.getString("kind")),
            text = o.optString("text"),
            filePath = o.optString("filePath").ifEmpty { null },
            mime = o.optString("mime").ifEmpty { null },
            name = o.optString("name").ifEmpty { null },
        )
    }
}
