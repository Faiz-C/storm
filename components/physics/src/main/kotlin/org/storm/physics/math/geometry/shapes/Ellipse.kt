package org.storm.physics.math.geometry.shapes

import org.storm.core.extensions.pixels
import org.storm.core.graphics.render.RenderContext
import org.storm.physics.math.geometry.Point
import org.storm.physics.math.Interval
import org.storm.physics.math.Vector
import kotlin.math.sqrt

/**
 * An axis aligned ellipse
 */
open class Ellipse(
    override val center: Point,
    val width: Double,
    val height: Double
): CollidableShape {

    constructor(x: Double, y: Double, width: Double, height: Double) : this(Point(x, y), width, height)

    override fun project(axis: Vector): Interval {
        val centerProjection = this.center.toVector().dot(axis)
        val radiusProjection = sqrt((this.width * this.width) * (axis.x * axis.x) + (this.height * this.height) * (axis.y * axis.y))
        return Interval(centerProjection - radiusProjection, centerProjection + radiusProjection)
    }

    override fun boundary(): AABB {
        return AABB(
            x = this.center.x - this.width / 2,
            y = this.center.y - this.height / 2,
            width = this.width,
            height = this.height
        )
    }

    override fun contains(p: Point): Boolean {
        val widthSquared = this.width * this.width
        val heightSquared = this.height * this.height
        val xDistance = p.x - this.center.x
        val yDistance = p.y - this.center.y

        return heightSquared * xDistance * xDistance + widthSquared * yDistance * yDistance <= widthSquared * heightSquared
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        context.drawEllipse(
            (x + center.x - width / 2).pixels,
            (y + center.y - height / 2).pixels,
            width.pixels,
            height.pixels
        )
    }

    override fun translate(dx: Double, dy: Double) {
        this.center.translate(dx, dy)
    }

}