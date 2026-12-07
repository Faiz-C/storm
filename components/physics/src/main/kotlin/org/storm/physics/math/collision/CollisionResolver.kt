package org.storm.physics.math.collision

import org.storm.physics.PhysicsProxy
import org.storm.physics.math.geometry.shapes.CollidableShape

/**
 * Checks and resolves collisions between two [PhysicsProxy] objects.
 */
fun interface CollisionResolver {

    /**
     * Checks for a collision between [p1] and [p2] through their boundaries [s1] and [s2]. If one is found then
     * resolves it.
     *
     * @param p1 [PhysicsProxy] to check against
     * @param s1 [CollidableShape] boundary of [p1] to check against
     * @param p2 [PhysicsProxy] to check against
     * @param s2 [CollidableShape] boundary of [p2] to check against
     * @return true if a collision between [p1] and [p2] occurred and was resolved, false otherwise
     */
    fun resolve(
        p1: PhysicsProxy,
        s1: CollidableShape,
        p2: PhysicsProxy,
        s2: CollidableShape
    ): Boolean

}