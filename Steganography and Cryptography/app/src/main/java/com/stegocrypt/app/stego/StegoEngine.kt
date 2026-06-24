package com.stegocrypt.app.stego

import android.graphics.Bitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder

object StegoEngine {
    private const val HEADER_BYTES = 4

    data class Result(
        val bitmap: Bitmap? = null,
        val message: String? = null,
        val error: String? = null
    ) {
        companion object {
            fun bitmap(bmp: Bitmap) = Result(bitmap = bmp)
            fun message(msg: String) = Result(message = msg)
            fun error(err: String) = Result(error = err)
        }
    }

    fun encode(bitmap: Bitmap, data: ByteArray): Result {
        val capacity = (bitmap.width * bitmap.height * 3) / 8
        val totalBytes = HEADER_BYTES + data.size
        if (totalBytes > capacity) {
            return Result.error(
                "Message too large (max ${capacity - HEADER_BYTES} bytes, got ${data.size})"
            )
        }

        val pixels = IntArray(bitmap.width * bitmap.height).also {
            bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        }

        val payload = ByteBuffer.allocate(totalBytes).apply {
            order(ByteOrder.LITTLE_ENDIAN)
            putInt(data.size)
            put(data)
        }.array()

        var bitIdx = 0
        for (byte in payload) {
            for (b in 7 downTo 0) {
                val bit = (byte.toInt() shr b) and 1
                val pixelIdx = bitIdx / 3
                val shift = channelShift(bitIdx % 3)
                pixels[pixelIdx] = pixels[pixelIdx] and (1 shl shift).inv() or (bit shl shift)
                bitIdx++
            }
        }

        return Result.bitmap(bitmap.copy(bitmap.config ?: Bitmap.Config.ARGB_8888, true).also { out ->
            out.setPixels(pixels, 0, out.width, 0, 0, out.width, out.height)
        })
    }

    fun decode(bitmap: Bitmap): ByteArray? {
        val pixels = IntArray(bitmap.width * bitmap.height).also {
            bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        }

        val totalBits = bitmap.width * bitmap.height * 3
        val messageLen = readBits(pixels, 0, 32)
        if (messageLen <= 0 || messageLen > (totalBits / 8) - HEADER_BYTES) return null

        val bytes = ByteArray(messageLen)
        for (i in 0 until messageLen) {
            var byte = 0
            for (b in 0 until 8) {
                val bitIdx = HEADER_BYTES * 8 + i * 8 + b
                val pixelIdx = bitIdx / 3
                val shift = channelShift(bitIdx % 3)
                byte = (byte shl 1) or ((pixels[pixelIdx] shr shift) and 1)
            }
            bytes[i] = byte.toByte()
        }
        return bytes
    }

    private fun readBits(pixels: IntArray, start: Int, count: Int): Int {
        var result = 0
        for (i in 0 until count) {
            val bitIdx = start + i
            val shift = channelShift(bitIdx % 3)
            result = (result shl 1) or ((pixels[bitIdx / 3] shr shift) and 1)
        }
        return result
    }

    private fun channelShift(channel: Int): Int = when (channel) {
        0 -> 16
        1 -> 8
        else -> 0
    }
}
