package org.storm.physics

import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.render.Renderable
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.events.CollisionEvent
import org.storm.physics.events.getCollisionEventStream
import org.storm.physics.math.Vector
import org.storm.physics.math.collision.CollisionDetector
import org.storm.physics.math.collision.CollisionResolver
import org.storm.physics.math.collision.impulse.ImpulseCollisionResolver
import org.storm.physics.math.collision.impulse.ImpulseResolver
import org.storm.physics.math.geometry.shapes.CollidableShape
import org.storm.physics.structures.QuadrantTree
import org.storm.physics.structures.SpatialDataStructure

/**
 * A PhysicsEngine is an abstract representation of a game engine's physics core. A PhysicsEngine deals with applying
 * forces to Entities within the game and dealing with standard collisions. Physics using this engine are done using
 * arbitrary units in the form of doubles, they may not be 1:1 with pixels.
 */
class PhysicsEngine(
    private val collisionStructure: SpatialDataStructure<PhysicsProxy> = QuadrantTree(
        0,
        Context.RESOLUTION_IN_UNITS.width,
        Context.RESOLUTION_IN_UNITS.height
    ),
    private val collisionResolver: CollisionResolver = ImpulseCollisionResolver
) : Renderable {

    companion object {
        private const val MINIMUM_REST_VELOCITY = 0.0001 // In pixels as the unit conversion is up to the User
    }

    var paused = false

    private val collisions: MutableSet<Pair<CollidableShape, CollidableShape>> = mutableSetOf()

    /**
     * Simulates physics for all [proxies] over the [elapsedTime] seconds
     *
     * This is the main entry point for the physics engine, called once per frame.
     * It prepares the collision detection system, then processes forces, collisions,
     * and movement for each physic proxy
     *
     * @param proxies The physic proxies to process physics for
     * @param elapsedTime The time elapsed since the last simulate call in seconds
     */
    fun simulate(proxies: Set<PhysicsProxy>, elapsedTime: Double) {
        if (this.paused) return

        setColliders(proxies)

        for (proxy in proxies) {
            processPhysics(proxy, elapsedTime)
        }
    }

    /**
     * Purely for debugging purposes
     */
    override fun render(context: RenderContext, x: Double, y: Double) {
        this.collisionStructure.render(context, 0.0, 0.0,)
    }

    /**
     * Records the fact that we checked collisions between these two CollidableShapes (e.g., collider boundaries).
     * This is used to ensure we don't over check collisions when processing.
     *
     * @param b1 [CollidableShape] included in the check
     * @param b2 [CollidableShape] included in the check
     * @return true if this is a newly recorded check, false if we have already seen it
     */
    private fun recordCollisionCheck(b1: CollidableShape, b2: CollidableShape): Boolean {
        val pair = if (b1.hashCode() > b2.hashCode()) {
            b1 to b2
        } else {
            b2 to b1
        }
        return this.collisions.add(pair)
    }

    /**
     * Creates a collision event if at least one of the two colliders has `eventOnCollision` set to true.
     *
     * @param p1 [PhysicsProxy] involved in collision
     * @param p2 [PhysicsProxy] involved in collision
     * @param b1 [CollidableShape] representing the boundary of c1 that was involved in the collision
     * @param b2 [CollidableShape] representing the boundary of c2 that was involved in the collision
     */
    private fun createCollisionEvent(
        p1: PhysicsProxy,
        p2: PhysicsProxy,
        b1: CollidableShape,
        b2: CollidableShape
    ) {
        if (p1.collider == null || p2.collider == null || (!p1.collider.eventOnCollision && !p2.collider.eventOnCollision)) return

        EventManager.getCollisionEventStream()
            .publish(CollisionEvent(p1, p2, b1, b2))
    }

    /**
     * Handles collision checks for the given [PhysicsProxy] against the rest of the loaded [PhysicsProxy] objects this
     * simulation step. This utilizes a [CollisionResolver] to handle the actual collision checking and resolution in
     * a single step.
     *
     * @param proxy [PhysicsProxy] to check and resolve collisions for
     */
    private fun processCollisions(proxy: PhysicsProxy) {
        val boundaries = proxy.collider?.boundaries ?: return

        for ((_, section) in boundaries) {
            val neighbours = this.collisionStructure.getCloseNeighbours(proxy, section)
            for ((neighbourSection, neighbour) in neighbours) {
                // Record that we have checked these sections. If they have already been recorded then
                // skip the logic below since it's already been done.
                if (!recordCollisionCheck(section, neighbourSection)) continue

                val collided = this.collisionResolver.resolve(proxy, section, neighbour, neighbourSection)

                if (!collided) continue

                // Create an event to let listeners act on the collision as needed
                createCollisionEvent(
                    proxy,
                    neighbour,
                    section,
                    neighbourSection
                )
            }
        }
    }

    /**
     * Extracts all colliders from the given [proxies] and sets them in the [collisionStructure] provided. This method
     * will first clear the previous collision states before setting any new colliders.
     *
     * @param proxies The physic proxies to process
     */
    private fun setColliders(proxies: Set<PhysicsProxy>) {
        this.collisionStructure.clear()
        this.collisions.clear()

        for (proxy in proxies) {
            val collider = proxy.collider ?: continue

            for ((_, boundary) in collider.boundaries) {
                this.collisionStructure.insert(proxy, boundary)
            }
        }
    }

    /**
     * Processes standard Physics for a given entity based on its physics data up to this point.
     *
     * @param proxy PhysicsProxy to process physics for
     * @param elapsedTime elapsed time (in seconds) since the physics of this entity was last processed
     */
    private fun processPhysics(proxy: PhysicsProxy, elapsedTime: Double) {
        when (val body = proxy.physicsBody) {
            // static bodies don't participate in physics from their lens, others will still interact with them
            StaticBody -> return
            is RigidBody -> {
                // Apply accumulated forces onto the proxy, this will adjust its velocity
                body.applyForces(elapsedTime)

                // If the entity has zero or extremely little velocity then consider it at rest. This means we DON'T check collision
                val minimumRestVelocity = MINIMUM_REST_VELOCITY.units
                if (body.velocity.squaredMagnitude < minimumRestVelocity * minimumRestVelocity) return

                // Check for collisions if needed
                processCollisions(proxy)

                // At this point the velocity of the rigid body should be updated and we can translate by it
                proxy.translate(body.velocity.x, body.velocity.y)
            }
        }
    }

}
