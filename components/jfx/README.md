# JFX

[JfxWindow](src/main/kotlin/org/storm/impl/jfx/graphics/JfxWindow.kt) is both a JavaFX scene and a Storm
[Window](../core/src/main/kotlin/org/storm/core/graphics/Window.kt). See
[JfxWindowTest](src/test/kotlin/org/storm/impl/jfx/graphics/JfxWindowTest.kt) for how to display it on a stage.
[JfxCanvas](src/main/kotlin/org/storm/impl/jfx/graphics/JfxCanvas.kt) wraps a JavaFX graphics context for drawing.

[JfxSound](src/main/kotlin/org/storm/impl/jfx/sound/JfxSound.kt) handles playback. To try
[JfxSoundTest](src/test/kotlin/org/storm/impl/jfx/sound/JfxSoundTest.kt), supply your own
`src/test/resources/music/bgm1.mp3` in this component.
