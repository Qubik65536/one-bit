# What has been tested

Everything below was checked in the official PICO Emulator. One Bit has **not** been tried on a headset or with a real hand.

## Setup

- macOS on Apple Silicon, with Temurin 21.0.12, Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.1.20 and PICO Spatial SDK 6.3.4
- PICO CLI 1.0.0 and PICO Emulator 6.3.0 (API 36), in the emulator's bedroom room

## Results

**Unit tests.** All 8 tests in [LatchTest.kt](../app/src/test/java/top/qubik65536/onebit/logic/LatchTest.kt) pass with `./gradlew testDebugUnitTest`. They check that:

- the latch starts with Q at 0
- Q follows D while E is 1, and holds while E is 0
- Q rises two gate delays after D, and Q̄ falls one delay after that
- every sequence of up to six switch flips settles, with Q̄ the opposite of Q, and Q equal to D whenever E is 1
- a switch change waits until the circuit has settled
- the rule unlocks only after both tasks
- the timing diagram keeps the last 48 gate delays

These tests cover the logic, not the 3D scene.

**The sequence in the scene.** I drove the switches from a terminal with `ocaml scripts/press.ml`.

- With E at 1, flipping D to 1 lit the Q lamp.
- After E went to 0, flipping D back to 0 left Q at 1.
- Both tasks were ticked, and **Show the rule** showed the rule.

**Slow motion.** Sparks ran along each wire that changed. For one gate delay, Q and Q̄ were both 1 while the loop settled, as the simulation predicts.

**Gaze and pinch.** I sent 12 simulated gaze-and-pinch taps with `pico-cli emulator input tap --source eye_hand`, aimed at the 3D toggles and their labels.

- Every tap flipped a switch.
- Repeated taps on the same switch always reached it.
- When I moved to the other switch, the tap reached the one aimed at by the previous tap. The plain 2D labels behaved the same way, so this looks like a quirk of how the emulator simulates input. Until it's tried with a real hand, I can't rule out a problem in the app.

**Relaunch.** After closing and reopening, the app starts with both switches and Q at 0.

**Clean checkout.** A fresh `git clone` builds and passes the tests with the commands in the [README](../README.md#build-and-test). The APK it produced was installed in the emulator and worked.

## Captures

- [media/held.jpg](media/held.jpg): D and E back at 0, Q still 1, and the rule shown
- [media/spark.jpg](media/spark.jpg): slow motion, with sparks running into the loop just after D went to 1
- [media/side.jpg](media/side.jpg): the board from the left, showing its depth
- [media/demo-emulator.mp4](media/demo-emulator.mp4): a 46-second silent recording of the whole sequence in slow motion, ending with a side view

Screenshots were taken with `pico-cli capture screenshot --spatial --size 1920x1080` and the video with `pico-cli capture record`. A plain `pico-cli capture screenshot` can return an old frame.

## Known limitations

- Not tested on a headset or with a real hand.
- The board is placed for someone standing, with eyes about 1.65 m from the floor. Seated, you'll look up at it.
- The APK is a debug build, signed with a local debug key.

## How AI was used

I built One Bit with Claude Code (Claude Opus 5.5). It:

- set up the project
- wrote the latch simulation and its tests
- built the 3D scene and the `press.ml` helper
- ran the emulator checks above and recorded the captures
- drafted these documents

I chose the direction, reviewed the scope and asked for changes along the way.
