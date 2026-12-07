package dev.nyawit.core.ui.designsystem

/**
 * The rows of a list that doesn't show whole: [shown] of them fill its window, each [extra] px
 * taller than the usual row (shorter, when negative), so the window ends on a whole row, never on
 * part of one; [window] px of rows and the gaps between them.
 */
data class RowFit(val shown: Int, val extra: Int, val window: Int)

/**
 * How a list's rows fill [room] px: `null` while all [content] px of them fit. Else the window
 * shows a whole number of rows, the usual row being [row] px with a [gap] after it: the number of
 * rows that need the smallest change, the rows stretched to fill the room or squeezed so one more
 * fits ([rowsShown]), never fewer than [TWO_ROWS] while there are as many.
 */
fun fitRows(room: Int, content: Int, row: Int, gap: Int): RowFit? {
    if (content <= room || row <= 0) return null
    val rows = (content + gap) / (row + gap)
    val shown = maxOf(rowsShown(room + gap, row + gap), minOf(rows, TWO_ROWS))
    val pitch = (room + gap) / shown
    return RowFit(shown, pitch - row - gap, shown * pitch - gap)
}

/**
 * How many rows of [pitch] px fill [room] px best: as many as fit whole, stretched, or one more,
 * squeezed, whichever changes them less as a ratio.
 */
fun rowsShown(room: Int, pitch: Int): Int {
    val whole = room / pitch
    if (whole == 0) return 1
    val squeezedLess = room.toLong() * room >= whole.toLong() * (whole + 1) * pitch * pitch
    return if (squeezedLess) whole + 1 else whole
}

/** A window of this many rows has no room for a row on each side of the focus. */
const val TWO_ROWS = 2
