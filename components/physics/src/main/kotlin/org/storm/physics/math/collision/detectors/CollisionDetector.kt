package org.storm.physics.math.collision.detectors

import org.storm.physics.math.Vector
import org.storm.physics.math.geometry.shapes.CollidableShape

/**
 * Detects collisions between two [CollidableShape] objects and calculates the minimum translation vector
 * if a collision happens.
 */
interface CollisionDetector {

    /**
     * @return the Minimum Translation Vector (Zero Vector if no collision) calculated from the collision
     */
    fun calculateMtv(s1: CollidableShape, s2: CollidableShape): Vector

    /**
     * @return true if the two shapes collide, false otherwise
     */
    fun collided(s1: CollidableShape, s2: CollidableShape): Boolean

}