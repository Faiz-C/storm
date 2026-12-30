# Storyboard

Pass a list of [StoryBoardState](src/main/kotlin/org/storm/storyboard/StoryBoardState.kt) objects to
[StoryBoardEngine.loadScene](src/main/kotlin/org/storm/storyboard/StoryBoardEngine.kt), then call `switchState`
with the starting ID. When the current state completes, `update` advances to its `next` ID unless the state
is terminal or has no successor.

[StoryBoardEngineTest](src/test/kotlin/org/storm/storyboard/StoryBoardEngineTest.kt) shows how to select the first
state after loading a scene. For dialogue, see [Script](src/main/kotlin/org/storm/storyboard/dialogue/script/Script.kt)
and the [ScriptPlayer](src/main/kotlin/org/storm/storyboard/dialogue/script/player/ScriptPlayer.kt) base class.
