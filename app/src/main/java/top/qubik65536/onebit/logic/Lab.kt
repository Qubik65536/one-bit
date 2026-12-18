package top.qubik65536.onebit.logic

/** The inputs and the output at one gate delay, for the timing diagram. */
data class Sample(val d: Boolean, val e: Boolean, val q: Boolean)

/**
 * The experiment: the latch, the switch positions the user asked for and what they have found out.
 *
 * A switch moves at once, but the circuit takes its new input only when it has settled, one input per gate delay.
 * Real circuits need the same care: changing an input while the loop is still settling can leave it undecided.
 */
data class Lab(
    val latch: Latch = Latch.START,
    val wantD: Boolean = false,
    val wantE: Boolean = false,
    val history: List<Sample> = emptyList(),
    /** Q changed while E was 1: the user has seen Q follow D. */
    val followed: Boolean = false,
    /** Settled with E at 0 and D different from Q: the user has seen the latch hold. */
    val held: Boolean = false,
    val ruleShown: Boolean = false,
) {
    val bothFound: Boolean
        get() = followed && held

    /** True while the circuit is settling or still has a switch change to take. */
    val busy: Boolean
        get() = !latch.settled || wantD != latch[Net.D] || wantE != latch[Net.E]

    fun flipD(): Lab = copy(wantD = !wantD)

    fun flipE(): Lab = copy(wantE = !wantE)

    /** One gate delay. */
    fun tick(): Lab {
        val next =
            when {
                !latch.settled -> latch.step()
                wantD != latch[Net.D] -> latch.drive(Net.D, wantD)
                wantE != latch[Net.E] -> latch.drive(Net.E, wantE)
                else -> latch
            }
        return copy(
            latch = next,
            history = (history + Sample(next[Net.D], next[Net.E], next[Net.Q])).takeLast(HISTORY),
            followed = followed || (next[Net.E] && next[Net.Q] != latch[Net.Q]),
            held = held || (next.settled && !next[Net.E] && next[Net.D] != next[Net.Q]),
        )
    }

    fun showRule(): Lab = if (bothFound) copy(ruleShown = true) else this

    fun startOver(): Lab = Lab()

    companion object {
        /** Gate delays kept for the timing diagram. */
        const val HISTORY = 48
    }
}
