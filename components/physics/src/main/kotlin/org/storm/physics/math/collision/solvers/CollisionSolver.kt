package org.storm.physics.math.collision.solvers

import org.storm.physics.PhysicsProxy
import org.storm.physics.math.Vector

/**
 * A physics solver which calculates and applies positional and physics related changes to [PhysicsProxy]
 * objects that have collided. This interface is expected to mutate the state of objects involved in the
 * collision.
 */
interface CollisionSolver {

    /**
     * Calculates and applies a set of changes based on the given [mtv] and how [p1] and [p2] collided with
     * one another. Mutation of [p1] and [p2] should be expected.
     *
     * @param p1 [PhysicsProxy] involved in the collision
     * @param p2 [PhysicsProxy] involved in the collision
     * @param mtv Minimum Translation Vector that was calculated when the collision occurred. Directed towards
     *            p1.
     */
    fun solve(p1: PhysicsProxy, p2: PhysicsProxy, mtv: Vector)

}