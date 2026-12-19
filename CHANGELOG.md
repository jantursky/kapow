# Changelog

All notable changes to `io.github.jantursky:kapow` and its companion artifacts are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.14.0] - 2026-12-19

### Added

- Experimental: custom change effects and transitions, opted in with `@ExperimentalKapowApi`. Use `ChangeEffect.custom`, `KapowEnter.custom` and `KapowExit.custom` with a `KapowChangeRunner` or a `KapowTransitionMask`. Custom effects follow the built-in rules for `times`, `cooldown`, the enable switch, reduced motion and value equality. The contract may change before it is promoted. See the "Experimental: custom effects" guide.

## [1.13.0] - 2026-12-08

### Changed

- The gallery has a Tuning page for change, progress and conditional effects with controls for `cooldown`, `times`, `reducedMotion`, `curve`, `smoothed`, `fadeIn` and `startDelay`. Its pills and switches have a 44 dp press area, and the browser tests reach the controls with Tab, check the focus ring and press them with Space. No change to the library.

## [1.12.0] - 2026-12-07

### Changed

- Tests and CI only, no change to the library: 16 more effects have a screenshot golden, `cooldown` and `times` have behaviour tests, the browser tests wait on state instead of fixed sleeps, the demo deploys only after CI passes with a pinned Vercel CLI, pull requests need a changelog line, and a release waits until all four modules resolve on Maven Central.

## [1.11.0] - 2026-12-07

### Added

- `conditionalEffect` and `progressEffect` take `isEnabled` and `feedback`, like `changeEffect`. A switched-off effect draws nothing and sends no feedback. A conditional effect sends its feedback each time it turns on, and a progress effect each time its progress rises from 0.
- `rememberMultihapticFeedback` has an overload with an `overrides` lambda to change a built-in haptic or map a custom event such as `Custom("coin")`. Without it the mapping is unchanged.

## [1.10.0] - 2026-11-30

### Added

- `rememberKapowRows` and `kapowItems` play effects for lazy list rows: `added` plays once for a row inserted after the first composition, `moved` plays once for each row that moves, and a removed row plays its `KapowExit` until the exit has finished. Keys must be non-null and unique.

## [1.9.0] - 2026-11-30

### Added

- `ChangeEffect.then`, `ChangeEffect.together` and `ChangeEffect.sequence` play change effects in order or at the same time from one change. A step ends when its first effect has finished, and one `cooldown` and one `times` budget apply to the whole chain.
- `onFinished` on the `changeEffect` and `edgeEffect` overloads. It runs once when the effect, or a chain, has finished, including a run that a new change restarts.

## [1.8.0] - 2026-11-30

### Added

- `LocalKapowColors`, `KapowColors` and `KapowDefaults`: a palette for Kapow's themed helpers. `Modifier.kapowThemedSkeleton` takes its colours from the palette, so one provider retints every themed skeleton below it. `kapowSkeleton` and every effect keep their own colour arguments, which win over the palette.
- `ParticlePhysics.copy(...)` and `merge(other)`, and the `Fountain`, `Explode` and `Float` presets.

## [1.7.0] - 2026-11-25

### Added

- Docs guides: [Recipes](https://kapow-docs.vercel.app/guides/recipes) for effects in lazy lists, dialogs, navigation, shared-element moves and Android `ComposeView`s, and [Coming from Pow](https://kapow-docs.vercel.app/guides/from-pow), which maps every Pow effect and transition to the closest Kapow factory.
- Gallery hints: examples that need the visitor to act (tilt, scroll progress, hinge, interaction) say what to try under the stage. The tilt hint names the pointer or the touch gesture, whichever was used last. Grid tiles and the copied code show no hint.
- `scripts/docs-drift.py`, run in CI beside the docs sample compile: fails when an effect page's Parameters table or a reference signature differs from the public Kotlin API.

### Fixed

- Reference signatures that had drifted from the API: `changeEffect` (`playOnStart`), `KapowCounter` and `KapowTypewriter` (`announce`), `kapowSkeleton` (`loadingDescription`), and the `glow` listings (`fromContent`).

## [1.6.0] - 2026-11-15

### Added

- New artifact `io.github.jantursky:kapow-test` for your UI tests: `KapowTest { }`, `ComposeUiTest.setKapowContent(mode)` and `ComposeUiTest.advanceKapowEffects(duration)`. `KapowTestMode.Disabled` makes every effect draw nothing and send no feedback and transitions end in their final state at once; `Reduced` and `Full` force the motion mode. It works on every target through `ComposeUiTest`. A "Testing your screens" guide explains it.
- `LocalKapowEffects`, behind the `@KapowTestApi` opt-in, is the switch `kapow-test` sets. Effects behave exactly as before unless it is set to `false`.
- A hosted API reference of the four modules, built with Dokka and published to GitHub Pages on each release.

### Changed

- Contributors: CI now covers the `platform` readers (reduced motion, blur) in the Kover gate with a branch floor of 81 (was 78 without them), checks the gallery's wasm size against `samples/web/size-budget.json`, builds a minified Android app with R8 and no Kapow rules, and runs the gallery's browser tests in Chromium and WebKit (Firefox runs too, reports its failures and does not block yet). A failed Codecov upload now fails the run when a token is present. A tag release waits for the whole CI suite and publishes only the modules that are missing from Maven Central.
- Every public symbol now has KDoc, and the build fails on a new one without it.

## [1.5.0] - 2026-11-09

### Added

- `fromContent` on `ChangeEffect.glow`, `ConditionalEffect.glow` and `ProgressEffect.glow`: the halo is a tinted, blurred copy of what the element draws instead of its `shape`, so a round icon in a square gets a round halo. Before Android 12 it falls back to `shape`. A "From content" switch in the gallery.
- `KapowParticleLayer` particles now follow their emitter while it moves or scrolls. When the emitter leaves the tree, or a lazy list reuses its row, they finish where they were last drawn.

### Changed

- Invalid arguments now say which one and what it was: `count must be positive, was 0`. The exception type is unchanged.
- An effect that is not playing no longer records its element into a graphics layer. A `LazyColumn` of 100 rows with effects at rest records no layers (before, one per row on every draw). Transitions keep their layer.
- A blended particle batch (`blendMode`) reuses one paint and draws its layer over the live particles instead of a huge area, and shine and shimmer build their brush once instead of every frame. The Android-12-and-later blur and the pixels drawn are unchanged apart from edge anti-aliasing.
- The `glow` factories gain a trailing parameter. The 1.4.0 signatures stay as hidden overloads, so existing binaries and sources keep working.


## [1.4.0] - 2026-11-09

### Added

- `ChangeEffect.shake` (swings that shrink to nothing along `ShakeAxis.Horizontal`, `Vertical` or `Both`, with an optional tilt) and `ChangeEffect.jump` (one to five hops with a squash on landing).
- Transitions `boing`, `blur`, `flicker`, `skid` and `rotate3D` on `KapowEnter` and `KapowExit`, and `SkidEdge`. `blur` fades and scales where layers cannot blur, such as Android below 12. `flicker` is seeded and never makes more than three flashes in a second.

## [1.3.0] - 2026-11-06

### Added

- `loadingDescription` on `Modifier.kapowSkeleton`: while loading, the element is exposed as one node whose state description is the text, and the dummy content under it is hidden from assistive technology.
- `KapowAnnounce` and the `announce` parameter of `KapowCounter` and `KapowTypewriter`: `KapowAnnounce.Polite` makes the text a polite live region. The counter announces its value once, 500 ms after it stops changing; the typewriter announces the full text at once.
- `LocalKapowMaxFlashesPerSecond` and `KapowWcagMaxFlashesPerSecond` (3): an opt-in cap on flashing for a subtree. `flash`, `glitch` and `repeat` of one of them ignore triggers closer than 1/N seconds, `flash` lowers its strobes, `ping` starts its rings at least 1/N seconds apart and `glitch` changes its look at most N times a second. A rate cap, not a WCAG 2.3.1 conformance claim.
- An accessibility guide, a JVM desktop section in the reduced-motion guide, and a note on the tilt page that `kapowTilt` is decorative and pointer-only, with a focus-driven alternative.
- A "Flash safe" switch in the web gallery's bar.

### Changed

- `kapowSkeleton`, `KapowCounter` and `KapowTypewriter` gain a trailing parameter. The 1.2.0 signatures stay as hidden overloads, so existing binaries and sources keep working.

## [1.2.0] - 2026-10-28

### Added

- `KapowTrigger` and `rememberKapowTrigger()`: `Modifier.changeEffect(trigger, effect)` plays the effect each time `trigger.fire()` is called, from a click or any event, without a value to watch and without recomposing.
- Effects that follow an `InteractionSource`: `Modifier.conditionalEffect(interactionSource, interaction, effect)` runs while the element is pressed, hovered, focused or dragged (`KapowInteraction`), and `Modifier.changeEffect(interactionSource, interaction, effect)` plays each time that interaction starts.
- `Modifier.edgeEffect(condition, edge, effect)` plays when a Boolean turns true or false (`KapowEdge`), and `playOnStart` on `changeEffect`, `edgeEffect` and triggers plays the effect on the first composition.

### Changed

- `androidx.compose.foundation` is now an `api` dependency of the core, because `InteractionSource` is part of the new signatures. `changeEffect(value, …)` gained `playOnStart`; its 1.1.0 signature stays as a hidden overload.

## [1.1.0] - 2026-10-26

### Added

- New effects: `ChangeEffect.hearts`; `ConditionalEffect.shimmer`, `breathe`, `ping` and `confettiRain`; `Modifier.kapowSkeleton(loading)`, a shimmering placeholder over always-laid-out content that fades away when loading ends; `KapowTypewriter` (typed or scrambled text with an optional cursor); `KapowCounter` (digits that roll, or a number that counts); `Modifier.kapowTilt` (3D tilt toward the pointer with a light sheen).
- Many more options on every existing effect: all 17 change effects, 13 conditional effects, 5 progress effects and the transitions (soft edges, directions, easing, seeds, brushes, counts, sizes and more). The defaults draw what they drew before.
- `ParticlePhysics` and `EmissionArea` for direction, spread, speed, gravity, drag, lifetime, size, spin, fade and where particles start, on the particle effects.
- Wrappers that work on any effect: `ChangeEffect.cooldown`, `times`, `speed`, `reducedMotion`; `ConditionalEffect.fadeIn`, `fadeOut`, `startDelay`, `speed`, `reducedMotion`; `ProgressEffect.curve`, `smoothed`, `reducedMotion`; `KapowEnter` and `KapowExit` `.delay`, `.easing`, `.reducedMotion`. `ReducedMotionMode` chooses the reduced-motion behavior of one effect.
- `KapowStagger.delay(index)` for cascading entrances and effects in lists.

### Changed

- Factories that gained options keep their 1.0.0 signatures as hidden overloads, so code and binaries built against 1.0.0 keep working.

## [1.0.0] - 2026-10-24

### Added

- Change effects that play once when a value changes: `Modifier.changeEffect(value, effect)` with `ChangeEffect.spray` (particles in a `ParticleShape`, as text or from a painter), `rise` (a label that floats up), `shine`, `pulse` (a ring or fill in the element's `Shape`), `glow`, `spin` (around the X, Y or Z axis), `ripple`, `flash`, `burst` (a comic star burst), `speedLines`, `sparkle`, `fireworks`, `confettiPop`, `trace` (a stroke around the outline), `strike`, `stamp` and `glitch`. `.delay(…)` starts any of them later. Shine, and a pulse with more than one ring, ignore changes that arrive while they still play, so quick changes don't stack up. The first composition plays nothing.
- Conditional effects that run while a condition is true: `Modifier.conditionalEffect(condition, effect)` with `ConditionalEffect.glow`, `pushDown`, `smoke`, `borderBeam`, `marchingAnts`, `rainbowBorder`, `sparkles`, `orbit`, `bubbles`, `flame`, `grayscale`, `spotlight` and `repeat(changeEffect, every)`.
- Progress effects drawn at a progress you supply, such as a scroll offset: `Modifier.progressEffect(effect) { progress }` with `ProgressEffect.shine`, `glow`, `iris`, `fill` (a liquid rising with a wave) and `trace` (the outline drawn up to the progress).
- Transitions for `AnimatedVisibility` and `AnimatedContent`: `KapowEnter` and `KapowExit` with `iris`, `clock`, `wipe`, `glare`, `blinds`, `dissolve`, `curtain`, `shapeIris`, `checker`, `tear` and `blob`, plus `anvil` and `pop` to enter and `poof`, `shatter` and `disintegrate` to exit. `StarShape` is a star or comic-burst `Shape` for `shapeIris` and anywhere else a `Shape` fits. Use `KapowAnimatedVisibility`, or `Modifier.kapowTransition(scope, enter, exit)` next to Compose's own transitions.
- `KapowParticleLayer`, which draws particles above its content so a clipping parent doesn't cut them off.
- Reduced motion from the platform (animator duration scale on Android, Reduce Motion on iOS, `prefers-reduced-motion` in the browser), with `LocalKapowMotion` to override it. Moving effects become a short brighten or fade.
- `KapowFeedback` and `KapowFeedbackEvent`: every effect can send an event for haptics or sound through `LocalKapowFeedback`.
- `kapow-crease` (`io.github.jantursky:kapow-crease`): `Modifier.hingeEffect(effect, angleRange)` plays a progress effect at the hinge angle of a foldable.
- `kapow-multihaptic` (`io.github.jantursky:kapow-multihaptic`): `rememberMultihapticFeedback()` plays feedback events as haptics through multihaptic.
- Targets: Android (minSdk 23), iOS, JVM and wasmJs. The core needs only Compose runtime, foundation, UI and animation. Not yet checked on an Android or iOS device, or in Firefox and Safari.

[Unreleased]: https://github.com/jantursky/kapow/compare/1.14.0...HEAD
[1.14.0]: https://github.com/jantursky/kapow/compare/1.13.0...1.14.0
[1.13.0]: https://github.com/jantursky/kapow/compare/1.12.0...1.13.0
[1.12.0]: https://github.com/jantursky/kapow/compare/1.11.0...1.12.0
[1.11.0]: https://github.com/jantursky/kapow/compare/1.10.0...1.11.0
[1.10.0]: https://github.com/jantursky/kapow/compare/1.9.0...1.10.0
[1.9.0]: https://github.com/jantursky/kapow/compare/1.8.0...1.9.0
[1.8.0]: https://github.com/jantursky/kapow/compare/1.7.0...1.8.0
[1.7.0]: https://github.com/jantursky/kapow/compare/1.6.0...1.7.0
[1.6.0]: https://github.com/jantursky/kapow/compare/1.5.0...1.6.0
[1.5.0]: https://github.com/jantursky/kapow/compare/1.4.0...1.5.0
[1.4.0]: https://github.com/jantursky/kapow/compare/1.3.0...1.4.0
[1.3.0]: https://github.com/jantursky/kapow/compare/1.2.0...1.3.0
[1.2.0]: https://github.com/jantursky/kapow/compare/1.1.0...1.2.0
[1.1.0]: https://github.com/jantursky/kapow/compare/1.0.0...1.1.0
[1.0.0]: https://github.com/jantursky/kapow/releases/tag/1.0.0
