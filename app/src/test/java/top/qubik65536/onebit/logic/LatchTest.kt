package top.qubik65536.onebit.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatchTest {
    /** Ticks until the lab has taken every switch change and settled; fails if that takes more than [limit] ticks. */
    private fun settle(lab: Lab, limit: Int = 12): Lab {
        var now = lab
        repeat(limit) {
            if (!now.busy) return now
            now = now.tick()
        }
        assertFalse("still settling after $limit gate delays", now.busy)
        return now
    }

    @Test
    fun startsSettledWithQLow() {
        assertTrue(Latch.START.settled)
        assertFalse(Latch.START[Net.Q])
        assertTrue(Latch.START[Net.NOT_Q])
    }

    @Test
    fun qFollowsDWhileEnabled() {
        var lab = settle(Lab().flipE())
        lab = settle(lab.flipD())
        assertTrue(lab.latch[Net.Q])
        assertFalse(lab.latch[Net.NOT_Q])
        lab = settle(lab.flipD())
        assertFalse(lab.latch[Net.Q])
        assertTrue(lab.latch[Net.NOT_Q])
    }

    @Test
    fun qHoldsWhileDisabled() {
        var lab = settle(settle(Lab().flipE()).flipD())
        lab = settle(lab.flipE())
        lab = settle(lab.flipD())
        assertFalse(lab.latch[Net.D])
        assertTrue("Q keeps the 1 it had", lab.latch[Net.Q])
        lab = settle(lab.flipE())
        assertFalse("enabled again, Q takes D", lab.latch[Net.Q])
    }

    @Test
    fun qRisesTwoGateDelaysAfterDAndNotQOneLater() {
        val enabled = settle(Lab().flipE())
        val driven = enabled.flipD().tick()
        assertTrue(driven.latch[Net.D])
        val one = driven.tick()
        val two = one.tick()
        val three = two.tick()
        assertFalse(one.latch[Net.Q])
        assertTrue(two.latch[Net.Q])
        assertTrue(two.latch[Net.NOT_Q])
        assertFalse(three.latch[Net.NOT_Q])
        assertTrue(three.latch.settled)
    }

    @Test
    fun everySequenceOfFlipsSettlesToAConsistentState() {
        fun explore(lab: Lab, depth: Int) {
            if (depth == 0) return
            for (next in listOf(lab.flipD(), lab.flipE())) {
                val settled = settle(next)
                val l = settled.latch
                assertEquals("Q̄ is the complement of Q", !l[Net.Q], l[Net.NOT_Q])
                if (l[Net.E]) assertEquals("enabled, Q equals D", l[Net.D], l[Net.Q])
                explore(settled, depth - 1)
            }
        }
        explore(Lab(), 6)
    }

    @Test
    fun aSwitchChangeWaitsUntilTheCircuitHasSettled() {
        val moving = settle(Lab().flipE()).flipD().tick()
        assertFalse(moving.latch.settled)
        val waiting = moving.flipE().tick()
        assertTrue("E is still high while the loop settles", waiting.latch[Net.E])
        assertFalse(settle(waiting).latch[Net.E])
    }

    @Test
    fun theRuleUnlocksAfterFollowingAndHolding() {
        var lab = settle(settle(Lab().flipE()).flipD())
        assertTrue(lab.followed)
        assertFalse(lab.showRule().ruleShown)
        lab = settle(settle(lab.flipE()).flipD())
        assertTrue(lab.held)
        assertTrue(lab.showRule().ruleShown)
        assertEquals(Lab(), lab.showRule().startOver())
    }

    @Test
    fun theHistoryKeepsTheLastGateDelays() {
        var lab = Lab()
        repeat(Lab.HISTORY + 5) { lab = lab.tick() }
        assertEquals(Lab.HISTORY, lab.history.size)
    }
}
