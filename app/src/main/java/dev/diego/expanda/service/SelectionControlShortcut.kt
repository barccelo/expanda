package dev.diego.expanda.service

import java.util.Locale
import org.json.JSONObject

internal enum class SelectionControlShortcut(val defaultKey: String) {
    END("space"), START("b"), SELECT_ALL("a"), UNDO("z"), REDO("y"),
    COPY("c"), CUT("x"), PASTE("v"), FIND("f");

    companion object {
        val availableKeys = listOf("space") + ('a'..'z').map(Char::toString)
        val defaults: Map<String, String> get() = entries.associate { it.name to it.defaultKey }

        fun keyFromLabel(label: String?): String? {
            if (label == " ") return "space"
            val key = label?.trim()?.lowercase(Locale.ROOT) ?: return null
            return when (key) {
                "space", "spacebar", "space bar", "espacio", "barra espaciadora" -> "space"
                else -> key.takeIf { it.length == 1 && it[0] in 'a'..'z' }
            }
        }

        fun fromLabel(label: String?, assignments: Map<String, String> = defaults): SelectionControlShortcut? {
            val key = keyFromLabel(label) ?: return null
            return entries.firstOrNull { assignments[it.name] == key }
        }

        fun normalize(assignments: Map<String, String>): Map<String, String> {
            val used = mutableSetOf<String>()
            return entries.associate { action ->
                val key = assignments[action.name] ?: action.defaultKey
                action.name to if (key in availableKeys && used.add(key)) key else ""
            }
        }

        fun assign(current: Map<String, String>, actionId: String, key: String): Map<String, String> {
            val action = entries.firstOrNull { it.name == actionId } ?: return normalize(current)
            val chosen = key.takeIf { it in availableKeys }.orEmpty()
            val updated = normalize(current).toMutableMap()
            if (chosen.isNotEmpty()) updated.entries.forEach {
                if (it.key != action.name && it.value == chosen) it.setValue("")
            }
            updated[action.name] = chosen
            return normalize(updated)
        }

        fun encode(assignments: Map<String, String>): String = JSONObject(normalize(assignments)).toString()

        fun decode(raw: String?): Map<String, String> {
            if (raw.isNullOrBlank()) return defaults
            return runCatching {
                val json = JSONObject(raw)
                normalize(entries.filter { json.has(it.name) }.associate { it.name to json.optString(it.name) })
            }.getOrDefault(defaults)
        }
    }
}
