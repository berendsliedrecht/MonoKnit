package com.monoapps.monoknit.data

enum class Change { Increase, Decrease, Straight }

/**
 * One part of a pattern. Increase and Decrease change the width by [amount]
 * on the last row of every [every] rows, until the width reaches [target]
 * (when [untilWidth]) or [target] times. Straight knits [target] plain rows.
 */
data class Step(
    val change: Change,
    val amount: Int = 1,
    val every: Int = 2,
    val target: Int = 0,
    val untilWidth: Boolean = true,
)

/** A step laid out on real rows, [firstRow] through [lastRow], starting [startWidth] wide. */
data class Stretch(
    val step: Step,
    val firstRow: Int,
    val rows: Int,
    val startWidth: Int,
    val changes: Int,
) {
    val lastRow: Int get() = firstRow + rows - 1

    /** Width after the first [done] changes; a target width is never overshot. */
    fun widthAfter(done: Int): Int {
        val raw = when (step.change) {
            Change.Straight -> return startWidth
            Change.Increase -> startWidth + done * step.amount
            Change.Decrease -> startWidth - done * step.amount
        }
        return when {
            !step.untilWidth -> raw.coerceAtLeast(0)
            step.change == Change.Increase -> minOf(raw, step.target)
            else -> maxOf(raw, step.target)
        }
    }

    val endWidth: Int get() = widthAfter(changes)

    /** What the step works out to, shown under it in the editor. */
    fun summary(): String = when {
        rows == 0 && step.change == Change.Straight -> "No rows yet"
        rows == 0 -> "Nothing to do from $startWidth wide"
        step.change == Change.Straight -> "Rows $firstRow to $lastRow, $startWidth wide"
        else -> "Rows $firstRow to $lastRow, $startWidth to $endWidth wide"
    }
}

/** Places [steps] one after another from row 1, carrying the width along. */
fun layout(startWidth: Int, steps: List<Step>): List<Stretch> {
    var row = 1
    var width = startWidth
    return steps.map { step ->
        val changes = when {
            step.change == Change.Straight -> 0
            !step.untilWidth -> step.target
            else -> {
                val gap = if (step.change == Change.Increase) step.target - width else width - step.target
                if (gap <= 0) 0 else (gap + step.amount - 1) / step.amount
            }
        }
        val rows = if (step.change == Change.Straight) step.target else changes * step.every
        Stretch(step, row, rows, width, changes).also {
            row += rows
            width = it.endWidth
        }
    }
}

/** What to do on one row. */
data class RowPlan(
    /** Width at the start of the row. */
    val width: Int,
    /** Stitches added (positive) or removed (negative) on this row, 0 to knit it straight. */
    val change: Int,
    /** 1-based number of the step this row belongs to, or null past the end of the pattern. */
    val step: Int?,
    /** The next row after this one with a change, or null when none are left. */
    val nextChangeRow: Int?,
)

data class Project(
    val id: Long,
    val name: String = "",
    /** The row being knitted, starting at 1. */
    val row: Int = 1,
    val startWidth: Int = 0,
    val steps: List<Step> = emptyList(),
    val updatedAt: Long = 0,
) {
    val isEmpty: Boolean get() = name.isBlank() && steps.isEmpty()

    fun plan(): RowPlan {
        val stretches = layout(startWidth, steps)
        val index = stretches.indexOfFirst { row in it.firstRow..it.lastRow }
        if (index < 0) return RowPlan(stretches.lastOrNull()?.endWidth ?: startWidth, 0, null, null)

        val s = stretches[index]
        val inStretch = row - s.firstRow + 1
        val done = if (s.changes == 0) 0 else (inStretch - 1) / s.step.every
        val width = s.widthAfter(done)
        val change = if (s.changes > 0 && inStretch % s.step.every == 0) s.widthAfter(done + 1) - width else 0
        return RowPlan(width, change, index + 1, nextChangeRow(stretches, index))
    }

    private fun nextChangeRow(stretches: List<Stretch>, from: Int): Int? {
        for (s in stretches.drop(from)) {
            if (s.changes == 0) continue
            // Change rows are firstRow + every * n - 1 for n in 1..changes.
            val n = if (row < s.firstRow) 1 else (row - s.firstRow + 1) / s.step.every + 1
            if (n <= s.changes) return s.firstRow + s.step.every * n - 1
        }
        return null
    }
}

/** Parses a number field, falling back to [min] for blank, invalid or too small input. */
fun parseCount(text: String, min: Int = 1): Int = text.trim().toIntOrNull()?.coerceAtLeast(min) ?: min

/** What to do on the row, as the counter's headline. */
fun RowPlan.instruction(): String = when {
    change > 0 -> "Increase $change"
    change < 0 -> "Decrease ${-change}"
    step == null -> "Pattern done"
    else -> "Knit straight"
}

fun RowPlan.widthText(): String =
    if (change == 0) "$width wide" else "$width to ${width + change} wide"

/** Where [row] sits in the pattern, like "Step 2 of 4, next change in 3 rows". */
fun RowPlan.progress(row: Int, stepCount: Int): String {
    val next = nextChangeRow?.let { if (it - row == 1) "next change in 1 row" else "next change in ${it - row} rows" }
    return listOfNotNull(step?.let { "Step $it of $stepCount" }, next)
        .joinToString(", ")
        .replaceFirstChar { it.uppercase() }
}
