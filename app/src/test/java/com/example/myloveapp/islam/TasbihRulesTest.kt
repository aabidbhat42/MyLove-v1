package com.example.myloveapp.islam

import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihRulesTest {
    @Test
    fun incrementAddsOneAndDoesNotResetAtTheTarget() {
        val start = session(count = 32, target = 33)
        val reached = TasbihRules.increment(start, now = 100)
        assertEquals(33, reached.count)
        assertEquals(100L, reached.targetReachedAt)
        val past = TasbihRules.increment(reached, now = 110)
        assertEquals(34, past.count)
        assertEquals(100L, past.targetReachedAt)
        assertNull(past.endedAt)
    }

    @Test
    fun undoRemovesOnlyTheLatestIncrement() {
        val counted = TasbihRules.increment(session(count = 0, target = 33), now = 50)
        val once = TasbihRules.undo(counted, now = 60)
        assertEquals(0, once.session.count)
        assertEquals(50L, once.undoneAt)
        assertNull(once.session.lastIncrementAt)
        val twice = TasbihRules.undo(once.session, now = 70)
        assertNull(twice.undoneAt)
        assertEquals(0, twice.session.count)
    }

    @Test
    fun undoClearsTargetReachedWhenTheCountDropsBelowIt() {
        val reached = TasbihRules.increment(session(count = 2, target = 3), now = 10)
        val undone = TasbihRules.undo(reached, now = 20)
        assertEquals(2, undone.session.count)
        assertNull(undone.session.targetReachedAt)
    }

    @Test
    fun resetClosesTheRoundAndOpensZeroWithoutDeletingTheClosedRound() {
        val current = session(count = 5, target = 33).copy(targetReachedAt = 9L)
        val reset = TasbihRules.reset(current, now = 80)
        assertEquals(80L, reset.closed?.endedAt)
        assertEquals(5, reset.closed?.count)
        assertEquals(0, reset.opened.count)
        assertEquals(33, reset.opened.targetCount)
        assertNull(reset.opened.endedAt)
    }

    @Test
    fun resetOfAnUnusedRoundDoesNotCreateHistory() {
        val reset = TasbihRules.reset(session(count = 0, target = 99), now = 80)
        assertNull(reset.closed)
        assertEquals(0, reset.opened.count)
    }

    @Test
    fun customTargetDoesNotChangeTheCount() {
        val changed = TasbihRules.changeTarget(session(count = 10, target = 33), target = 40, now = 15)
        assertEquals(10, changed.count)
        assertEquals(40, changed.targetCount)
        assertNull(changed.targetReachedAt)
        val alreadyThere = TasbihRules.changeTarget(session(count = 10, target = 33), target = 8, now = 16)
        assertEquals(10, alreadyThere.count)
        assertEquals(16L, alreadyThere.targetReachedAt)
    }

    @Test
    fun dayKeyUsesTheGivenTimezone() {
        val utcEvening = 1_735_689_600_000L
        assertEquals("2025-01-01", TasbihRules.dayKey(utcEvening, ZoneId.of("UTC")))
        assertFalse(TasbihRules.validTarget(0))
        assertTrue(TasbihRules.validTarget(33))
        assertTrue(TasbihRules.validTarget(10000))
    }

    private fun session(count: Int, target: Int) = TasbihSessionState(
        id = 1,
        dhikrId = 7,
        count = count,
        targetCount = target,
        startedAt = 1,
        targetReachedAt = null,
        endedAt = null,
        updatedAt = 1,
        lastIncrementAt = if (count == 0) null else 1
    )
}
