# One Bit

**If two switches control one light, when should it turn on?**

## Goal

One Bit aims to help a beginner discover a digital logic rule by trying different switch positions and watching the light.

## Current status

One Bit is a small PICO spatial app. Two switches and a bulb float in front of you, with a wire from each switch to the bulb. Flip either switch and the bulb, its wires and a card listing all four switch positions update together. Once you have tried all four positions, the card can show the rule. The light is wired as exclusive OR (XOR): it is on only when exactly one switch is on.

It has been tested only in the official PICO Emulator 6.3.0 on a Mac, not on a headset. The switches were flipped through the emulator's accessibility actions (`pico-cli interact`), not with a hand pinch. Whether pinching the switches feels comfortable in a headset is still unchecked.

![Left switch on, its wire lit cyan, the bulb glowing yellow, and the card showing the light on for left on and right off](docs/media/2026-12-17-left-on.jpg)

*PICO Emulator 6.3.0: the left switch is on and the light is on. Flip the right switch too and the light goes out ([capture](docs/media/2026-12-17-both-on.jpg)).*

## Try it

You need the [PICO Emulator](https://developer.picoxr.com/) 6.3 (through the PICO CLI) or a PICO headset with developer mode, plus `adb`. The APK is attached to the [latest release](https://github.com/Qubik65536/one-bit/releases), or you can build it as shown below.

1. Start the emulator and wait until `adb shell getprop sys.boot_completed` prints `1`:

   ```sh
   pico-cli emulator start --avd Pico_Emulator_6_3
   ```

2. Install and launch One Bit:

   ```sh
   pico-cli app install -r app-debug.apk
   pico-cli app launch top.qubik65536.onebit
   ```

3. Pinch the **Left switch** panel. Its lever moves up and reads ON, its wire turns cyan and the bulb lights.
4. Before you flip the **Right switch** too, guess what the bulb will do. Then flip it: the bulb goes dark.
5. Try the remaining positions. When the card has all four, pinch **Show the rule**.

Without a hand, you can press the same controls by name from a terminal (needs OCaml):

```sh
ocaml scripts/press.ml switch.left       # also switch.right, bench.show_rule, bench.start_over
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

The APK is `app/build/outputs/apk/debug/app-debug.apk`. The unit tests in [BenchTest.kt](app/src/test/java/top/qubik65536/onebit/logic/BenchTest.kt) check the light for all four switch positions, the demo sequence, when the rule unlocks and Start over. They check the logic only, not the scene.

The rule lives in [Bench.kt](app/src/main/java/top/qubik65536/onebit/logic/Bench.kt). The scene is in [app/src/main/java/top/qubik65536/onebit/scene](app/src/main/java/top/qubik65536/onebit/scene).

## Hackathon

One Bit is my second project for [Build with AI — PICO Space Program](https://pico-space-program.devpost.com/), a competition for spatial apps that run on PICO headsets or the official emulator. I'm targeting the Android track with Kotlin and the PICO Spatial SDK.

The spatial idea is to put both switches and the light where you can see them all at once, joined by wires that light up, so you can work out the rule before learning its name. The development record is in [HANDOFF.md](HANDOFF.md).

## License

[Apache License 2.0](LICENSE).
