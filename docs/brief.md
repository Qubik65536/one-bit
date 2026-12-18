# One Bit brief

## Goal

[One Bit's goal](../README.md#goal) is to let someone see how a circuit stores one bit, using a small hands-on spatial experiment. The user wants a polished second hackathon project developed mostly independently. Keep public claims as small as the verified result, following [the README guidelines](../AGENTS.md#keep-the-readme-ready-to-share).

## Pad Zero background

One Bit is the user's second project for this competition. Pad Zero is the primary entry, a spatial engineering sandbox. Pad Zero puts a miniature rocket test site on a real table in PICO OS 6. Users can walk into the scene at full scale, change a simulated condition and compare what they see inside the model with live telemetry.

Both projects make invisible engineering concepts tangible. The two projects serve different purposes. Pad Zero rewards sustained experimentation with a complex simulation. One Bit should give someone a discovery they can explain in one sentence after a few pinches. Prioritize a clear interaction, a reproducible build and a good demonstration over adding more circuits.

The user values technical accuracy, deliberate visual design, clear typography, meaningful interactions and honest documentation. If the sibling checkout exists, treat `../pad-zero/` as an optional read-only reference. One Bit must build from a clean checkout without it.

## Design

One Bit is a gated D latch built from five NAND gates, mounted on a circuit board in front of the user.

- **The circuit.** One NAND gate with both inputs tied to D makes D̄. Two NAND gates make the active-low set and reset lines S̄ and R̄ from D, D̄ and the enable input E. Two cross-coupled NAND gates make Q and Q̄. The netlist is in [Latch.kt](../app/src/main/java/top/qubik65536/onebit/logic/Latch.kt).
- **Timing.** The simulation is unit-delay: in each gate delay, every gate sets its output from the levels its inputs had in the delay before. A switch change waits until the circuit has settled, one input per delay. Without that, changing E while the loop is still settling could leave the loop oscillating, which is a real hazard in hardware as well. One gate delay lasts 250 ms, or 900 ms in slow motion.
- **The discovery.** With E at 1, Q follows D. With E at 0, flipping D leaves Q unchanged, so the loop is holding a bit. When the user has seen both, the guide can reveal the rule.
- **The look.** The scene is built entirely in code, with no imported models or textures:
  - extruded NAND gate bodies on steel posts, over a board with a lit edge
  - panel-mount toggle switches with steel levers
  - output lamps that glow
  - wires that brighten and thicken at 1
  - sparks that travel along every wire whose level changes
- **Depth.** The feedback wires leave the circuit's plane: Q's loop comes towards the user and Q̄'s goes back towards the board.
- **Levels without colour.** Each level is shown by brightness, thickness, lever position and a 0 or 1 in text, never by colour alone.

## Ideas for later

These are optional and must stay out of public feature descriptions until they are implemented and verified:

- an edge-triggered D flip-flop built from two latches
- a register of several bits
- placing the board on a real table
- grabbing and moving the board

## Competition context

The user relayed this guidance from the organizer for the second project:

> Doesn't need to be finished, a started project with a few commits is enough. Describe what you've built so far, not the final idea.

Aim for more polish than that minimum. Check the [official rules](https://pico-space-program.devpost.com/rules) separately before a judged submission. Keep the entry distinct from Pad Zero.

### What counts as progress

Describe the latest working increment and link its commit. If the logic runs in tests but something is unchecked in the scene, report the test result and its limits. Use the [README layout](../AGENTS.md#readme-layout) to grow the public page as evidence becomes available.

For formal judging, the [official rules, sections 1 and 4](https://pico-space-program.devpost.com/rules) require a working spatial app that installs reliably and behaves as shown. The organizer’s message above concerns progress. It does not establish a waiver of the judged submission requirements.

### Event and track

[Build with AI — PICO Space Program](https://pico-space-program.devpost.com/) is a spatial app competition. The submission window runs from November 18, 2026 at 6 a.m. to **February 1, 2027 at noon Pacific**. Recheck the rules before delivery.

- The intended Android track uses Kotlin and the PICO Spatial SDK. The official emulator is an accepted test and capture environment. The other track covers Unity and other supported game engines.
- Up to five substantially different entries are allowed. One Bit focuses on discovering how a circuit stores a bit through direct manipulation. Its audience, interaction and demo should stand on their own.
- AI-assisted development is encouraged. The Android track does not require an in-app model. Agentic Workflow is a possible optional category if the work demonstrates it. No bonus category has been selected.

### What judges see

[Section 6](https://pico-space-program.devpost.com/rules) weights the four criteria equally. Judges may rely on the submission materials alone. Use these questions to review the build.

| Criterion | Weight | One Bit review question |
| --- | ---: | --- |
| Innovation and creativity | 25% | What does the arrangement in space help someone notice? |
| Spatial experience design | 25% | Can a newcomer find both switches and see Q while changing either one? |
| Technical implementation | 25% | After a fresh launch, does the latch follow and hold in the scene as well as in tests? |
| Polish and presentation | 25% | Can a viewer follow one change and its result in a short, muted recording? |

### Formal submission checklist

Use this at delivery. Keep it out of the day-one README. See [sections 4 and 5](https://pico-space-program.devpost.com/rules) for the full conditions.

- Provide a GitHub repository with source, assets, tested build instructions and licensing visible in About. If private, give @picospaceprogram-judge read access by the deadline.
- Supply an installable APK and testing instructions. Ensure judges can use the whole app freely. Keep the repository and APK accessible and unchanged through the winner announcement, subject to the rules’ exceptions. Check submission status before pushing further changes.
- Write the English description with inspiration, what was built, how, the track and selected categories. Identify AI tools and models used and their roles. Clearly separate requested future plans from demonstrated behavior.
- Link a public YouTube demo with actual headset or official emulator footage. Aim for under three minutes. Avoid third-party branding and unlicensed material. For either AI award, explain the agent’s development role in the video and retain supporting records privately.
