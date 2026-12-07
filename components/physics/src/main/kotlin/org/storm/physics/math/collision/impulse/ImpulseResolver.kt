package org.storm.physics.math.collision.impulse

import org.storm.core.extensions.units
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import kotlin.math.max
import kotlin.math.min

/**
 * Offers impulse resolution between two [PhysicsProxy] objects.
 */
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
                this.resolveRigids(p1, p2, mtv)
            }
            else -> {
                // No other cases right now but this leaves room for fluid bodies later.
                throw UnsupportedOperationException(
                    "Impulse Resolution between ${p1.physicsBody::class.simpleName} and ${p2.physicsBody::class.simpleName} not supported"
                )
            }
        }
    }

    internal fun resolveRigids(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        mtv: Vector
    ) {
        val b1 = p1.physicsBody as RigidBody
        val b2 = p2.physicsBody as RigidBody
        val c1 = p1.collider!!
        val c2 = p2.collider!!

        val collisionNormal = mtv.normalized
        val relativeVelocity = b1.velocity.subtract(b2.velocity)
        val contactVelocity = relativeVelocity.dot(collisionNormal)

        // Ignore if the velocities are moving away
        if (contactVelocity > 0) return

        // Ignore if we are dealing with two Kinematic or Static/Kinematic
        val inverseMassSum = b1.inverseMass + b2.inverseMass
        if (inverseMassSum == 0.0) return

        // Calculate Impulse vector
        val minRestitution = min(c1.restitution, c2.restitution) // minimum restitution constant is used
        val impulse = -(1.0 + minRestitution) * contactVelocity / inverseMassSum
        val impulseVector = collisionNormal.scale(impulse)

        // Positional correction do to eventual floating point arithmetic error
        val mag = max(mtv.magnitude - POSITIONAL_CORRECTION_THRESHOLD.units, 0.0)
        val correction = mag / inverseMassSum * POSITIONAL_CORRECTION_ADJUSTMENT.units

        val p1CorrectionVector = collisionNormal.scale(correction * b1.inverseMass)
        val p2CorrectionVector = collisionNormal.scale(-correction * b2.inverseMass)

        // Apply impulse vectors respectively. In the case of Kinematic or Static bodies these values
        // calculate to no changes
        b1.velocity = b1.velocity.add(impulseVector.scale(b1.inverseMass))
        b2.velocity = b2.velocity.subtract(impulseVector.scale(b2.inverseMass))

        // Shift each proxy by the minimum amount needed to separate them. In the case of Kinematic or Static
        // bodies these values would calculate to no changes.
        p1.translate(p1CorrectionVector.x, p1CorrectionVector.y)
        p2.translate(p2CorrectionVector.x, p2CorrectionVector.y)
    }

}