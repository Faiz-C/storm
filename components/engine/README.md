# Engine

[StormEngine](src/main/kotlin/org/storm/engine/StormEngine.kt) coordinates input, physics, updates and rendering.
Implement [GameState](src/main/kotlin/org/storm/engine/state/GameState.kt) for a level or menu.
Use `registerState` to give it an ID, then `swapState` to make it active. Registration alone leaves the current state unchanged.

[StormEngineTest](src/test/kotlin/org/storm/engine/StormEngineTest.kt) shows how to connect a [JFX](../jfx/README.md)
window, a [physics engine](../physics/README.md) and the input and sound managers from [Core](../core/README.md).
It selects a state before calling `run()`. The [sound configuration](src/test/resources/sound/bgm.yml) references
`src/test/resources/music/bgm.mp3` in this component. Supply your own file if you use it.
