package org.storm.physics.body

import org.storm.physics.math.Vector
import java.util.concurrent.ConcurrentHashMap
import kotlin.text.set

/**
 * A [RigidBody] is a [PhysicsBody] which is dynamic, but holds its internal structure when forces are applied to it.
 * This represents solid, non-squishy, objects. In other words, given two points on the body the distance between them
 * will not change as forces act on the body.
 */
class RigidBody(val mass: Double): PhysicsBody {

    companion object {

        /**
         * Helpful shortcut for producing a Kinematic [PhysicsBody] which is simply a [RigidBody] with infinite mass.
         * With infinite mass forces *do not act on it* and it is up to user code to adjust its velocity.
         */
        fun kinematic(): RigidBody {
            return RigidBody(Double.POSITIVE_INFINITY)
        }

    }

    var velocity: Vector = Vector.ZERO_VECTOR

    val inverseMass: Double

    val forces: Map<Vector, Double>
        field = ConcurrentHashMap()

    val isKinematic: Boolean = this.mass == Double.POSITIVE_INFINITY

    init {
        require(this.mass > 0) {
            "mass must be > 0"
        }

        this.inverseMass = 1.0 / this.mass
    }

    /**
     * Adds the force to the rigid body for the given duration (in seconds). If the force already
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
     * Removes the force from the rigid body if it exists.
     *
     * @param force Vector representing the force to remove
     */
    fun removeForce(force: Vector) {
        this.forces.remove(force)
    }

    /**
     * Applies accumulated forces to update the body's velocity.
     *
     * Converts each force to acceleration (F/m), applies it to velocity, and decrements
     * the force duration. Forces with expired durations are removed.
     *
     * @param elapsedTime The time elapsed since the last call in seconds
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

    override fun toString(): String {
        return "RigidBody(mass=${this.mass}, inverseMass=${this.inverseMass}, velocity=${this.velocity}, forces=${this.forces})"
    }

}
