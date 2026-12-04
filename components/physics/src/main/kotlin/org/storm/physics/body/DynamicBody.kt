package org.storm.physics.body

import org.storm.physics.math.Vector
import java.util.concurrent.ConcurrentHashMap

class DynamicBody(mass: Double, restitution: Double = 0.7) {

    var velocity: Vector = Vector.ZERO_VECTOR

    var mass: Double = 1.0
        set(value) {
            require(value > 0) { "mass must be > 0" }
            inverseMass = 1.0 / value
            field = value
        }

    var restitution: Double = 0.7
        set(value) {
            require(value in 0.0..1.0) { "restitution must be in the range [0, 1]" }
            field = value
        }

    var inverseMass: Double = 1.0
        private set

    private val forces: MutableMap<Vector, Double> = ConcurrentHashMap()

    init {
        this.mass = mass
        this.restitution = restitution
    }

    /**
     * Adds the force to the dynamic body for the given duration (in seconds). If the force already
     * exists then the duration is added to the existing duration. Providing no duration value
     * defaults to infinite duration.
     *
     * @param force Vector representing the force to add
     * @param duration How long to apply the force for in seconds
     */
    fun addForce(force: Vector, duration: Double = Double.POSITIVE_INFINITY) {
        this.forces.computeIfPresent(force) { _, remainingDuration ->
            remainingDuration + duration
        }
        this.forces.putIfAbsent(force, duration)
    }

    /**
     * Removes the force from the dynamic body if it exists.
     *
     * @param force Vector representing the force to remove
     */
    fun removeForce(force: Vector) {
        this.forces.remove(force)
    }

    operator fun plusAssign(force: Vector) {
        this.addForce(force)
    }

    operator fun minusAssign(force: Vector) {
        this.removeForce(force)
    }

    // TODO: This really feels like the responsibility of the physics engine. This should be
    //  more of a container class.

    /**
     * Applies accumulated forces to update the collider's velocity.
     *
     * Converts each force to acceleration (F/m), applies it to velocity, and decrements
     * the force duration. Forces with expired durations are removed.
     *
     * @param elapsedTime The time elapsed since the last update in seconds
     */
    fun applyForces(elapsedTime: Double) {
        // Using iterator approach here to handle this in one pass
        val iterator = this.forces.entries.iterator()
        while (iterator.hasNext()) {
            val (force, remainingDuration) = iterator.next()
            val acceleration = force.scale(elapsedTime / this.mass)
            this.velocity = this.velocity.add(acceleration)

            if (remainingDuration <= elapsedTime) {
                iterator.remove()
            } else {
                this.forces[force] = remainingDuration - elapsedTime
            }
        }
    }

}