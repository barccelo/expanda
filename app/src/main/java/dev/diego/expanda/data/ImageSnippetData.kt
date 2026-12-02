package dev.diego.expanda.data

import java.util.Base64

/** A bounded, self-contained PNG that fits safely in a SQLite match row. */
internal object ImageSnippetData {
    const val MAX_BYTES = 384 * 1024
    const val MAX_DIMENSION = 1600
    private val signature = byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10)

    fun decode(encoded: String): ByteArray {
        require(encoded.length <= ((MAX_BYTES + 2) / 3) * 4) { "Image is too large" }
        val bytes = Base64.getDecoder().decode(encoded)
        require(bytes.size in 24..MAX_BYTES &&
            bytes.copyOfRange(0, 8).contentEquals(signature) &&
            bytes.copyOfRange(12, 16).contentEquals(byteArrayOf(73, 72, 68, 82))) {
            "Expected a PNG image"
        }
        fun intAt(offset: Int): Int = (0..3).fold(0) { result, i ->
            (result shl 8) or (bytes[offset + i].toInt() and 255)
        }
        require(intAt(16) in 1..MAX_DIMENSION && intAt(20) in 1..MAX_DIMENSION) {
            "Image dimensions are too large"
        }
        return bytes
    }

    fun requireValid(encoded: String) { decode(encoded) }
    fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes).also(::requireValid)
}
