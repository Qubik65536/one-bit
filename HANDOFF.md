# One Bit handoff · 2026-12-17

## Goal and scope

[One Bit’s goal](README.md#goal) is to help a beginner understand one digital logic rule through a small, hands-on spatial experiment. The user wants a polished second hackathon project developed mostly independently. Make routine design and engineering decisions without waiting for review. Keep public claims as small as the verified result, following [the README guidelines](AGENTS.md#keep-the-readme-ready-to-share).

**The user has chosen One Bit as their second project for this competition.** Pad Zero is the primary entry, a spatial engineering sandbox. The user wants to spend little time directing this project. A new session should be able to build from this repo alone.

The two projects serve different purposes. Pad Zero rewards sustained experimentation with a complex simulation. One Bit should give a beginner a discovery they can explain in one sentence after a few taps. Prioritize a clear interaction, a reproducible build and a good demonstration over adding more gates.

## Pad Zero background

Pad Zero puts a miniature rocket test site on a real table in PICO OS 6. Users can walk into the scene at full scale, change a simulated condition and compare what they see inside the model with live telemetry. At the December 14 handoff, guided learning, launch and writing flight software were on the roadmap.

Both projects make invisible engineering concepts tangible. For One Bit, the revealing moment is turning on the second switch and seeing the light go out. Keep both switches and the light visible together so beginners can work out the rule before learning its name.

The user values technical accuracy, deliberate visual design, clear typography, meaningful interactions and honest documentation. Apply those preferences by testing every input pair, making switch positions legible at viewing distance and showing only verified behavior in the README.

Pad Zero uses Kotlin with the PICO Spatial SDK, a deterministic Rust simulation engine and OCaml helpers for PICO CLI automation. If the sibling checkout exists, treat `../pad-zero/` as optional read-only reference. Start with `docs/design/tracker.md` for current progress. Consult `docs/design/notes/vision.md` for the experience, `README.md` for build conventions or `app/scripts/press.ml` for emulator interaction patterns. One Bit should build from a clean checkout without that repository. Its first logic rule fits in Kotlin.

## Current state

Milestones 1 and 2 of the [delivery plan](#delivery-plan) are done, and most of milestone 3. The app runs in the official emulator. It has not been tested on a headset or with a real hand pinch.

**What exists.** A standalone Kotlin project at the repository root, with the application ID `top.qubik65536.onebit` and PICO Spatial SDK 6.3.4. It has one module and no native code.

- [Bench.kt](app/src/main/java/top/qubik65536/onebit/logic/Bench.kt) holds the rule (`exclusiveOr`) and the bench state: both switches, the positions seen so far and whether the rule is shown. The bench starts with both switches off, and that position counts as seen.
- [scene/](app/src/main/java/top/qubik65536/onebit/scene) holds the Stage. A 3D bulb on a socket stands 1.82 m up and 1.15 m in front of the Stage origin. Two switch panels stand 0.37 m to either side, a little below eye height and turned 10° inwards. Each has a wire to the socket, cyan while its switch is on. The light tag sits under the bulb, and the card stands between the switches.
- Every switch shows its position three ways: the lever's place (up or down), its mark (I or O) and the word ON or OFF. The light tag says "● Light on" or "○ Light off". Colour repeats these cues but never carries one alone.
- The card lists the four positions with "?" until each is tried. Its "◀ now" marker shows the current one. After all four, **Show the rule** reveals "The light is on when exactly one switch is on. This rule is called exclusive OR, or XOR." **Start over** resets everything.
- [scripts/press.ml](scripts/press.ml) presses a control by its fixed name through `pico-cli interact`. It has its own small JSON reader, so it needs no other repository.

**Decisions made in this session.** These are reversible.

- Panels control the switches, and the 3D scene shows the bulb and wires. Panel controls are accessible and can be driven by `pico-cli`, which made the emulator check reliable. A 3D lever that you pinch directly is left for later.
- The bench is fixed in front of the Stage origin, without plane detection. That avoids a permission prompt and a placement step. The cost is that its height assumes a standing eye height of about 1.65 m, as in the emulator.
- The licence matches Pad Zero's: Apache 2.0.

### Evidence

| Check | Revision | Environment | Outcome |
| --- | --- | --- | --- |
| Unit tests: `./gradlew testDebugUnitTest` | 6db3a03 | macOS, Temurin 21.0.12, Gradle 8.13 | 4 of 4 pass: all four input pairs, the demo sequence, when the rule unlocks, Start over |
| Debug build: `./gradlew assembleDebug` | 6db3a03 | same | `app/build/outputs/apk/debug/app-debug.apk` |
| Demo sequence in the scene | 6db3a03 | PICO Emulator 6.3.0 (API 36, Apple Silicon), PICO CLI 1.0.0, bedroom room | Started with both off and dark. Left on: lit. Both on: dark. Right only: lit. Both off: dark. The card filled each row correctly, and Show the rule appeared after the fourth position and worked |
| Start over and relaunch | 6db3a03 | same | Start over reset everything. After stopping and relaunching the app it began with both switches off and nothing seen, and the right switch then lit the bulb |
| Clean checkout | 6db3a03 | fresh `git clone` into a temporary folder, same tools | `./gradlew testDebugUnitTest assembleDebug` succeeded |

Captures, all from `pico-cli capture screenshot --spatial --size 1920x1080`:

- [docs/media/2026-12-17-left-on.jpg](docs/media/2026-12-17-left-on.jpg): left on, light on
- [docs/media/2026-12-17-both-on.jpg](docs/media/2026-12-17-both-on.jpg): both on, light off
- [docs/media/2026-12-17-rule.jpg](docs/media/2026-12-17-rule.jpg): the rule shown after all four positions

The release [v0.1.0](https://github.com/Qubik65536/one-bit/releases/tag/v0.1.0) carries the debug APK built from the clean clone of 6db3a03 (SHA-256 `ae74ebce1a6d329bec22b1aeb93d84baeafc7872cf96728e4ca6a9fb79c9bb5c`). That APK was installed in the emulator, and the left switch lit the bulb.

The plain `pico-cli capture screenshot` returned a stale frame after a switch changed. Always use `--spatial`.

### Limitations

- The emulator is the only test environment. Every switch press went through accessibility actions (`ocaml scripts/press.ml`). No eye-hand or controller pinch has been tried yet.
- The height is fixed for a standing user. A seated user will look up at the bulb. The emulator also renders at a lower resolution than a headset. The card's 18 sp text read clearly in 1920 × 1080 captures, but it has not been checked in a headset.
- There is no sound, and no recording or demo video yet.
- The APK is a debug build, signed with the local debug key.

### AI-assisted work

| Date | Tool and model | Task | What changed | How it was checked |
| --- | --- | --- | --- | --- |
| 2026-12-17 | Claude Code, Claude Opus 5.5 | Milestones 1 and 2, and much of 3 | Set up the Gradle project, the exclusive-OR bench and its tests, the scene, `scripts/press.ml`, the README and this handoff. Published the repository | Unit tests, the emulator sequence and the captures above, and the clean-clone build |

## Next action

Record a short demo in the emulator with a real eye-hand pinch: turn on Hand Tracking (Settings → Labs) or use `pico-cli emulator input tap --source eye_hand`. Fix anything that makes the switches hard to hit. Then review the muted recording for legibility (milestone 3). Save the clip under `docs/media/`, and record in the evidence table whether a pinch flips a switch.

## Delivery plan

The second project and its small scope are settled. The following is the agent’s working plan. Adapt implementation details independently as evidence comes in. There is no separate user-imposed deadline for the first demo.

| Milestone | Work | Evidence before moving on |
| --- | --- | --- |
| 1. First working commit | Set up a standalone Kotlin project and implement exclusive OR. | Record the build command and tests for all four input pairs. |
| 2. Playable scene | Place two switches and a light together in reach. Let the user flip either switch without leaving the scene. | Verify the sequence below on the official emulator and capture the result. |
| 3. Polish | Make switch positions readable without color alone. Keep the light in view. Let the user predict the result before revealing the rule. | Recheck after relaunch and review a muted recording for legibility and visible feedback. |
| 4. Shareable build | Test the documented steps from a clean checkout. Prepare the APK, a real screenshot and a short demo clip. | Record the tested commit and environment. Check that every public claim can be reproduced. |

**Demo sequence.** Begin with both switches off and the light dark. Flip the left switch and the light comes on. Ask what will happen when the right switch is turned on too. Flip it and the light goes out. Turn the left switch off and the light returns. Turn the right one off to reset. The takeaway is that exactly one switch must be on.

**When to report.** As soon as there is working code, prepare a short progress note with the commit link or local hash, what was tested and what remains. If the scene is still pending, describe only the logic. Continue toward the shareable build independently. Keep the progress note and the [formal submission checklist](#formal-submission-checklist) separate.

**When to stop.** Once the four milestones pass, fix any remaining demo or installation problems, prepare the submission materials and report readiness to the user. A GitHub push does not submit an entry. Leave the actual competition submission to the user unless explicitly delegated.

## Ideas for later

Consider visible signal paths, wiring, or combining gates into a reusable component only after the first interaction feels complete. These are optional ideas. Keep them out of public feature descriptions until implemented and verified.

## Competition context

The user relayed this guidance from the organizer for the second project:

> Doesn't need to be finished, a started project with a few commits is enough. Describe what you've built so far, not the final idea.

Aim for more polish than that minimum. Check the [official rules](https://pico-space-program.devpost.com/rules) separately before a judged submission. Keep the entry distinct from Pad Zero.

### What counts as progress

For the early progress report, describe the latest working increment and link its commit. If all that exists is a brief, say so. If the logic runs in tests but the spatial scene is unfinished, report the test result and its limits. Use the [README layout](AGENTS.md#readme-layout) to grow the public page as evidence becomes available.

For formal judging, the [official rules, sections 1 and 4](https://pico-space-program.devpost.com/rules) require a working spatial app that installs reliably and behaves as shown. The organizer’s message above concerns progress. It does not establish a waiver of the judged submission requirements.

### Event and track

[Build with AI — PICO Space Program](https://pico-space-program.devpost.com/) is a spatial app competition. The submission window runs from November 18, 2026 at 6 a.m. to **February 1, 2027 at noon Pacific**. Recheck the rules before delivery.

- The intended Android track uses Kotlin and the PICO Spatial SDK. The official emulator is an accepted test and capture environment. The other track covers Unity and other supported game engines.
- Up to five substantially different entries are allowed. One Bit focuses on discovering a logic rule through direct manipulation. Its audience, interaction and demo should stand on their own.
- AI-assisted development is encouraged. The Android track does not require an in-app model. Agentic Workflow is a possible optional category if the work demonstrates it. No bonus category has been selected.

### What judges see

[Section 6](https://pico-space-program.devpost.com/rules) weights the four criteria equally. Judges may rely on the submission materials alone. Use these questions to review the first playable build.

| Criterion | Weight | One Bit review question |
| --- | ---: | --- |
| Innovation and creativity | 25% | What does the arrangement in space help someone notice? |
| Spatial experience design | 25% | Can a newcomer find both switches and see the light while changing either one? |
| Technical implementation | 25% | After a fresh launch, do all four combinations work in the scene as well as in tests? |
| Polish and presentation | 25% | Can a viewer follow one change and its result in a short, muted recording? |

### Formal submission checklist

Use this at delivery. Keep it out of the day-one README. See [sections 4 and 5](https://pico-space-program.devpost.com/rules) for the full conditions.

- Provide a GitHub repository with source, assets, tested build instructions and licensing visible in About. If private, give @picospaceprogram-judge read access by the deadline.
- Supply an installable APK and testing instructions. Ensure judges can use the whole app freely. Keep the repository and APK accessible and unchanged through the winner announcement, subject to the rules’ exceptions. Check submission status before pushing further changes.
- Write the English description with inspiration, what was built, how, the track and selected categories. Identify AI tools and models used and their roles. Clearly separate requested future plans from demonstrated behavior.
- Link a public YouTube demo with actual headset or official emulator footage. Aim for under three minutes. Avoid third-party branding and unlicensed material. For either AI award, explain the agent’s development role in the video and retain supporting records privately.
