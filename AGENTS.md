# One Bit

Read the [README](README.md), [How One Bit works](docs/how-it-works.md) and [Hackathon notes](docs/hackathon.md) at the start of each session. Record verified results and limitations in [What has been tested](docs/testing.md). Docs are written for people: plain first person from the author, no instructions to agents.

## Work independently

The user delegated routine product design, implementation, testing and writing to the agent. Choose a small scope, make reversible decisions yourself and record consequential choices briefly. Prefer one polished, working interaction. Ask only when a decision materially changes the goal, requires the user's authority or blocks progress after reasonable alternatives. Continue independent work while waiting.

Keep the project self-contained. Pad Zero has its own workflow. Commit meaningful increments locally by path. You may push to GitHub (BUT ONLY THE REPOSITORY FOR ONE BIT PROJECT) as you see fit. Keep credentials, signing keys and local machine settings out of Git.

## Keep the README ready to share

The organizer's [guidance](docs/hackathon.md) is the standard for describing progress. Apply it to the README, repository description, headlines, screenshots, captions, demo and submission.

- Keep the title “One Bit”. Lead with the smallest accurate description of what someone can do today. Until the first build, state the goal and documentation-only status plainly.
- Describe implemented, verified behavior as working, and nothing else. The project has a broader vision: a small computer built from gates, stage by stage. State it freely in the Goal, in "Where it's going" and in the [roadmap](docs/how-it-works.md#roadmap), always labelled as planned and kept separate from what is built.
- Once runnable, add tested setup and launch steps, a short thing to try with the expected result, a real capture when available and relevant limitations. Identify the environment tested. Never imply headset testing from emulator evidence.
- Review the README with every meaningful change. Update affected claims in the same commit, check links and compare the headline and examples against the working build. Remove stale claims promptly.

### README layout

Write for a curious visitor first and someone reproducing the demo second. Use plain English, one H1, sentence-case H2 headings and relative links to tracked files. Keep the opening short enough to read before scrolling. Omit empty sections, badges without evidence and speculative feature lists.

| Order | Section | What belongs here |
| --- | --- | --- |
| 1 | One Bit | One short question or sentence about the experiment. Keep the title free of promises. |
| 2 | Goal | The learning objective of the whole project, including where it is heading. Preserve this heading. |
| 3 | Current status | What runs today, where it was tested and the most important limitation. Once available, add one real capture with descriptive alt text and a caption naming the environment. |
| 3a | Where it's going | The stages of the roadmap in one short list, with the built ones marked. |
| 4 | Try it | Once runnable, link the tested APK if available. Give numbered install, launch and interaction steps with one visible expected result. Spell out a term before using its abbreviation. |
| 5 | Build and test | Once code exists, list tested prerequisites and versions. Use fenced shell blocks for commands run from a clean checkout. Identify the build output and explain how to verify it. |
| 6 | Hackathon | Link the event, state the intended or confirmed track accurately and explain the spatial idea in one sentence. Link the actual demo and development evidence when available. |
| 7 | License | Link the chosen license once present. |

Before committing, preview the rendered Markdown. Follow local links, check image readability at repository width and try the instructions without relying on untracked setup. If only logic tests pass, say so. A logic test cannot establish that a user can operate switches in XR.

### Evidence for the competition

Read the [competition context](docs/hackathon.md) before preparing captures or submission copy. As work lands, record the tested revision, environment, outcome, remaining limitations and paths to captures in docs/testing.md. For meaningful AI-assisted work, record the actual tool and model when known, the task, what changed and how it was checked. Keep any private prompt history outside the repository.

## Second project priorities

Pad Zero is the primary project. Keep the repositories, builds and schedules independent. Leave Pad Zero’s files and running emulator sessions alone. Give One Bit its own application ID. If the emulator is busy, continue with local builds and tests and record what still needs a device check.

Read [How One Bit relates to Pad Zero](docs/hackathon.md#how-one-bit-relates-to-pad-zero) for context. If the sibling checkout `../pad-zero/` exists, treat it as an optional read-only reference; One Bit must build from a clean checkout without it. The author values technical accuracy, deliberate visual design, clear typography, meaningful interactions and honest documentation. Its designer approval process and alternating design and build sessions apply only there. For One Bit, choose the design, implement it, verify it and update the docs in the same session whenever practical. Follow the exceptions under [Work independently](#work-independently).
