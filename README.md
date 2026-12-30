# Storm Engine

## _What is the Storm Engine?_
The Storm Engine is an open source and transparent 2D game engine written in <s>Java</s> Kotlin. It aims to be a complete package for
those looking to build 2D games while also offering the core components separately. It's also built to be easily
extended for those wanting to add their own components. 

The framework which the Storm Engine offers is not tightly coupled to <s>Java</s> Kotlin, aside from the use of JavaFx behind the covers
for certain portions. This allows the framework to be ported to other languages if wanted. 

## _Why Build Another Game Engine?_
There are a couple of reasons for this, but the most important reason was to learn. I wanted to learn how the internals
of a game engine work and for me the best way to do that was to write them myself. This reasoning is also why I chose
to make it open source and transparent, even writing the framework and documentation in an easy-to-understand way. I 
want others to be able to look at this project to learn and try things out themselves.

## _Repo Structure and Components_
The Storm Engine is actually a monorepo which includes the engine along with all its core components as separate modules.
There are quite a few benefits to separating the components into individual modules, here are some:

* Better separation of code made it easier to develop and maintain
* Components can be used on their own
* For those learning it can be easier to handle the information in self-contained sections
* Monorepo pattern + Gradle made managing the components as separate modules easy

Follow the links below for a guide to each component and its Kotlin sources.

* [Core](components/core/README.md) provides the shared types for input, rendering, animation, updates and sound.
* [Physics](components/physics/README.md) detects collisions and resolves them using impulses.
* [Engine](components/engine/README.md) brings Core and Physics together in a game loop with switchable game states.
* [JFX](components/jfx/README.md) implements Core's window, canvas, image and sound interfaces with JavaFX.
* [Storyboard](components/storyboard/README.md) lets you arrange states into scenes and advance through dialogue.

## _How to Use_

1. Install JDK 26 to match the [JVM toolchain](build.gradle.kts).
2. Clone this repo and open a terminal at its root.
3. Build all components with `sh gradlew build`, or just one with a task such as `sh gradlew :components:core:build`.
4. To use the components in another project, publish them to your local Maven repository with
   `sh gradlew publishToMavenLocal`. For Core alone, use `sh gradlew :components:core:publishToMavenLocal`.

On Windows, replace `sh gradlew` with `.\gradlew.bat`.
