package org.storm.physics.math.geometry.shapes

import org.storm.physics.math.geometry.Point
import org.storm.physics.math.Interval
import org.storm.physics.math.Vector

/**
 * A specific case of an Ellipse with the same vertical and horizontal radius.
 */
class Circle(
    center: Point,
    val radius: Double
) : Ellipse(center, radius * 2, radius * 2) {

    constructor(x: Double, y: Double, radius: Double) : this(Point(x, y), radius)

    override fun contains(p: Point): Boolean {
        return this.center.getSquaredDistance(p) <= this.radius * this.radius
    }

    override fun project(axis: Vector): Interval {
        val projectionLength = this.center.toVector().dot(axis)
        return Interval(projectionLength - this.radius, projectionLength + this.radius)
    }

    override fun toString(): String = "Circle(center = ${this.center}, radius: ${this.radius})"

}
