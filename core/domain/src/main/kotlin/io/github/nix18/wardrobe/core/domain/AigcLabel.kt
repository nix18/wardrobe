package io.github.nix18.wardrobe.core.domain

import java.io.ByteArrayOutputStream

/**
 * AI 生成图片的隐式标识（《人工智能生成合成内容标识办法》与 GB 45438-2025）：
 * 在 JPEG 的 APP1 段写入 XMP，属性 `TC260:AIGC`（命名空间 [NAMESPACE]）的值是固定格式的 JSON，
 * 七个字段依次为 Label、ContentProducer、ProduceID、ReservedCode1、ContentPropagator、PropagateID、ReservedCode2；
 * Label 为 "1" 表示属于 AI 生成合成内容。首次写入时传播方与生成方相同。
 */
object AigcLabel {
    const val NAMESPACE = "http://www.tc260.org.cn/ns/AIGC/1.0/"

    /** JPEG 中 XMP 段的标识头 */
    private const val XMP_HEADER = "http://ns.adobe.com/xap/1.0/\u0000"

    /** 标识的 JSON：[producer] 为生成服务提供者的名称或编码，[produceId] 为内容的唯一编号 */
    fun json(producer: String, produceId: String): String {
        val fields = linkedMapOf(
            "Label" to "1",
            "ContentProducer" to producer,
            "ProduceID" to produceId,
            "ReservedCode1" to "",
            "ContentPropagator" to producer,
            "PropagateID" to produceId,
            "ReservedCode2" to "",
        )
        return fields.entries.joinToString(",", "{", "}") { (k, v) -> "\"$k\":\"${escapeJson(v)}\"" }
    }

    /** 包含标识的完整 XMP 包 */
    fun xmp(json: String): String =
        "<?xpacket begin=\"﻿\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>" +
            "<x:xmpmeta xmlns:x=\"adobe:ns:meta/\">" +
            "<rdf:RDF xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">" +
            "<rdf:Description rdf:about=\"\" xmlns:TC260=\"$NAMESPACE\">" +
            "<TC260:AIGC>${escapeXml(json)}</TC260:AIGC>" +
            "</rdf:Description>" +
            "</rdf:RDF>" +
            "</x:xmpmeta>" +
            "<?xpacket end=\"w\"?>"

    /**
     * 把 XMP 段插入 JPEG：放在 SOI 与紧随其后的 APP0（JFIF）段之后。
     * 已经带有本标识时原样返回，避免重复标识；不是 JPEG 时抛出 [IllegalArgumentException]。
     */
    fun inject(jpeg: ByteArray, xmp: String): ByteArray {
        require(jpeg.size >= 4 && jpeg[0] == MARKER && jpeg[1] == SOI) { "不是 JPEG 数据" }
        if (hasLabel(jpeg)) return jpeg
        val payload = XMP_HEADER.toByteArray(Charsets.US_ASCII) + xmp.toByteArray(Charsets.UTF_8)
        val length = payload.size + 2
        require(length <= 0xFFFF) { "XMP 过长" }
        var pos = 2
        if (jpeg.size >= 6 && jpeg[2] == MARKER && jpeg[3] == APP0) {
            pos = 4 + (((jpeg[4].toInt() and 0xFF) shl 8) or (jpeg[5].toInt() and 0xFF))
            require(pos <= jpeg.size) { "JPEG 段长度错误" }
        }
        val out = ByteArrayOutputStream(jpeg.size + length + 2)
        out.write(jpeg, 0, pos)
        out.write(0xFF)
        out.write(0xE1)
        out.write(length ushr 8)
        out.write(length and 0xFF)
        out.write(payload)
        out.write(jpeg, pos, jpeg.size - pos)
        return out.toByteArray()
    }

    /** 文件开头（各个元数据段所在的位置）是否已有本标识 */
    fun hasLabel(jpeg: ByteArray): Boolean {
        val head = String(jpeg, 0, minOf(jpeg.size, HEAD_BYTES), Charsets.ISO_8859_1)
        return head.contains(NAMESPACE)
    }

    private fun escapeJson(value: String): String = buildString {
        value.forEach { c ->
            when {
                c == '"' -> append("\\\"")
                c == '\\' -> append("\\\\")
                c < ' ' -> append("\\u%04x".format(c.code))
                else -> append(c)
            }
        }
    }

    private fun escapeXml(value: String): String =
        value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private const val MARKER = 0xFF.toByte()
    private const val SOI = 0xD8.toByte()
    private const val APP0 = 0xE0.toByte()
    private const val HEAD_BYTES = 128 * 1024
}
