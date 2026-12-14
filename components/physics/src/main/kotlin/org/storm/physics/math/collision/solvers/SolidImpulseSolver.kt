package org.storm.physics.math.collision.solvers

import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import kotlin.math.min

/**
 * A physics solver which calculates and applies the change in velocity that two solid [PhysicsProxy] objects would
 * experience when the collide into one another.
 */
object SolidImpulseSolver: CollisionSolver {

    /**
     * Calculates and applies velocity changes based on how [p1] and [p2] collided with one another.
     *
     * @param p1 [PhysicsProxy] involved in the collision
     * @param p2 [PhysicsProxy] involved in the collision
     * @param mtv Minimum Translation Vector that was calculated when the collision occurred. Directed towards
     *            p1.
     */
    override fun solve(p1: PhysicsProxy, p2: PhysicsProxy, mtv: Vector) {

        // This really shouldn't be called if there are no colliders on the proxies but let's just be defensive
        val c1 = p1.collider ?: return
        val c2 = p2.collider ?: return

        // Extract the needed properties from each body. Doing it this way to avoid creating too unneeded objects
        val p1InverseMass: Double
        val p1Velocity: Vector
        val p2InverseMass: Double
        val p2Velocity: Vector

        when (val body = p1.physicsBody) {
            is RigidBody -> {
                p1InverseMass = body.inverseMass
                p1Velocity = body.velocity
            }
            StaticBody -> {
                p1InverseMass = 0.0
                p1Velocity = Vector.ZERO_VECTOR
            }
        }

        when (val body = p2.physicsBody) {
            is RigidBody -> {
                p2InverseMass = body.inverseMass
                p2Velocity = body.velocity
            }
            StaticBody -> {
                p2InverseMass = 0.0
                p2Velocity = Vector.ZERO_VECTOR
            }
        }

        // Ignore if we are dealing with two Kinematic or Static/Kinematic
        val inverseMassSum = p1InverseMass + p2InverseMass
        if (inverseMassSum == 0.0) return

        val collisionNormal = mtv.normalized
        val relativeVelocity = p1Velocity.copy().subtract(p2Velocity)
        val contactVelocity = relativeVelocity.dot(collisionNormal)

        // Ignore if the velocities are moving away (> 0), or they are resting/sliding next to each other (== 0).
        if (contactVelocity >= 0) return

        // Calculate Impulse vector
        val minRestitution = min(c1.restitution, c2.restitution) // minimum restitution constant is used
        val impulse = -(1.0 + minRestitution) * contactVelocity / inverseMassSum
        val p1Impulse = impulse * p1InverseMass
        val p2Impulse = impulse * p2InverseMass

        // Apply impulse vectors respectively. In the case of Kinematic or Static bodies these values
        // result in no changes
        p1Velocity.add(collisionNormal.x * p1Impulse, collisionNormal.y * p1Impulse)
        p2Velocity.subtract(collisionNormal.x * p2Impulse, collisionNormal.y * p2Impulse)
    }

}