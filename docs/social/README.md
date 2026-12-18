# Announcing One Bit (2026-12-17)

One Bit is my second project for the PICO Space Program, alongside my main entry, Pad Zero. Nothing here is posted automatically.

The four cards are 1600 × 900. The three screenshots are real captures from the PICO Emulator 6.3, and each card says so.

| Card | Shows |
| --- | --- |
| [1-one-bit.png](1-one-bit.png) | The board after the latch has stored a 1: E and D are back at 0, but Q is still lit |
| [2-signals.png](2-signals.png) | Slow motion, just after D went to 1: sparks run into the loop, and Q and Q̄ are both briefly 1 while it settles |
| [3-loop.png](3-loop.png) | The board from the side, where the feedback wires stand out in depth |
| [4-roadmap.png](4-roadmap.png) | The five stages from one bit to a tiny computer, with stage one marked built and the rest planned |

For a single image, use card 1. For a set, use cards 1, 2 and 4.

## Short (X, Bluesky, Threads)

299 characters on X, counting the link as 23.

> My second project for the #PICOSpaceProgram just got verified 🚀
> 
> One Bit: build a computer from logic gates, one bit at a time, in PICO spatial space.
> 
> Stage one works: five NAND gates on a 3D circuit board that remember one bit.
> 
> Building it for PICO with AI. Follow along: https://github.com/Qubik65536/one-bit

## Long (LinkedIn, Devpost update)

> **One Bit: a computer from logic gates, one bit at a time** 🚀
>
> My second project for the PICO Space Program "Build with AI" competition just got verified. My main entry is still Pad Zero, a rocket engine test stand on your table. One Bit is a smaller side project with a big goal: build a working computer out of logic gates, stage by stage, in the space around you.
>
> Stage one is working in the PICO Emulator:
> • A gated D latch made of five NAND gates, mounted on a 3D circuit board.
> • Flip the D and E toggle switches and watch the signals travel: wires light up, sparks run along every wire that changes, and a timing diagram plots each gate delay.
> • Set E to 1 and Q follows D. Set E to 0 and Q holds its value. That loop of two gates is memory.
>
> Next on the roadmap: a clock, a register, an adder and, eventually, a tiny computer that runs a program, laid out so that you can walk up to any block and open it down to its gates.
>
> I'm building it with Claude Code. I set the direction and review each stage, and the agent writes the Kotlin, runs the PICO emulator and checks the results.
>
> Follow along: https://github.com/Qubik65536/one-bit
>
> #PICOSpaceProgram #XR #DigitalLogic #AI

## Before posting

- So far it has been tested only in the PICO Emulator, not on a headset. Keep any added wording to that.
- Stages two to five are planned. The roadmap card and the long post say so; keep it that way if you edit them.
