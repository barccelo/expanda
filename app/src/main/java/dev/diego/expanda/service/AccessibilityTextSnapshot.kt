package dev.diego.expanda.service

/**
 * Reads a fresh text + cursor snapshot from a [android.view.accessibility.AccessibilityEvent]
 * of type TYPE_VIEW_TEXT_CHANGED, falling back to the node's cached values when the event
 * does not carry enough information.
 *
 * Why we need this:
 * The Accessibility framework has a per-service cache of node info. WebView-based editors
 * (Gmail composer, Chrome, Obsidian, etc.) throttle content-changed events, which leaves
 * that cache stale for hundreds of milliseconds. Calling `node.text` right after the user
 * typed `;tim` can still return `;t`, so any matching we do on it fires against outdated
 * state and the popup highlights the wrong trigger.
 *
 * The event itself is delivered fresh: [android.view.accessibility.AccessibilityEvent.getText]
 * carries the field's post-change text, and `fromIndex + addedCount - removedCount` describes
 * the caret position after the edit. We prefer those, and only fall back to the (possibly
 * stale) node when the event lacks them (for example, on TYPE_VIEW_FOCUSED validations).
 */
internal object AccessibilityTextSnapshot {

    /**
     * Returns the best text snapshot for a text-changed event.
     *
     * @param eventTexts first entry of `event.getText()`; typically the full field text after the change.
     * @param nodeText   `node.text` (may be stale from the framework cache).
     * @param showingHint whether the field is showing its placeholder / hint; treated as empty content.
     */
    fun text(
        eventTexts: CharSequence?,
        nodeText: CharSequence?,
        showingHint: Boolean,
        beforeText: CharSequence? = null,
        fromIndex: Int = -1,
        addedCount: Int = 0,
        removedCount: Int = 0,
    ): String? {
        if (showingHint) return ""
        // A deletion may be delivered before the framework updates node.text.
        // Reconstruct a pure deletion from the event instead of resurrecting
        // the old trigger from the cached node.
        val before = beforeText?.toString()
        if (before != null && addedCount == 0 && removedCount > 0 &&
            fromIndex >= 0 && fromIndex <= before.length &&
            removedCount <= before.length - fromIndex
        ) return before.removeRange(fromIndex, fromIndex + removedCount)
        val fromEvent = eventTexts?.toString()
        // An explicitly empty event is meaningful; it must beat a stale node.
        if (fromEvent != null) return fromEvent
        val fromNode = nodeText?.toString()
        if (!fromNode.isNullOrEmpty()) return fromNode
        return fromNode
    }

    /** True only when the event explicitly deletes the entire previous field. */
    fun clearsField(
        eventText: CharSequence?,
        beforeText: CharSequence?,
        fromIndex: Int,
        addedCount: Int,
        removedCount: Int,
    ): Boolean {
        if (addedCount != 0 || removedCount <= 0 || fromIndex != 0) return false
        val beforeLength = beforeText?.length
        return (beforeLength != null && beforeLength > 0 && removedCount >= beforeLength) ||
            (eventText != null && eventText.isEmpty())
    }

    /**
     * Returns the caret position right after the edit described by the event.
     * Prefers `fromIndex + addedCount` (accurate for inserts, always fresh), falls back
     * to the node's [nodeSelectionEnd] when the event does not carry index information.
     */
    fun cursor(
        text: String,
        eventFromIndex: Int,
        eventAddedCount: Int,
        eventRemovedCount: Int,
        nodeSelectionEnd: Int,
    ): Int {
        val length = text.length
        if (eventFromIndex >= 0 && (eventAddedCount > 0 || eventRemovedCount > 0)) {
            val delta = if (eventAddedCount >= 0) eventAddedCount else 0
            val end = eventFromIndex + delta
            if (end in 0..length) return end
        }
        return nodeSelectionEnd.takeIf { it in 0..length } ?: length
    }
}
