package org.storm.physics.math

import org.storm.core.graphics.geometry.Point
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A Vector is a representation of a mathematical vector in 2D vector space (not a geometric vector). The x and y
 * values of a Vector are arbitrary *unit* values for the 2D space. They may not be 1:1 with pixels on the screen.
 */
class Vector(
    x: Double,
    y: Double
) {

    companion object {
        val ZERO_VECTOR = Vector(0.0, 0.0)
        val UNIT_NORTH = Vector(0.0, -1.0)
        val UNIT_NORTH_EAST = Vector(1.0, -1.0)
        val UNIT_EAST = Vector(1.0, 0.0)
        val UNIT_SOUTH_EAST = Vector(1.0, 1.0)
        val UNIT_SOUTH = Vector(0.0, 1.0)
        val UNIT_SOUTH_WEST = Vector(-1.0, 1.0)
        val UNIT_WEST = Vector(-1.0, 0.0)
        val UNIT_NORTH_WEST = Vector(-1.0, -1.0)

        private const val COMPARISON_DELTA = 0.0001
    }

    constructor(start: Point, end: Point) : this(end.x - start.x, end.y - start.y)

    var x: Double = x
        set(value) {
            if (field == value) return
            field = value
            this.magnitude = Double.NaN
        }

    var y: Double = y
        set(value) {
            if (field == value) return
            field = value
            this.magnitude = Double.NaN
        }

    val squaredMagnitude: Double get() = this.dot(this)

    // Purposely we don't calculate this unless needed as it is expensive and not always needed
    var magnitude: Double = Double.NaN
        get() {
            // Vectors in our use cases will always have a finite magnitude so this check is safe
            if (field.isNaN()) {
                field = sqrt(this.squaredMagnitude)
            }
            return field
        }
        private set

    // Returns a copy of this Vector that is normalized
    val normalized: Vector get() {
        val original = this.copy()
        original.scale(1 / this.magnitude)
        return original
    }

    // Clockwise normal (< -y, x >) of this Vector
    val clockwiseNormal: Vector get() = Vector(this.y, -this.x)

    // Counterclockwise normal (< y, -x >) of this Vector
    val counterClockwiseNormal: Vector get() = Vector(-this.y, this.x)

    /**
     * @param v Vector to project onto
     * @return the projection of this Vector onto Vector u
     */
    fun projection(v: Vector): Vector {
        val original = this.copy()
        original.scale(original.dot(v) / this.squaredMagnitude)
        return original
    }

    /**
     * @param v Vector to dot product with
     * @return the dot product between the two Vectors
     */
    fun dot(v: Vector): Double {
        return this.x * v.x + this.y * v.y
    }

    /**
     * @param factor scalar factor to multiply the vector by
     * @return This Vector scaled by the given factor
     */
    fun scale(factor: Double): Vector {
        this.x *= factor
        this.y *= factor
        return this
    }

    /**
     * @return This Vector normalized
     */
    fun normalize(): Vector {
        return this.scale(1 / this.magnitude)
    }

    /**
     * Scales this Vector to the given [newMagnitude].
     *
     * @param newMagnitude new magnitude wanted for the Vector
     * @return This Vector scaled to the given [newMagnitude]
     */
    fun scaleToMagnitude(newMagnitude: Double): Vector {
        return if (this == ZERO_VECTOR) {
            ZERO_VECTOR
        } else {
            this.scale(newMagnitude / this.magnitude)
        }
    }

    /**
     * @return This Vector flipped to face the opposite direction (180 degrees flip)
     */
    fun flip(): Vector {
        return this.scale(-1.0)
    }

    /**
     * @param point Point to rotate around
     * @param angle angle in radians to rotate by
     * @return This Vector rotated by the given angle *anticlockwise* around the given Point.
     */
    fun rotate(point: Point, angle: Double): Vector {
        val cx = this.x
        val cy = this.y
        this.x = cos(angle) * (cx - point.x) - sin(angle) * (cy - point.y) + point.x
        this.y = sin(angle) * (cx - point.x) + cos(angle) * (cy - point.y) + point.y
        return this
    }

    /**
     * @param angle angle in radians to rotate by
     * @return This Vector rotated by the given angle *anticlockwise* around the origin
     */
    fun rotate(angle: Double): Vector {
        return this.rotate(Point(0.0, 0.0), angle)
    }

    /**
     * @param point Point to face
     * @return This Vector rotated to face the given Point.
     */
    fun rotateTo(point: Point): Vector {
        return rotate(atan2(abs(this.x - point.x), abs(this.y - point.y)))
    }

    /**
     * @param x x coordinate to set the value to
     * @param y y coordinate to set the value to
     * @return This Vector with updated x and y values
     */
    fun set(x: Double, y: Double): Vector {
        this.x = x
        this.y = y
        return this
    }

    /**
     * @param v Vector to match x and y values with
     * @return This Vector with updated x and y values
     */
    fun set(v: Vector): Vector {
        return this.set(v.x, v.y)
    }

    /**
     * @param dx x value adjustment of the Vector
     * @param dy y value adjustment of the Vector
     * @return This Vector with the (dx, dy) values added to it
     */
    fun add(dx: Double, dy: Double): Vector {
        this.x += dx
        this.y += dy
        return this
    }

    /**
     * @param dx x value adjustment of the Vector
     * @param dy y value adjustment of the Vector
     * @return This Vector with the (dx, dy) values subtracted from it
     */
    fun subtract(dx: Double, dy: Double): Vector {
        this.x -= dx
        this.y -= dy
        return this
    }

    /**
     * Adds the given Vector to this Vector.
     *
     * @param v Vector to add
     * @return This Vector with the given Vector added to it
     */
    fun add(v: Vector): Vector {
        return this.add(v.x, v.y)
    }

    /**
     * @param v Vector to subtract
     * @return This Vector with the given Vector subtracted from it
     */
    fun subtract(v: Vector): Vector {
        return this.subtract(v.x, v.y)
    }

    /**
     * @return a Point object of this Vector
     */
    fun toPoint(): Point = Point(x, y)

    /**
     * Returns a new Vector that is a copy of this Vector except you can override
     * its x and y values.
     *
     * @return A copy of this Vector with x and y values potentially modified
     */
    fun copy(x: Double = this.x, y: Double = this.y): Vector {
        return Vector(x, y)
    }

    operator fun plusAssign(v: Vector) {
        this.add(v)
    }

    operator fun minusAssign(v: Vector) {
        this.subtract(v)
    }

    operator fun timesAssign(factor: Double) {
        this.scale(factor)
    }

    operator fun times(vector: Vector) = this.dot(vector)

    operator fun component1(): Double = this.x

    operator fun component2(): Double = this.y

    // For some reason, -0.0 and +0.0 with the Double.equals breaks and returns false when it should return true
    // based on IEEE standard. Need to override that here.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Vector) return false

        return abs(this.x - other.x) < COMPARISON_DELTA && abs(this.y - other.y) < COMPARISON_DELTA
    }

    override fun hashCode(): Int {
        return 31 * (this.x / COMPARISON_DELTA).toInt() * (this.y / COMPARISON_DELTA).toInt()
    }

    override fun toString(): String {
        return "Vector(x=${this.x}, y=${this.y})"
    }
}