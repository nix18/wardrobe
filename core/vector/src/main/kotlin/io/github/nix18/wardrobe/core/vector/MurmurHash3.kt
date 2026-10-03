package io.github.nix18.wardrobe.core.vector

/** MurmurHash3 x86 32 位实现（与平台无关、结果稳定，适合持久化的特征哈希） */
object MurmurHash3 {

    fun hash32(data: ByteArray, seed: Int): Int {
        val c1 = -0x3361d2af
        val c2 = 0x1b873593
        var h1 = seed
        val roundedEnd = data.size and 0x3.inv()

        var i = 0
        while (i < roundedEnd) {
            var k1 = (data[i].toInt() and 0xff) or
                ((data[i + 1].toInt() and 0xff) shl 8) or
                ((data[i + 2].toInt() and 0xff) shl 16) or
                (data[i + 3].toInt() shl 24)
            k1 *= c1
            k1 = Integer.rotateLeft(k1, 15)
            k1 *= c2
            h1 = h1 xor k1
            h1 = Integer.rotateLeft(h1, 13)
            h1 = h1 * 5 + -0x19ab949c
            i += 4
        }

        var k1 = 0
        val tail = data.size and 0x03
        if (tail == 3) k1 = (data[roundedEnd + 2].toInt() and 0xff) shl 16
        if (tail >= 2) k1 = k1 or ((data[roundedEnd + 1].toInt() and 0xff) shl 8)
        if (tail >= 1) {
            k1 = k1 or (data[roundedEnd].toInt() and 0xff)
            k1 *= c1
            k1 = Integer.rotateLeft(k1, 15)
            k1 *= c2
            h1 = h1 xor k1
        }

        h1 = h1 xor data.size
        h1 = h1 xor (h1 ushr 16)
        h1 *= -0x7a143595
        h1 = h1 xor (h1 ushr 13)
        h1 *= -0x3d4d51cb
        h1 = h1 xor (h1 ushr 16)
        return h1
    }
}
