# One Bit

**Can you build a computer out of logic gates, one bit at a time, in the space around you?**

## Goal

One Bit aims to show how a computer works by building one up from logic gates, stage by stage, in a space you can walk around and look into. Each stage adds one idea you can see and try for yourself: storing a bit, keeping time, adding numbers and, eventually, running a program.

## Current status

The first stage is built: how five logic gates remember one bit. It is a PICO spatial app in which a circuit board floats in front of you, carrying a gated D latch built from five NAND gates.

- **Inputs:** two toggle switches, D (data) and E (enable). Pinch a switch or its label to flip it.
- **Wires:** each wire brightens and thickens at 1, and a spark runs along it whenever its level changes.
- **Output:** a lamp lights for Q and another for Q̄ (the opposite of Q).
- **Below the board:** a timing diagram plots D, E and Q one gate delay at a time, and a guide sets two small tasks. When you have done both, it can show the rule.

It has been tested only in the official PICO Emulator 6.3.0, not on a headset. Synthetic gaze-and-pinch taps flipped the switches. When the target changed, though, a tap sometimes reached the switch aimed at by the previous tap, so pinching with a real hand is still unchecked. Full results are in [What has been tested](docs/testing.md).

![A dark circuit board with five white NAND gates on posts, glowing cyan wires, two steel toggle switches at the left set to 0 and a lit yellow lamp at Q, above a timing diagram and a guide showing the rule](docs/media/held.jpg)

*PICO Emulator 6.3.0: E and D are back at 0, but Q is still 1. The loop of the two right-hand gates holds the bit. A [46-second silent clip](docs/media/demo-emulator.mp4) shows the whole sequence in slow motion, and there are also captures of [sparks in the loop](docs/media/spark.jpg) and the [board from the side](docs/media/side.jpg).*

## Where it's going

The latch is the first building block. The next stages are planned, not built:

1. **One bit** (built): a latch that remembers a bit.
2. **A clock**: a flip-flop that changes only on a clock tick you control.
3. **A word**: a register of several bits side by side.
4. **Arithmetic**: an adder, and a counter that feeds its own output back in.
5. **A tiny computer**: a few boards working together to run a short program, laid out around you so that you can step up to any block and open it down to its gates.

The [roadmap](docs/how-it-works.md#roadmap) has more detail.

## Try it

You need the PICO Emulator 6.3 (through the PICO CLI) or a PICO headset with developer mode, plus `adb`. The APK is attached to the [latest release](https://github.com/Qubik65536/one-bit/releases/latest), or you can build it as shown below.

1. Start the emulator and wait until `adb shell getprop sys.boot_completed` prints `1`:

   ```sh
   pico-cli emulator start --avd Pico_Emulator_6_3
   ```

2. Install and launch One Bit:

   ```sh
   pico-cli app install -r one-bit-debug.apk
   pico-cli app launch top.qubik65536.onebit
   ```

3. Pinch **Slow motion** in the guide so that you can follow each gate delay.
4. Flip **E** to 1, then flip **D** to 1. Sparks run through the gates, and after two gate delays the Q lamp lights.
5. Flip **E** to 0, then flip **D** back to 0. The Q lamp stays lit: the circuit has stored the bit.
6. Pinch **Show the rule**.

Without a hand, you can press the same controls by name from a terminal (needs OCaml):

```sh
ocaml scripts/press.ml switch.e      # also switch.d, lab.slow, lab.show_rule, lab.start_over
```

Plain emulator screenshots can show an old frame. Use `pico-cli capture screenshot --spatial --size 1920x1080 --out shot.png` to see the current one.

## Build and test

Tested on macOS with:

- JDK 21 (Temurin 21.0.12). Gradle 8.13 does not run on JDK 25.
- The Android SDK with platform 35, found through `ANDROID_HOME` or a `local.properties` file that you don't commit.
- PICO Spatial SDK 6.3.4, Android Gradle Plugin 8.13.2 and Kotlin 2.1.20, all fetched by Gradle.
- PICO CLI 1.0.0 with PICO Emulator 6.3.0, and OCaml 5 for `scripts/press.ml`.

From a clean checkout:

```sh
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
export ANDROID_HOME=~/Library/Android/sdk
./gradlew testDebugUnitTest assembleDebug
```

The APK is `app/build/outputs/apk/debug/app-debug.apk`. The tests in [LatchTest.kt](app/src/test/java/top/qubik65536/onebit/logic/LatchTest.kt) check the gate-level simulation:

- Q follows D while E is 1 and holds while E is 0.
- Q rises two gate delays after D.
- Every sequence of up to six flips settles with Q̄ opposite to Q.

They check the logic only, not the scene.

The circuit is in [Latch.kt](app/src/main/java/top/qubik65536/onebit/logic/Latch.kt). The 3D models, all built in code, are in [scene/](app/src/main/java/top/qubik65536/onebit/scene).

## Hackathon

One Bit is my second project for [Build with AI — PICO Space Program](https://pico-space-program.devpost.com/), a competition for spatial apps that run on PICO headsets or the official emulator. I'm targeting the Android track with Kotlin and the PICO Spatial SDK.

The spatial idea is to lay real circuits out around you, so that you can watch signals move one gate delay at a time. Distance stands in for levels of detail: from far away you see blocks, and close up you see the gates. The first stage shows a latch with its feedback loop standing out in depth. More detail: [How One Bit works](docs/how-it-works.md), [What has been tested](docs/testing.md) and [Hackathon notes](docs/hackathon.md).

## License

[Apache License 2.0](LICENSE).
