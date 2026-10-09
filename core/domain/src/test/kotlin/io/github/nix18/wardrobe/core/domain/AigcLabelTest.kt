package io.github.nix18.wardrobe.core.domain

import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.Test

class AigcLabelTest {

    /** SOI + APP0(JFIF, 16 字节) + 一段假数据 + EOI */
    private val jfif = byteArrayOf(
        0xFF.toByte(), 0xD8.toByte(),
        0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10, 'J'.code.toByte(), 'F'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 0x00,
        0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
        0xFF.toByte(), 0xDB.toByte(), 0x00, 0x03, 0x42,
        0xFF.toByte(), 0xD9.toByte(),
    )

    @Test
    fun jsonHasSevenFieldsInOrder() {
        val json = AigcLabel.json("io.github.nix18.wardrobe", "abc123")
        assertEquals(
            "{\"Label\":\"1\",\"ContentProducer\":\"io.github.nix18.wardrobe\",\"ProduceID\":\"abc123\",\"ReservedCode1\":\"\"," +
                "\"ContentPropagator\":\"io.github.nix18.wardrobe\",\"PropagateID\":\"abc123\",\"ReservedCode2\":\"\"}",
            json,
        )
    }

    @Test
    fun jsonEscapesQuotes() {
        assertTrue(AigcLabel.json("a\"b", "1").contains("\"ContentProducer\":\"a\\\"b\""))
    }

    @Test
    fun xmpWrapsJsonInTc260Element() {
        val xmp = AigcLabel.xmp(AigcLabel.json("p", "1"))
        assertTrue(xmp.contains("xmlns:TC260=\"http://www.tc260.org.cn/ns/AIGC/1.0/\""))
        assertTrue(xmp.contains("<TC260:AIGC>{\"Label\":\"1\""))
    }

    @Test
    fun injectsApp1AfterJfifSegment() {
        val xmp = AigcLabel.xmp(AigcLabel.json("p", "1"))
        val out = AigcLabel.inject(jfif, xmp)
        // SOI 与 APP0 原样保留
        assertContentEquals(jfif.copyOfRange(0, 20), out.copyOfRange(0, 20))
        assertEquals(0xFF.toByte(), out[20])
        assertEquals(0xE1.toByte(), out[21])
        val length = ((out[22].toInt() and 0xFF) shl 8) or (out[23].toInt() and 0xFF)
        val header = "http://ns.adobe.com/xap/1.0/\u0000"
        assertEquals(header.length + xmp.toByteArray().size + 2, length)
        assertEquals(header, String(out, 24, header.length, Charsets.US_ASCII))
        // 之后接着原来的数据
        assertContentEquals(jfif.copyOfRange(20, jfif.size), out.copyOfRange(22 + length, out.size))
        assertTrue(AigcLabel.hasLabel(out))
        assertFalse(AigcLabel.hasLabel(jfif))
    }

    @Test
    fun injectWithoutApp0GoesRightAfterSoi() {
        val bare = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte())
        val out = AigcLabel.inject(bare, AigcLabel.xmp("{}"))
        assertEquals(0xE1.toByte(), out[3])
        assertContentEquals(byteArrayOf(0xFF.toByte(), 0xD9.toByte()), out.copyOfRange(out.size - 2, out.size))
    }

    @Test
    fun doesNotLabelTwice() {
        val once = AigcLabel.inject(jfif, AigcLabel.xmp(AigcLabel.json("p", "1")))
        assertSame(once, AigcLabel.inject(once, AigcLabel.xmp(AigcLabel.json("p", "2"))))
    }

    @Test
    fun rejectsNonJpeg() {
        assertFailsWith<IllegalArgumentException> { AigcLabel.inject(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47), "x") }
    }
}
