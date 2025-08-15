package com.poker.memory

fun Long.byteToMbStr(): String {
    return "${this / 1024 / 1024} M"
}

fun Long.kbToMbStr(): String {
    return "${this / 1024} M"
}