package top.qubik65536.onebit.logic

/** Exclusive OR: true when exactly one of the two inputs is true. */
fun exclusiveOr(a: Boolean, b: Boolean): Boolean = a != b

/** One position of the two switches. The light is wired as exclusive OR. */
data class Inputs(val left: Boolean, val right: Boolean) {
    val light: Boolean
        get() = exclusiveOr(left, right)

    companion object {
        /** Every position, in the order the card lists them. */
        val ALL = listOf(Inputs(false, false), Inputs(true, false), Inputs(false, true), Inputs(true, true))
    }
}

/**
 * The bench: two switches, the light they drive and the positions the user has seen. It starts with both switches off,
 * which counts as seen. The rule can be shown once every position has been seen.
 */
data class Bench(
    val left: Boolean = false,
    val right: Boolean = false,
    val seen: Set<Inputs> = setOf(Inputs(false, false)),
    val ruleShown: Boolean = false,
) {
    val inputs: Inputs
        get() = Inputs(left, right)

    val light: Boolean
        get() = inputs.light

    val allSeen: Boolean
        get() = seen.containsAll(Inputs.ALL)

    private fun see(): Bench = copy(seen = seen + inputs)

    fun flipLeft(): Bench = copy(left = !left).see()

    fun flipRight(): Bench = copy(right = !right).see()

    fun showRule(): Bench = if (allSeen) copy(ruleShown = true) else this

    fun startOver(): Bench = Bench()
}
