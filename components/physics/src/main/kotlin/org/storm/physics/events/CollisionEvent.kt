package org.storm.physics.events

import org.storm.physics.PhysicsProxy
import org.storm.physics.collision.Collider
import org.storm.physics.math.geometry.shapes.CollidableShape

/**
 * Represents a collision event between physic proxies p1 and p2 on boundaries b1 and b2 respectively.
 */
data class CollisionEvent(
    val p1: PhysicsProxy,
    val p2: PhysicsProxy,
    val b1: CollidableShape,
    val b2: CollidableShape
)
