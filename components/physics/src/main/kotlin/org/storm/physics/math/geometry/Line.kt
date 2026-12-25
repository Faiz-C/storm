package org.storm.physics.math.geometry

import org.storm.core.extensions.pixels
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.render.Renderable
import org.storm.physics.math.Vector
import kotlin.math.sqrt

/**
 * Represents a finite line segment in 2D space.
 */
class Line(start: Point, end: Point): Geometric, Renderable {

    val start = start.copy()
    val end = end.copy()

    val vectorFromStart: Vector = Vector(this.start, this.end)
    val vectorFromEnd: Vector = Vector(this.end, this.start)

    // The squared length of this LineSegment
    val squaredLength: Double = run {
        val xDiff = end.x - start.x
        val yDiff = end.y - start.y
        xDiff * xDiff + yDiff * yDiff
    }

    val length: Double = sqrt(this.squaredLength)

    constructor(x1: Double, y1: Double, x2: Double, y2: Double) : this(Point(x1, y1), Point(x2, y2))

    /**
     * @param p Point to check
     * @return Point on this LineSegment closest to p
     */
    fun getClosestPoint(p: Point): Point {
        val startToP = Vector(start, p)
        val (x, y) = this.vectorFromStart.projection(startToP)
        return Point(this.start.x + x, this.start.y + y)
    }

    /**
     * @param p Point to check
     * @return true if p is on the LineSegment, false otherwise
     */
    operator fun contains(p: Point): Boolean {
        return this.start.getDistance(p) + p.getDistance(end) == this.length
    }

    override fun translate(dx: Double, dy: Double) {
        this.start.translate(dx, dy)
        this.end.translate(dx, dy)
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        context.drawLine(
            (x + start.x).pixels,
            (y + start.y).pixels,
            end.x.pixels,
            end.y.pixels
        )
    }

    override fun toString(): String = "Line(start=${this.start}, end=${this.end})"

}
