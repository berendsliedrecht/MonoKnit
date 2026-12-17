package com.monoapps.monoknit

import com.monoapps.monoknit.data.Change
import com.monoapps.monoknit.data.Project
import com.monoapps.monoknit.data.Step
import com.monoapps.monoknit.data.decodeProjects
import com.monoapps.monoknit.data.encodeProjects
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectsStoreTest {

    @Test
    fun roundTripsProjectsWithSteps() {
        val projects = listOf(
            Project(
                id = 2,
                name = "Shawl \"blue\"",
                row = 42,
                startWidth = 2,
                steps = listOf(
                    Step(Change.Increase, amount = 1, every = 2, target = 16),
                    Step(Change.Decrease, amount = 2, every = 40, target = 3, untilWidth = false),
                    Step(Change.Straight, target = 230),
                ),
                updatedAt = 1_700_000_000_000,
            ),
            Project(id = 1, name = "Scarf"),
        )
        assertEquals(projects, decodeProjects(encodeProjects(projects)))
    }

    @Test
    fun missingFieldsGetSafeDefaults() {
        val decoded = decodeProjects("""[{"id":3,"steps":[{"change":"Wobble","every":0}]}]""").single()
        assertEquals(1, decoded.row)
        assertEquals(0, decoded.startWidth)
        assertEquals(Step(Change.Straight, amount = 1, every = 1, target = 0), decoded.steps.single())
    }
}
