package dev.diego.expanda.service

import java.util.Locale

internal enum class SelectionControlShortcut {
    END, START, SELECT_ALL, UNDO, REDO, COPY, CUT, PASTE, FIND;

    companion object {
        fun fromLabel(label: String?): SelectionControlShortcut? =
            when (label?.trim()?.lowercase(Locale.ROOT)) {
                null -> null
                "" -> if (label == " ") END else null
                "space", "spacebar", "space bar", "espacio", "barra espaciadora" -> END
                "b" -> START
                "a" -> SELECT_ALL
                "z" -> UNDO
                "y" -> REDO
                "c" -> COPY
                "x" -> CUT
                "v" -> PASTE
                "f" -> FIND
                else -> if (label == " ") END else null
            }
    }
}
