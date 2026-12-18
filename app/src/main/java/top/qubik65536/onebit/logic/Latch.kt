package top.qubik65536.onebit.logic

/**
 * The nets of a gated D latch built from five NAND gates. D and E are the inputs; the rest are gate outputs.
 * S̄ and R̄ are the active-low set and reset lines, and Q̄ is the complement of Q.
 */
enum class Net(val label: String) {
    D("D"),
    E("E"),
    NOT_D("D̄"),
    S("S̄"),
    R("R̄"),
    Q("Q"),
    NOT_Q("Q̄"),
}

/** A two-input NAND gate: [out] is low only while [a] and [b] are both high. */
data class Nand(val out: Net, val a: Net, val b: Net)

/**
 * The wiring. The first gate has both inputs tied to D, so it inverts D. The last two gates feed each other: that loop
 * is what holds the bit.
 */
val GATES =
    listOf(
        Nand(Net.NOT_D, Net.D, Net.D),
        Nand(Net.S, Net.D, Net.E),
        Nand(Net.R, Net.E, Net.NOT_D),
        Nand(Net.Q, Net.S, Net.NOT_Q),
        Nand(Net.NOT_Q, Net.Q, Net.R),
    )

/**
 * The level of every net at one moment. [step] advances one gate delay: every gate sets its output from the levels
 * its inputs had at the moment before, all at once.
 */
data class Latch(val levels: Map<Net, Boolean>) {
    operator fun get(net: Net): Boolean = levels.getValue(net)

    /** Drives input [net] (D or E) to [level]. */
    fun drive(net: Net, level: Boolean): Latch {
        require(net == Net.D || net == Net.E) { "only D and E are inputs" }
        return copy(levels = levels + (net to level))
    }

    fun step(): Latch = copy(levels = levels + GATES.associate { it.out to !(this[it.a] && this[it.b]) })

    /** True when another gate delay would change nothing. */
    val settled: Boolean
        get() = step() == this

    companion object {
        /** Both inputs low and Q low, which is already settled. */
        val START = Latch(Net.entries.associateWith { it in setOf(Net.NOT_D, Net.S, Net.R, Net.NOT_Q) })
    }
}
