# Core

Start with [InputManager](src/main/kotlin/org/storm/core/input/InputManager.kt) to see how input is recorded
and [Updatable](src/main/kotlin/org/storm/core/update/Updatable.kt) for the update contract.
[Renderable](src/main/kotlin/org/storm/core/graphics/Renderable.kt) draws to a canvas.
[SpriteAnimation](src/main/kotlin/org/storm/core/graphics/animation/sprite/SpriteAnimation.kt) shows how a sequence
of images becomes an animation.

[SoundManager](src/main/kotlin/org/storm/core/sound/SoundManager.kt) lets you add sounds by ID and control playback
and volume. To try [SoundManagerTest](src/test/kotlin/org/storm/core/sound/SoundManagerTest.kt), supply your own
`bgm1.mp3` and `bgm2.mp3` in this component's `src/test/resources/music/` directory.
