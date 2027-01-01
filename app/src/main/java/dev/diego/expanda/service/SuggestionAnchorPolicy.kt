package dev.diego.expanda.service

data class AnchorGeometry(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

data class SuggestionAnchor(
    val packageName: String,
    val windowId: Int,
    val uniqueId: String?,
    val viewId: String?,
    val className: String?,
    val bounds: AnchorGeometry,
)

object SuggestionAnchorPolicy {
    fun shouldKeep(anchor: SuggestionAnchor, active: SuggestionAnchor): Boolean {
        if (anchor.packageName != active.packageName || anchor.windowId != active.windowId) return false
        if (!anchor.uniqueId.isNullOrBlank() && !active.uniqueId.isNullOrBlank()) {
            return anchor.uniqueId == active.uniqueId
        }
        if (!anchor.viewId.isNullOrBlank() && !active.viewId.isNullOrBlank()) {
            return anchor.viewId == active.viewId && anchor.className == active.className
        }
        return anchor.className == active.className && anchor.bounds == active.bounds
    }
}

/**
 * An action closes the automatic suggestion session for its editor. Queued events
 * and the action's own text notifications must not start another session.
 * Times are in Android uptime milliseconds, the same clock as AccessibilityEvent.
 */
internal data class SuggestionDismissal(
    val anchor: SuggestionAnchor,
    val expectedText: String?,
    val completedAt: Long,
) {
    fun shouldIgnore(
        active: SuggestionAnchor,
        text: String,
        eventAt: Long,
        now: Long,
        eventBeforeText: String?,
        editorText: String?,
        eventAddedCount: Int? = null,
    ): Boolean {
        if (!SuggestionAnchorPolicy.shouldKeep(anchor, active)) return false
        if (now - completedAt !in 0..WINDOW_MS) return false
        if (eventAt > 0 && eventAt <= completedAt) return true
        val expected = expectedText ?: return false
        if (text == expected) return true
        // A late deletion notification can still carry the previous query.
        // A real new insertion is allowed through immediately.
        if (expected.isEmpty() && editorText == "" && eventAddedCount == 0) return true
        // Some editors publish an intermediate text snapshot after the write,
        // even though the node already contains our result. A new user edit from
        // that result has beforeText == expected and must be processed immediately.
        return editorText == expected && eventBeforeText != null && eventBeforeText != expected
    }

    private companion object {
        const val WINDOW_MS = 1_000L
    }
}

/** Outside touch events from Android overlays do not have trustworthy coordinates on all devices. */
internal object OverlayOutsideTouchPolicy {
    fun shouldDismiss(rawX: Float, rawY: Float, keyboard: AnchorGeometry?): Boolean {
        if (!rawX.isFinite() || !rawY.isFinite()) return false
        // Android may deliver ACTION_OUTSIDE as (0, 0); never treat an
        // unlocated keyboard touch as a tap outside the popup.
        if (rawX == 0f && rawY == 0f) return false
        val x = rawX.toInt()
        val y = rawY.toInt()
        return keyboard == null ||
            x < keyboard.left || x >= keyboard.right ||
            y < keyboard.top || y >= keyboard.bottom
    }
}

/**
 * Automatic suggestions belong to the query that opened them, not merely to
 * the focused editor. Manual browsing is intentionally allowed in an empty
 * field. Password queries are never retained or compared.
 */
internal object SuggestionVisibilityPolicy {
    fun shouldDismiss(
        browseMode: Boolean,
        vaultOnly: Boolean,
        showingHint: Boolean,
        editorText: String?,
        cursor: Int,
        shownQuery: String?,
        confirmMismatch: Boolean,
    ): Boolean {
        if (browseMode) return false
        if (showingHint || editorText?.isBlank() == true) return true
        // Some editors temporarily omit text during a window transition.
        if (editorText == null) return confirmMismatch
        if (vaultOnly || shownQuery == null || !confirmMismatch) return false
        val end = cursor.takeIf { it in 0..editorText.length } ?: editorText.length
        val before = editorText.substring(0, end)
        val query = before.substring(before.indexOfLast(Char::isWhitespace) + 1)
        return query != shownQuery
    }
}

/** Only peer accessibility windows are exempt from outside-click dismissal. */
internal object SuggestionPeerPolicy {
    const val STICKIT_PACKAGE = "com.barccelo.stickit"
    fun isStickitOverlay(packageName: String?, accessibilityOverlay: Boolean, title: String?): Boolean =
        accessibilityOverlay && (packageName == STICKIT_PACKAGE ||
            (packageName == null && title == "Stickit suggestions"))
}
