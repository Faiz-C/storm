package org.storm.physics.math.collision

import org.storm.core.graphics.render.Renderable
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.geometry.Geometric
import org.storm.physics.math.geometry.shapes.CollidableShape

/**
 * A [Collider] encapsulates collision data for a game object. This is utilized by the [org.storm.physics.math.collision.detectors.SeparationAxisTheoremCollisionDetector]
 * and the [org.storm.physics.StormPhysicsEngine] to check for collisions between objects.
 */
class Collider(
    val boundaries: MutableMap<String, CollidableShape>,
    val restitution: Double,
    val eventOnCollision: Boolean = false
) : Geometric, Renderable {

    companion object {
        private const val SINGLE_BOUNDARY = "single-boundary"
    }

    constructor(
        boundary: CollidableShape,
        restitution: Double,
        eventOnCollision: Boolean = false
    ): this(mutableMapOf(SINGLE_BOUNDARY to boundary), restitution, eventOnCollision)

    val boundary: CollidableShape? get() = this.boundaries[SINGLE_BOUNDARY]

    init {
        require(this.restitution in 0.0..1.0) {
            "restitution must be in the range [0, 1]"
        }
    }

    /**
     * Mainly for debugging.
     */
    override fun render(context: RenderContext, x: Double, y: Double) {
        this.boundaries.forEach { (_, boundary) ->
            boundary.render(context, x, y,)
        }
    }

    override fun translate(dx: Double, dy: Double) {
        this.boundaries.forEach { (_, boundary) ->
            boundary.translate(dx, dy)
        }
    }

    override fun toString(): String {
        return "Collider(boundaries=${this.boundaries}, restitution=${this.restitution}, eventOnCollision=${this.eventOnCollision})"
    }

}