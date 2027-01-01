package dev.diego.expanda.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionAnchorPolicyTest {
    private val bounds = AnchorGeometry(10, 20, 300, 80)

    private fun anchor(
        packageName: String = "com.editor",
        windowId: Int = 7,
        uniqueId: String? = "editor-input",
        viewId: String? = "com.editor:id/input",
        geometry: AnchorGeometry = bounds,
    ) = SuggestionAnchor(packageName, windowId, uniqueId, viewId, "android.widget.EditText", geometry)

    @Test fun `same editor keeps popup`() {
        assertTrue(SuggestionAnchorPolicy.shouldKeep(anchor(), anchor()))
    }

    @Test fun `different package or window hides popup`() {
        assertFalse(SuggestionAnchorPolicy.shouldKeep(anchor(), anchor(packageName = "com.other")))
        assertFalse(SuggestionAnchorPolicy.shouldKeep(anchor(), anchor(windowId = 8)))
    }

    @Test fun `unique editor identity mismatch hides popup`() {
        assertFalse(SuggestionAnchorPolicy.shouldKeep(anchor(), anchor(uniqueId = "other-input")))
    }

    @Test fun `view id and geometry fallback keep matching editor`() {
        val withoutIdentity = anchor(uniqueId = null, viewId = null)
        assertTrue(SuggestionAnchorPolicy.shouldKeep(withoutIdentity, anchor(uniqueId = null, viewId = null)))
        assertFalse(SuggestionAnchorPolicy.shouldKeep(withoutIdentity, anchor(uniqueId = null, viewId = null, geometry = AnchorGeometry(11, 20, 300, 80))))
    }

    @Test fun `queued events and own result do not reopen suggestions`() {
        val dismissal = SuggestionDismissal(anchor(), "expanded", 1000L)
        assertTrue(dismissal.shouldIgnore(anchor(), "old trigger", 999L, 1010L, "old", "expanded"))
        assertTrue(dismissal.shouldIgnore(anchor(), "expanded", 1020L, 1020L, "old trigger", "expanded"))
        assertTrue(dismissal.shouldIgnore(anchor(), "", 1025L, 1030L, "old trigger", "expanded"))
    }

    @Test fun `genuine new typing is not delayed even when node text is cached`() {
        val dismissal = SuggestionDismissal(anchor(), "expanded", 1000L)
        assertFalse(dismissal.shouldIgnore(anchor(), "expanded x", 1030L, 1031L, "expanded", "expanded"))
        assertFalse(dismissal.shouldIgnore(anchor(), "expanded x", 1030L, 1031L, null, "expanded"))
    }

    @Test fun `copying a vault suggestion dismisses its unchanged query`() {
        val dismissal = SuggestionDismissal(anchor(), "login", 1000L)
        assertTrue(dismissal.shouldIgnore(anchor(), "login", 1020L, 1021L, "login", "login"))
        assertFalse(dismissal.shouldIgnore(anchor(), "login2", 1025L, 1026L, "login", "login"))
    }

    @Test fun `unrelated editor and expired dismissal are never blocked`() {
        val dismissal = SuggestionDismissal(anchor(), "expanded", 1000L)
        assertFalse(dismissal.shouldIgnore(anchor(windowId = 8), "expanded", 999L, 1020L, null, "expanded"))
        assertFalse(dismissal.shouldIgnore(anchor(), "expanded", 999L, 2001L, null, "expanded"))
    }

    @Test fun `late deletion cannot reopen the old query but new typing can`() {
        val dismissal = SuggestionDismissal(anchor(), "", 1000L)
        assertTrue(dismissal.shouldIgnore(anchor(), "Xa", 1020L, 1021L, null, "", 0))
        assertFalse(dismissal.shouldIgnore(anchor(), "N", 1020L, 1021L, "", "", 1))
    }

    @Test fun `automatic vault and normal suggestions close when the field clears`() {
        for (vaultOnly in listOf(false, true)) {
            assertTrue(SuggestionVisibilityPolicy.shouldDismiss(
                false, vaultOnly, true, null, -1, if (vaultOnly) null else "Xa", false,
            ))
            assertTrue(SuggestionVisibilityPolicy.shouldDismiss(
                false, vaultOnly, false, "", 0, if (vaultOnly) null else "Xa", false,
            ))
        }
    }

    @Test fun `manual browsing survives an empty field and stale snapshots get a retry`() {
        assertFalse(SuggestionVisibilityPolicy.shouldDismiss(true, false, true, "", 0, null, true))
        assertFalse(SuggestionVisibilityPolicy.shouldDismiss(false, false, false, null, -1, "Xa", false))
        assertFalse(SuggestionVisibilityPolicy.shouldDismiss(false, false, false, "X", 1, "Xa", false))
        assertTrue(SuggestionVisibilityPolicy.shouldDismiss(false, false, false, "X", 1, "Xa", true))
        assertFalse(SuggestionVisibilityPolicy.shouldDismiss(false, false, false, "hello Xa", 8, "Xa", true))
    }

    @Test fun `password dismissal retains no expected value`() {
        val dismissal = SuggestionDismissal(anchor(), null, 1000L)
        assertTrue(dismissal.shouldIgnore(anchor(), "masked", 999L, 1010L, null, null))
        assertFalse(dismissal.shouldIgnore(anchor(), "masked", 1015L, 1020L, null, null))
    }
    @Test fun `Stickit overlays do not count as host clicks`() {
        assertTrue(SuggestionPeerPolicy.isStickitOverlay("com.barccelo.stickit", true, null))
        assertTrue(SuggestionPeerPolicy.isStickitOverlay(null, true, "Stickit suggestions"))
        assertFalse(SuggestionPeerPolicy.isStickitOverlay("com.barccelo.stickit", false, null))
        assertFalse(SuggestionPeerPolicy.isStickitOverlay("com.whatsapp", true, "Other"))
    }

    @Test fun `outside touch dismisses popup in chat but not while typing on keyboard`() {
        val keyboard = AnchorGeometry(0, 1450, 1080, 2350)
        assertTrue(OverlayOutsideTouchPolicy.shouldDismiss(800f, 1300f, keyboard))
        assertFalse(OverlayOutsideTouchPolicy.shouldDismiss(120f, 2040f, keyboard))
        assertFalse(OverlayOutsideTouchPolicy.shouldDismiss(0f, 0f, keyboard))
        assertFalse(OverlayOutsideTouchPolicy.shouldDismiss(Float.NaN, 980f, keyboard))
        assertTrue(OverlayOutsideTouchPolicy.shouldDismiss(800f, 1300f, null))
    }

}
