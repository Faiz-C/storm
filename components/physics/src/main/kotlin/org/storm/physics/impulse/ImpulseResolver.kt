package org.storm.physics.impulse

import org.apache.commons.math3.util.FastMath
import org.storm.core.extensions.units
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.PhysicsBody
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.impulse.ImpulseResolutionPhysicsEngine.Companion.POSITIONAL_CORRECTION_ADJUSTMENT
import org.storm.physics.impulse.ImpulseResolutionPhysicsEngine.Companion.POSITIONAL_CORRECTION_THRESHOLD
import org.storm.physics.math.Vector

object ImpulseResolver {

    fun resolve(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        mtv: Vector
    ) {



    }

    fun resolveRigids(
        v1: Vector,
        r1: Double,
        im1: Double,
        v2: Vector,
        r2: Double,
        im2: Double,
        mtv: Vector
    ) {
        val collisionNormal = mtv.normalized
        val relativeVelocity = v1.subtract(v2)
        val contactVelocity = relativeVelocity.dot(collisionNormal)

        // Ignore if the velocities are moving away
        if (contactVelocity > 0) return

        // Calculate Impulse vector
        val minRestitution = FastMath.min(r1, r2) // minimum restitution constant is used
        val impulse = -(1.0 + minRestitution) * contactVelocity / (c1.inverseMass + c2.inverseMass)
        val impulseVector = collisionNormal.scale(impulse)

        // Apply impulse vectors respectively
        c1.velocity = c1.velocity.add(impulseVector.scale(c1.inverseMass))
        c2.velocity = c2.velocity.subtract(impulseVector.scale(c2.inverseMass))

        // Positional correction do to eventual floating point arithmetic error
        val mag = FastMath.max(mtv.magnitude - POSITIONAL_CORRECTION_THRESHOLD.units, 0.0)
        val correction = mag / (c1.inverseMass + c2.inverseMass) * POSITIONAL_CORRECTION_ADJUSTMENT.units

        val requiredC1Translation = collisionNormal.scale(correction * c1.inverseMass)
        val requiredC2Translation = collisionNormal.scale(-correction * c2.inverseMass)

        c1.translate(requiredC1Translation.x, requiredC1Translation.y)
        c2.translate(requiredC2Translation.x, requiredC2Translation.y)

    }

}