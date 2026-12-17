package com.monoapps.monoknit

import com.monoapps.monoknit.data.Change
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.data.RowPlan
import com.monoapps.monoknit.data.Step
import com.monoapps.monoknit.data.instruction
import com.monoapps.monoknit.data.layout
import com.monoapps.monoknit.data.parseCount
import com.monoapps.monoknit.data.progress
import com.monoapps.monoknit.data.widthText
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternTest {

    // Start at 2, increase every other row until 16, decrease 2 every 40 rows
    // until 8, 230 rows straight, then decrease 2 every other row until 2.
    private val steps = listOf(
        Step(Change.Increase, amount = 1, every = 2, target = 16),
        Step(Change.Decrease, amount = 2, every = 40, target = 8),
        Step(Change.Straight, target = 230),
        Step(Change.Decrease, amount = 2, every = 2, target = 2),
    )

    private fun at(row: Int) = Project(1, row = row, startWidth = 2, steps = steps).plan()

    @Test
    fun layoutPlacesStepsBackToBack() {
        val stretches = layout(2, steps)
        assertEquals(listOf(1, 29, 189, 419), stretches.map { it.firstRow })
        assertEquals(listOf(28, 188, 418, 424), stretches.map { it.lastRow })
        assertEquals(listOf(16, 8, 8, 2), stretches.map { it.endWidth })
    }

    @Test
    fun firstRowKnitsStraight() = assertEquals(RowPlan(2, 0, 1, 2), at(1))

    @Test
    fun changeFallsOnLastRowOfEachBlock() {
        assertEquals(RowPlan(2, 1, 1, 4), at(2))
        assertEquals(RowPlan(3, 0, 1, 4), at(3))
    }

    @Test
    fun lastIncreaseReachesTarget() = assertEquals(RowPlan(15, 1, 1, 68), at(28))

    @Test
    fun nextStepStartsAtTargetWidth() = assertEquals(RowPlan(16, 0, 2, 68), at(29))

    @Test
    fun decreaseEveryFortyRows() {
        assertEquals(RowPlan(16, 0, 2, 68), at(67))
        assertEquals(RowPlan(16, -2, 2, 108), at(68))
        assertEquals(RowPlan(10, -2, 2, 420), at(188))
    }

    @Test
    fun straightStretchPointsAtNextChange() = assertEquals(RowPlan(8, 0, 3, 420), at(189))

    @Test
    fun finalDecreases() {
        assertEquals(RowPlan(8, -2, 4, 422), at(420))
        assertEquals(RowPlan(4, -2, 4, null), at(424))
    }

    @Test
    fun pastTheEndIsDone() = assertEquals(RowPlan(2, 0, null, null), at(425))

    @Test
    fun lastChangeIsTrimmedToHitTarget() {
        val plan = Project(1, row = 6, startWidth = 3, steps = listOf(Step(Change.Increase, 2, 2, 8))).plan()
        assertEquals(RowPlan(7, 1, 1, null), plan)
    }

    @Test
    fun timesEndsAfterThatManyChanges() {
        val stretch = layout(10, listOf(Step(Change.Decrease, 1, 3, 2, untilWidth = false))).single()
        assertEquals(6, stretch.rows)
        assertEquals(8, stretch.endWidth)
    }

    @Test
    fun targetInWrongDirectionTakesNoRows() {
        val stretches = layout(10, listOf(Step(Change.Increase, 1, 2, 5), Step(Change.Straight, target = 4)))
        assertEquals(0, stretches[0].rows)
        assertEquals(1, stretches[1].firstRow)
        assertEquals("Nothing to do from 10 wide", stretches[0].summary())
    }

    @Test
    fun summaries() {
        val stretches = layout(2, steps)
        assertEquals("Rows 1 to 28, 2 to 16 wide", stretches[0].summary())
        assertEquals("Rows 189 to 418, 8 wide", stretches[2].summary())
        assertEquals("No rows yet", layout(2, listOf(Step(Change.Straight))).single().summary())
    }

    @Test
    fun noStepsKeepsStartWidth() =
        assertEquals(RowPlan(5, 0, null, null), Project(1, row = 9, startWidth = 5).plan())

    @Test
    fun instructionTexts() {
        assertEquals("Increase 1", at(2).instruction())
        assertEquals("Decrease 2", at(68).instruction())
        assertEquals("Knit straight", at(3).instruction())
        assertEquals("Pattern done", at(425).instruction())
    }

    @Test
    fun widthTexts() {
        assertEquals("2 wide", at(1).widthText())
        assertEquals("16 to 14 wide", at(68).widthText())
    }

    @Test
    fun progressTexts() {
        assertEquals("Step 2 of 4, next change in 39 rows", at(29).progress(29, 4))
        assertEquals("Step 2 of 4, next change in 1 row", at(67).progress(67, 4))
        assertEquals("Step 4 of 4", at(424).progress(424, 4))
        assertEquals("", at(425).progress(425, 4))
    }

    @Test
    fun parseCountFallsBackToMinimum() {
        assertEquals(7, parseCount(" 7 "))
        assertEquals(1, parseCount(""))
        assertEquals(0, parseCount("", min = 0))
        assertEquals(1, parseCount("abc"))
    }
}
