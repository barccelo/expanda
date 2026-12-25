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
    ): Boolean {
        if (!SuggestionAnchorPolicy.shouldKeep(anchor, active)) return false
        if (now - completedAt !in 0..WINDOW_MS) return false
        if (eventAt > 0 && eventAt <= completedAt) return true
        val expected = expectedText ?: return false
        if (text == expected) return true
        // Some editors publish an intermediate text snapshot after the write,
        // even though the node already contains our result. A new user edit from
        // that result has beforeText == expected and must be processed immediately.
        return editorText == expected && eventBeforeText != null && eventBeforeText != expected
    }

    private companion object {
        const val WINDOW_MS = 1_000L
    }
}
