package org.storm.physics.impulse

import org.storm.core.extensions.units
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import kotlin.math.max
import kotlin.math.min

object ImpulseResolver {

    private const val POSITIONAL_CORRECTION_ADJUSTMENT = 0.2 // This is in pixels as the unit conversion is up to the user
    private const val POSITIONAL_CORRECTION_THRESHOLD = 0.01 // This is in pixels as the unit conversion is up to the user

    // A single copy of what a StaticBody would be in terms of a RigidBody to help with calculations. It is the same
    // as a Kinematic body but always has 0 velocity.
    private val STATIC_RIGID_BODY = RigidBody.kinematic()

    fun resolve(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        mtv: Vector
    ) {
        if (p1.collider == null || p2.collider == null) return

        val p1Body = if (p1.physicsBody is StaticBody) STATIC_RIGID_BODY else p1.physicsBody
        val p2Body = if (p2.physicsBody is StaticBody) STATIC_RIGID_BODY else p2.physicsBody

        when {
            p1Body is RigidBody && p2Body is RigidBody -> {
                val (v1, v2, mtv1, mtv2) = this.resolveRigids(
                    p1Body.velocity,
                    p1.collider.restitution,
                    p1Body.inverseMass,
                    p2Body.velocity,
                    p2.collider.restitution,
                    p2Body.inverseMass,
                    mtv
                ) ?: return

                // Think about how Kinematic bodies change in calculations here
                // The resolver here is not allowed to move them, that's fine but how does math work then?
                // If a kinematic body is moving to the right and hits a player, the kinematic body needs to keep
                // moving to the right and the player needs to absorb the full translation. I.e.,


                if (!p1Body.isKinematic) {
                    // Apply impulse vectors respectively if the bodies are not Kinematic (or Static)
                    p1Body.velocity = v1
                }
                if (!p2Body.isKinematic) {
                    p2Body.velocity = v2
                }

                // Shift each proxy by the minimum amount needed to separate them
                p1.translate(mtv1.x, mtv1.y)
                p2.translate(mtv2.x, mtv2.y)
            }
            else -> {
                // No other cases right now but this leaves room for fluid bodies later.
            }
        }

    }

    fun resolveRigids(
        v1: Vector,
        r1: Double,
        im1: Double,
        v2: Vector,
        r2: Double,
        im2: Double,
        mtv: Vector
    ): RigidImpulseResolution? {
        val collisionNormal = mtv.normalized
        val relativeVelocity = v1.subtract(v2)
        val contactVelocity = relativeVelocity.dot(collisionNormal)

        // Ignore if the velocities are moving away
        if (contactVelocity > 0) return null

        // Calculate Impulse vector
        val minRestitution = min(r1, r2) // minimum restitution constant is used
        val impulse = -(1.0 + minRestitution) * contactVelocity / (im1 + im2)
        val impulseVector = collisionNormal.scale(impulse)

        // Positional correction do to eventual floating point arithmetic error
        val mag = max(mtv.magnitude - POSITIONAL_CORRECTION_THRESHOLD.units, 0.0)
        val correction = mag / (im1 + im2) * POSITIONAL_CORRECTION_ADJUSTMENT.units

        return RigidImpulseResolution(
            v1 = v1.add(impulseVector.scale(im1)),
            v2 = v2.subtract(impulseVector.scale(im2)),
            mtv1 = collisionNormal.scale(correction * im1),
            mtv2 = collisionNormal.scale(-correction * im2)
        )
    }

}