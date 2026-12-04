package org.storm.physics.body

import org.storm.physics.math.Vector
import java.util.concurrent.ConcurrentHashMap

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
     * Removes the force from the dynamic body if it exists.
     *
     * @param force Vector representing the force to remove
     */
    fun removeForce(force: Vector) {
        this.forces.remove(force)
    }

    init {
        require(this.mass > 0) {
            "mass must be > 0"
        }

        this.inverseMass = 1.0 / this.mass
    }

    override fun toString(): String {
        return "RigidBody(mass=${this.mass}, inverseMass=${this.inverseMass}, velocity=${this.velocity}, forces=${this.forces})"
    }

}
