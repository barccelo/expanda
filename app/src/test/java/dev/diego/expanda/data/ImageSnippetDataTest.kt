package dev.diego.expanda.data

import org.junit.Assert.*
import org.junit.Test

class ImageSnippetDataTest {
    private val png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jR1sAAAAASUVORK5CYII="

    @Test fun imageSurvivesPersistenceAndBackup() {
        val match = TextMatch(triggers = listOf(MatchTrigger(":logo")),
            replacements = listOf(""), imagePngBase64 = png)
        assertEquals(png, MatchJsonCodec.decode(MatchJsonCodec.encode(match)).imagePngBase64)
        val backup = BackupCodec.encode(listOf(match), AppSettings(), BackupCodec.ActionSnapshot())
        assertEquals(png, BackupCodec.decode(backup).single().imagePngBase64)
        val yaml = EspansoYamlCodec.encode(listOf(match)).yaml
        val restored = EspansoYamlCodec.decode(yaml).matches.single()
        assertEquals(png, restored.imagePngBase64)
        assertTrue(restored.runsOnAndroid)
        assertEquals(png, CsvCodec.decode(CsvCodec.encode(listOf(match))).single().imagePngBase64)
    }

    @Test fun rejectsNonImages() {
        assertTrue(runCatching { ImageSnippetData.decode("aGVsbG8=") }.isFailure)
    }
}
