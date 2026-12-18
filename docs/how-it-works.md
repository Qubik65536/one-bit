# How One Bit works

One Bit puts a small memory circuit in front of you and lets you run it by hand. Everything you see is driven by a gate-level simulation, so the sparks, wires and lamps show what the circuit is actually doing.

## The circuit

The board carries a **gated D latch**, one of the simplest circuits that can store a bit. It is built from five NAND gates:

1. One gate has both inputs tied to **D**, so it inverts D to make **D̄**.
2. Two gates combine D, D̄ and the enable input **E** into **S̄** and **R̄**, the active-low set and reset lines. While E is 0, both stay at 1 and the rest of the circuit is left alone.
3. Two gates are cross-coupled: each one's output feeds the other's input. They produce **Q** and its complement **Q̄**. This loop is what holds the bit.

The wiring is written out in [Latch.kt](../app/src/main/java/top/qubik65536/onebit/logic/Latch.kt).

## What you can discover

- With **E at 1**, Q follows D. Flip D and, two gate delays later, Q matches it.
- With **E at 0**, flipping D does nothing to Q. The loop keeps whatever value Q had when E went to 0.

That is the whole idea of memory: the circuit's output depends on what happened earlier, not just on its inputs now. The guide under the board asks you to try both cases, then offers to show the rule.

## Timing

The simulation runs in steps of one **gate delay**. In each step, every gate sets its output from the values its inputs had in the step before. This is why a change spreads through the circuit one gate at a time, and why the timing diagram shows Q changing a little after D.

The model also shows a real effect. When the latch switches, Q and Q̄ are both briefly 1 before the loop settles. In slow motion, you can see that moment on the lamps.

The switches take effect only once the circuit has settled, one switch change per gate delay. Changing an input while the loop is still settling can leave a real latch oscillating, and the simulation avoids that in the same way that careful hardware designs do.

One gate delay lasts 250 ms normally, or 900 ms in slow motion.

## What you see

The whole scene is built from shapes generated in code. There are no imported models or textures.

- **Gates:** solid bodies shaped like the NAND symbol: a D with a small bead for the NOT. They stand on steel posts above a dark circuit board with a lit edge.
- **Switches:** panel-mount toggles with steel levers. Up is 1 and down is 0. Pinch the toggle or the label beside it to flip it.
- **Wires:** at 1 a wire is bright and thick, and at 0 it is dark and thin. Whenever a wire changes, a spark runs along it.
- **Labels:** small tags name the inner signals (D̄, S̄, R̄) and show their values.
- **Lamps:** a lamp glows on Q and another on Q̄.
- **Depth:** the two feedback wires leave the flat plane of the circuit. Q's loop comes towards you and Q̄'s goes back towards the board, so the loop that stores the bit stands out when you look from the side.
- **Timing diagram:** plots D, E and Q, one column per gate delay, like a logic analyser.

Every value is shown by brightness, thickness, lever position or a 0 or 1 in text, so none of it depends on colour alone.

## Possible next steps

None of these exist yet:

- an edge-triggered D flip-flop built from two latches
- a register that stores several bits
- placing the board on a real table, or grabbing and moving it
