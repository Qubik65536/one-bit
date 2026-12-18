# Hackathon notes

## The event

One Bit is my second entry to [Build with AI — PICO Space Program](https://pico-space-program.devpost.com/), a competition for spatial apps that run on PICO headsets or the official PICO Emulator. Submissions are open from November 18, 2026 at 6 a.m. until **February 1, 2027 at noon Pacific**. The [official rules](https://pico-space-program.devpost.com/rules) are the final word on everything below.

- **Track:** I'm targeting the Android track, which uses Kotlin and the PICO Spatial SDK. The other track covers Unity and other supported game engines. Footage from the official emulator is accepted.
- **Multiple entries:** entrants may submit up to five substantially different entries.
- **AI assistance:** AI-assisted development is encouraged. The Android track doesn't require an in-app model. Agentic Workflow is an optional bonus category; I haven't picked a bonus category.

The organizers have said that an entry doesn't need to be finished: "a started project with a few commits is enough. Describe what you've built so far, not the final idea." That applies to progress updates. A judged submission still has to be a working app that installs reliably and behaves as shown (sections 1 and 4 of the rules).

## How One Bit relates to Pad Zero

My main entry is Pad Zero, which puts a miniature rocket test site on a real table. You can walk into it at full scale, break things on purpose and watch the safety systems respond. Both projects try to make invisible engineering visible.

They work differently, though. Pad Zero rewards long experimentation with a complex simulation. One Bit builds up in stages, and each stage gives one clear discovery in a few pinches. The first one is that a loop of gates can remember a bit. The longer aim is a small computer you can walk around, built from the same gates ([roadmap](how-it-works.md#roadmap)).

For this competition I'm submitting the stages that are working by the deadline. Today that is the first stage. The description will keep built stages clearly separate from planned ones.

## Judging

The rules (section 6) weight four criteria equally, and judges may rely on the submission materials alone. These are the questions I use to check One Bit against each:

| Criterion | Weight | Question for One Bit |
| --- | ---: | --- |
| Innovation and creativity | 25% | What does laying the circuit out in space help you notice? |
| Spatial experience design | 25% | Can a newcomer find both switches and see Q while flipping either one? |
| Technical implementation | 25% | After a fresh launch, does the latch follow and hold in the scene as it does in the tests? |
| Polish and presentation | 25% | Can a viewer follow each change in a short recording with the sound off? |

## Submission checklist

See sections 4 and 5 of the rules for the full conditions.

- [ ] A GitHub repository with the source, assets, tested build instructions and the licence visible in the About panel. If the repository is private, give the judging account read access before the deadline.
- [ ] An installable APK with testing instructions. The whole app must be usable for free. Keep the repository and APK available and unchanged until the winners are announced, apart from the exceptions in the rules.
- [ ] An English description covering the inspiration, what was built and how, the track, any bonus categories, and the AI tools and models used and what they did. Keep planned features clearly separate from what works today.
- [ ] A public YouTube demo of real headset or official emulator footage, ideally under three minutes, with no third-party branding or unlicensed material.
