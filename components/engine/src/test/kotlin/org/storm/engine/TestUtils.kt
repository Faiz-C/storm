package org.storm.engine

import org.storm.core.extensions.units
import org.storm.core.transform.Transform
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.Circle

fun physicsProxyAABB(x: Double, y: Double, width: Double = 5.0, height: Double = 5.0, mass: Double = 50.0, restitution: Double = 0.7): PhysicsProxy {
    return PhysicsProxy(
        transform = Transform {
            this.x = x.units
            this.y = y.units
        },
        physicsBody = RigidBody(mass.units),
        collider = Collider(
            AABB(
                x.units,
                y.units,
                width.units,
                height.units
            ),
            restitution
        )
    )
}

fun physicsProxyCircle(x: Double, y: Double, radius: Double = 5.0, mass: Double = 50.0, restitution: Double = 0.7): PhysicsProxy {
    return PhysicsProxy(
        transform = Transform {
            this.x = x.units
            this.y = y.units
        },
        physicsBody = RigidBody(mass.units),
        collider = Collider(
            Circle(
                x.units,
                y.units,
                radius.units
            ),
            restitution
        )
    )
}