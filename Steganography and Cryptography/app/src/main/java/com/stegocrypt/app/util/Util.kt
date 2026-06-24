package com.stegocrypt.app.util

import android.util.Log

object L {
    enum class Level { DEBUG, INFO, WARN, ERROR }
    private var level = Level.INFO

    fun setLevel(l: Level) { level = l }

    fun d(tag: String, msg: () -> String) {
        if (level <= Level.DEBUG) Log.d(tag, msg())
    }

    fun i(tag: String, msg: () -> String) {
        if (level <= Level.INFO) Log.i(tag, msg())
    }

    fun w(tag: String, msg: () -> String) {
        if (level <= Level.WARN) Log.w(tag, msg())
    }

    fun e(tag: String, msg: () -> String, thr: Throwable? = null) {
        if (level <= Level.ERROR) Log.e(tag, msg(), thr)
    }
}

object Bytes {
    fun toHex(data: ByteArray): String = data.joinToString("") { "%02x".format(it) }

    fun fromHex(hex: String): ByteArray {
        val len = hex.length / 2
        return ByteArray(len) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }
}
