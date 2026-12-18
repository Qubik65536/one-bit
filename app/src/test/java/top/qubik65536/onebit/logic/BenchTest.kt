package top.qubik65536.onebit.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BenchTest {
    @Test
    fun exclusiveOrForAllFourInputPairs() {
        assertFalse(exclusiveOr(false, false))
        assertTrue(exclusiveOr(true, false))
        assertTrue(exclusiveOr(false, true))
        assertFalse(exclusiveOr(true, true))
    }

    @Test
    fun lightFollowsTheSwitchesThroughTheDemoSequence() {
        var bench = Bench()
        assertFalse("both off: dark", bench.light)
        bench = bench.flipLeft()
        assertTrue("left on: lit", bench.light)
        bench = bench.flipRight()
        assertFalse("both on: dark", bench.light)
        bench = bench.flipLeft()
        assertTrue("right on: lit", bench.light)
        bench = bench.flipRight()
        assertFalse("both off again: dark", bench.light)
        assertTrue(bench.allSeen)
    }

    @Test
    fun ruleStaysHiddenUntilEveryPositionIsSeen() {
        var bench = Bench().flipLeft().flipRight()
        assertEquals(3, bench.seen.size)
        assertFalse(bench.showRule().ruleShown)
        bench = bench.flipLeft()
        assertTrue(bench.allSeen)
        assertTrue(bench.showRule().ruleShown)
    }

    @Test
    fun startOverTurnsBothSwitchesOffAndForgetsWhatWasSeen() {
        val bench = Bench().flipLeft().flipRight().flipLeft().showRule().startOver()
        assertEquals(Bench(), bench)
        assertFalse(bench.light)
    }
}
