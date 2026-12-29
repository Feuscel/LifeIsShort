package dev.feuscel.lifeisshort

/** Relative positions only. Never read or retain the contents of the reply field. */
internal class TikTokDmLayout(private val width: Int, private val height: Int) {
    private val rows = mutableListOf<Int>()
    private val reactions = mutableListOf<Int>()
    private var reply = false
    private var topLeft = false
    private var topRight = false

    fun observe(x: Int, y: Int, w: Int, h: Int) {
        if (w <= 0 || h <= 0 || width <= 0 || height <= 0) return
        val cx = x * 100 / width
        val cy = y * 100 / height
        val wide = w * 100 / width
        val tall = h * 100 / height
        if (cy in 90..99 && cx in 15..41 && wide in 30..70 && tall in 2..10) reply = true
        if (wide !in 3..22 || tall !in 1..10) return
        when {
            cy in 0..15 && cx in 0..14 -> topLeft = true
            cy in 0..15 && cx in 85..99 -> topRight = true
            cy in 90..99 && cx in 54..99 && reactions.none { kotlin.math.abs(it - cx) < 7 } ->
                reactions.add(cx)
            cy in 35..89 && cx in 85..99 && rows.none { kotlin.math.abs(it - cy) < 5 } ->
                rows.add(cy)
        }
    }

    val replyBar get() = reply && reactions.size >= 2
    val hasHeader get() = topLeft && topRight
    val actionColumn get() = rows.size >= 3 && rows.max() - rows.min() >= 11
    val sharedViewer get() = hasHeader && replyBar && actionColumn
}
