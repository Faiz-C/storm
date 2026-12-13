package org.storm.physics.math.collision.solvers

import org.storm.core.extensions.units
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import kotlin.math.max

/**
 * A [PositionSolver] calculates and applies positional corrections for two [PhysicsProxy] objects
 * that have collided. This is utilized to ensure two collided shapes don't show as overlapping
 * one another.
 *
 * @param baumgarteFactor What percentage of the final correction value to use
 * @param penetrationSlop How many pixels of overlap are allowed before needing positional correction
 */
class PositionSolver(
    private val baumgarteFactor: Double = 0.2,
    private val penetrationSlop: Double = 0.01
): CollisionSolver {

    /**
     * Calculates and applies positional corrections based on the given [mtv] so that [p1] and [p2]
     * are no longer colliding (overlapping).
     *
     * @param p1 [PhysicsProxy] involved in the collision
     * @param p2 [PhysicsProxy] involved in the collision
     * @param mtv Minimum Translation Vector that was calculated when the collision occurred. Directed towards
     *            p1.
     */
    override fun solve(p1: PhysicsProxy, p2: PhysicsProxy, mtv: Vector) {
        val p1InverseMass = when (val body = p1.physicsBody) {
            StaticBody -> 0.0
            is RigidBody -> body.inverseMass
        }

        val p2InverseMass = when (val body = p2.physicsBody) {
            StaticBody -> 0.0
            is RigidBody -> body.inverseMass
        }

        // Ignore if we are dealing with two Kinematic or Static/Kinematic
        val inverseMassSum = p1InverseMass + p2InverseMass
        if (inverseMassSum == 0.0) return

        val collisionNormal = mtv.normalized

        // Positional correction do to eventual floating point arithmetic error
        val mag = max(mtv.magnitude - this.penetrationSlop.units, 0.0)
        val correction = (mag / inverseMassSum) * this.baumgarteFactor

        val p1CorrectionScalar = correction * p1InverseMass
        val p2CorrectionScalar = -correction * p2InverseMass

        // Shift each proxy by the minimum amount needed to separate them. In the case of Kinematic or Static
        // bodies these values would result in no changes.
        p1.translate(collisionNormal.x * p1CorrectionScalar, collisionNormal.y * p1CorrectionScalar)
        p2.translate(collisionNormal.x * p2CorrectionScalar, collisionNormal.y * p2CorrectionScalar)
    }

}