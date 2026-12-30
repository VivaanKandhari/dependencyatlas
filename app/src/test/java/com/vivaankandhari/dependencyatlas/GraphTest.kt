package com.vivaankandhari.dependencyatlas

import org.junit.Assert.*
import org.junit.Test

class GraphTest {
    @Test fun knownParallelSchedule() {
        val s = schedule(tasks)
        assertEquals(mapOf("spec" to 10, "schema" to 25, "model" to 55, "ui" to 30, "integration" to 70, "test" to 90), s.finish)
        assertEquals(listOf("spec", "schema", "model", "integration", "test"), s.critical)
    }
    @Test fun inputOrderingDoesNotChangeFinish() { assertEquals(schedule(tasks).finish, schedule(tasks.reversed()).finish) }
    @Test fun emptyGraphHasNoPath() { assertEquals(Schedule(emptyMap(), emptyList()), schedule(emptyList())) }
    @Test(expected = IllegalArgumentException::class) fun cycleRejected() { schedule(listOf(Task("a", "A", 1, listOf("b")), Task("b", "B", 1, listOf("a")))) }
    @Test(expected = IllegalArgumentException::class) fun missingDependencyRejected() { schedule(listOf(Task("a", "A", 1, listOf("missing")))) }
    @Test(expected = IllegalArgumentException::class) fun duplicateIdRejected() { schedule(listOf(Task("a", "A", 1, emptyList()), Task("a", "B", 1, emptyList()))) }
    @Test(expected = IllegalArgumentException::class) fun nonpositiveDurationRejected() { schedule(listOf(Task("a", "A", 0, emptyList()))) }
    @Test(expected = IllegalArgumentException::class) fun cumulativeOverflowRejected() { schedule(listOf(Task("a", "A", Int.MAX_VALUE, emptyList()), Task("b", "B", 1, listOf("a")))) }
    @Test fun parallelSlackIs25() { assertEquals(25, schedule(tasks).slack.getValue("ui")) }
    @Test fun perturbationSwitchesCriticalBranch() { val s = schedule(tasks.map { if (it.id == "ui") it.copy(minutes = 60) else it }); assertEquals(105, s.makespan); assertEquals(0, s.slack.getValue("ui")); assertEquals(15, s.slack.getValue("model")) }
    @Test fun tieHasTwoCriticalBranches() { assertTrue(schedule(tasks.map { if (it.id == "ui") it.copy(minutes = 45) else it }).slack.values.all { it == 0 }) }
    @Test fun diagnosticReturnsFullFeedbackComponent() { assertEquals(listOf(listOf("integration", "model", "schema", "spec", "test", "ui")), analyzeGraph(tasks.map { if (it.id == "spec") it.copy(requires = listOf("test")) else it }).cycles) }
    @Test fun disconnectedCycleReported() { val x = listOf(Task("x", "X", 1, listOf("x"))) + tasks; assertEquals(listOf(listOf("x")), analyzeGraph(x).cycles) }
}
