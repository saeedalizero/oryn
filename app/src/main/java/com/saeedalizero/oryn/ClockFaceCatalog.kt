package com.saeedalizero.oryn

/** The 114 screens in the supplied HTML reference: 108 digital compositions and 6 analog faces. */
object ClockFaceCatalog {
    const val WATCH_FACE_COUNT = 114
    const val DIGITAL_FACE_COUNT = 108
    const val LAYOUT_COUNT = 18

    fun isAnalog(page: Int): Boolean = page in DIGITAL_FACE_COUNT until WATCH_FACE_COUNT

    fun layoutIndex(page: Int): Int = if (isAnalog(page)) page - DIGITAL_FACE_COUNT else page % LAYOUT_COUNT

    fun styleIndex(page: Int): Int =
        if (isAnalog(page)) 0 else (layoutIndex(page) + page / LAYOUT_COUNT) % 6

    fun paletteIndex(page: Int): Int =
        if (isAnalog(page)) (page - DIGITAL_FACE_COUNT) * 2 + 1
        else (layoutIndex(page) + styleIndex(page) * 5) % 12
}
