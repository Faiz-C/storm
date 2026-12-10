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

    /**
     * Resolves the collision of two [PhysicsProxy] objects with [org.storm.physics.math.collision.Collider]s using
     * standard impulse resolution. This method will modify data on the [PhysicsProxy] such as velocity and positional
     * data.
     *
     * @param p1 [PhysicsProxy] to resolve
     * @param p2 [PhysicsProxy] to resolve
     * @param mtv Minimum Translation Vector that was calculated when the collision occurred
     */
    fun resolve(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        mtv: Vector
    ) {
        val p1Body = if (p1.physicsBody is StaticBody) this.STATIC_RIGID_BODY else p1.physicsBody
        val p2Body = if (p2.physicsBody is StaticBody) this.STATIC_RIGID_BODY else p2.physicsBody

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

    /**
     * Calculates and applies impulse resolution for rigid bodies. Both [p1] and [p2] must use [RigidBody] objects and
     * have [org.storm.physics.math.collision.Collider] objects, otherwise this method cannot perform any calculation.
     *
     * Mutates the velocity and positions of [p1] and [p2].
     *
     * @param p1 [PhysicsProxy] to resolve
     * @param p2 [PhysicsProxy] to resolve
     * @param mtv Minimum Translation Vector that was calculated when the collision occurred
     */
    internal fun resolveRigids(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        mtv: Vector
    ) {
        val b1 = p1.physicsBody as? RigidBody ?: return
        val b2 = p2.physicsBody as? RigidBody ?: return
        val c1 = p1.collider ?: return
        val c2 = p2.collider ?: return

        val collisionNormal = mtv.normalized
        val relativeVelocity = b1.velocity.subtract(b2.velocity)
        val contactVelocity = relativeVelocity.dot(collisionNormal)

        // Ignore if the velocities are moving away (> 0), or they are resting/sliding next to each other (== 0).
        if (contactVelocity >= 0) return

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
        // result in no changes
        b1.velocity = b1.velocity.add(impulseVector.scale(b1.inverseMass))
        b2.velocity = b2.velocity.subtract(impulseVector.scale(b2.inverseMass))

        // Shift each proxy by the minimum amount needed to separate them. In the case of Kinematic or Static
        // bodies these values would result in no changes.
        p1.translate(p1CorrectionVector.x, p1CorrectionVector.y)
        p2.translate(p2CorrectionVector.x, p2CorrectionVector.y)
    }

}