# Physics

A [Collider](src/main/kotlin/org/storm/physics/collision/Collider.kt) describes a body's boundaries and motion.
[PhysicsEngine.update](src/main/kotlin/org/storm/physics/PhysicsEngine.kt) takes a set of colliders and the elapsed time.
See [VisualAtRestTest](src/test/kotlin/org/storm/physics/visual/VisualAtRestTest.kt) for an example with balls and a platform.

[ImpulseResolutionPhysicsEngine](src/main/kotlin/org/storm/physics/ImpulseResolutionPhysicsEngine.kt) uses a
[QuadrantTree](src/main/kotlin/org/storm/physics/structures/QuadrantTree.kt) by default to find nearby colliders.
To try a different collision response, extend `PhysicsEngine` and implement `processCollisions`.
