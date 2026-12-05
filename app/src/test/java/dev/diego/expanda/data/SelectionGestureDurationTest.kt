package dev.diego.expanda.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.json.JSONObject

class SelectionGestureDurationTest {
    @Test fun durationSurvivesBackup() {
        val backup = BackupCodec.encode(emptyList(), AppSettings(selectionGestureLongPressMs = 240), BackupCodec.ActionSnapshot())
        assertEquals(240, BackupCodec.decodeWithGlobals(backup).settings!!.selectionGestureLongPressMs)
    }

    @Test fun olderBackupUsesPreviousDefault() {
        val backup = JSONObject(BackupCodec.encode(emptyList(), AppSettings(), BackupCodec.ActionSnapshot()))
        backup.getJSONObject("settings").remove("selectionGestureLongPressMs")
        assertEquals(330, BackupCodec.decodeWithGlobals(backup.toString()).settings!!.selectionGestureLongPressMs)
    }

    @Test fun importedDurationIsBounded() {
        val backup = JSONObject(BackupCodec.encode(emptyList(), AppSettings(), BackupCodec.ActionSnapshot()))
        backup.getJSONObject("settings").put("selectionGestureLongPressMs", 1)
        assertEquals(150, BackupCodec.decodeWithGlobals(backup.toString()).settings!!.selectionGestureLongPressMs)
        backup.getJSONObject("settings").put("selectionGestureLongPressMs", 5000)
        assertEquals(800, BackupCodec.decodeWithGlobals(backup.toString()).settings!!.selectionGestureLongPressMs)
    }
}
