package dev.diego.expanda.service

import org.junit.Assert.*
import org.junit.Test

class SelectionControlShortcutTest {
    @Test fun recognizesKeysWithoutGuessing() {
        assertEquals(SelectionControlShortcut.END, SelectionControlShortcut.fromLabel("Espacio"))
        assertEquals(SelectionControlShortcut.END, SelectionControlShortcut.fromLabel(" "))
        assertEquals(SelectionControlShortcut.UNDO, SelectionControlShortcut.fromLabel("Z"))
        assertEquals(SelectionControlShortcut.SELECT_ALL, SelectionControlShortcut.fromLabel("a"))
        assertNull(SelectionControlShortcut.fromLabel("Sticker"))
        assertNull(SelectionControlShortcut.fromLabel("abc"))
        assertNull(SelectionControlShortcut.fromLabel(null))
    }

    @Test fun customKeysAndUnassignedActionsRoundTrip() {
        val updated = SelectionControlShortcut.assign(SelectionControlShortcut.defaults, "END", "z")
        assertEquals(SelectionControlShortcut.END, SelectionControlShortcut.fromLabel("Z", updated))
        assertNull(SelectionControlShortcut.fromLabel("space", updated))
        assertEquals("", updated["UNDO"])
        assertEquals(updated, SelectionControlShortcut.decode(SelectionControlShortcut.encode(updated)))
    }
}
