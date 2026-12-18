# Evidence

Everything here was checked in the official PICO Emulator, not on a headset.

## Environment

- macOS on Apple Silicon, with Temurin 21.0.12, Gradle 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.1.20 and PICO Spatial SDK 6.3.4
- PICO CLI 1.0.0 and PICO Emulator 6.3.0 (API 36), using the emulator's bedroom room

## Checks

| Check | Outcome |
| --- | --- |
| `./gradlew testDebugUnitTest` | 8 of 8 tests in [LatchTest.kt](../app/src/test/java/top/qubik65536/onebit/logic/LatchTest.kt) pass. They cover: the start state; Q following D while E is 1; Q holding while E is 0; Q rising two gate delays after D and Q̄ falling one delay later; every sequence of up to six switch flips settling, with Q̄ equal to not Q and, while E is 1, Q equal to D; a switch change waiting for the circuit to settle; when the rule unlocks; the timing history |
| The discovery sequence in the scene | Driven with `ocaml scripts/press.ml`. E to 1, then D to 1: Q lit. E to 0, then D to 0: Q stayed 1, so the bit was held. Both tasks were ticked, and Show the rule revealed the rule |
| Slow motion | Sparks travel along each wire that changes. Q and Q̄ were both 1 for one gate delay while the loop settled, as the unit-delay model predicts |
| Gaze-and-pinch | Synthetic eye-hand taps (`pico-cli emulator input tap --source eye_hand`) on the 3D toggles and their label panels flipped a switch every time, 12 taps in all. When the target changed between taps, the tap reached the switch aimed at by the previous tap, for the toggles and the plain panels alike. Repeated taps on the same switch always reached it. A real hand has not been tried |
| Relaunch | After stopping and relaunching, the app starts with both switches at 0 and Q at 0 |
| Clean checkout | A fresh `git clone` builds and passes the tests with the commands in the README. Its APK was installed and driven in the emulator |

## Captures

All taken with `pico-cli capture screenshot --spatial --size 1920x1080` or `pico-cli capture record`:

- [media/held.jpg](media/held.jpg): E and D back at 0 with Q still 1, and the rule shown
- [media/spark.jpg](media/spark.jpg): slow motion, sparks running into the loop just after D went to 1
- [media/side.jpg](media/side.jpg): the board seen from the left
- [media/demo-emulator.mp4](media/demo-emulator.mp4): a 46-second silent recording of the whole sequence in slow motion, ending with a side view

The plain `pico-cli capture screenshot` can return an old frame. Use `--spatial`.

## Limitations

- The app has not been tested on a headset or with a real hand.
- The board's height assumes a standing eye height of about 1.65 m, as in the emulator.
- The APK is a debug build, signed with the local debug key.

## AI-assisted work

Claude Code (Claude Opus 5.5) made these changes, at the user's direction:

- set up the Gradle project
- wrote the latch simulator and its tests
- built the 3D scene, the panels and `scripts/press.ml`
- recorded the captures
- wrote the documentation

It checked the work with the tests and the emulator runs above.
