package org.storm.physics

import org.storm.core.graphics.geometry.Geometric
import org.storm.core.transform.Transform
import org.storm.physics.body.PhysicsBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.collision.Collider

/**
 * Encapsulates all data that is needed by the [StormPhysicsEngine] to process physics for a game object.
 */
data class PhysicsProxy(
    val transform: Transform,
    val physicsBody: PhysicsBody = StaticBody,
    val collider: Collider? = null,
    val owner: Any? = null
): Geometric {

    override fun translate(dx: Double, dy: Double) {
        this.transform.sim.translate(dx, dy)
        this.collider?.translate(dx, dy)
    }

}
