package org.storm.physics.math.collision.solvers

import org.storm.core.transform.Transform
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.PhysicsBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.CollidableShape

fun createProxy(
    x: Double,
    y: Double,
    physicsBody: PhysicsBody = StaticBody,
    collidableShape: CollidableShape = AABB(x, y, 5.0, 5.0),
    restitution: Double = 1.0
): PhysicsProxy {
    return PhysicsProxy(
        transform = Transform {
            this.x = x
            this.y = y
        },
        physicsBody = physicsBody,
        collider = Collider(collidableShape, restitution, false)
    )
}