package org.storm.physics.math.collision.impulse

import org.storm.physics.PhysicsProxy
import org.storm.physics.math.Vector
import org.storm.physics.math.collision.CollisionDetector
import org.storm.physics.math.collision.CollisionResolver
import org.storm.physics.math.geometry.shapes.CollidableShape

object ImpulseCollisionResolver: CollisionResolver {

    override fun resolve(
        p1: PhysicsProxy,
        s1: CollidableShape,
        p2: PhysicsProxy,
        s2: CollidableShape
    ): Boolean {
        // Check collision and get back the minimum translation vector
        val mtv = CollisionDetector.checkMtv(s1, s2)

        if (mtv === Vector.ZERO_VECTOR) return false

        // Resolve collision via impulse resolution
        ImpulseResolver.resolve(p1, p2, mtv)

        return true
    }

}