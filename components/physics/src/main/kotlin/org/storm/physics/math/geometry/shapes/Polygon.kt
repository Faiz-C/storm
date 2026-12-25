package org.storm.physics.math.geometry.shapes

import org.storm.physics.math.geometry.Point
import org.storm.core.graphics.render.RenderContext
import org.storm.physics.math.Interval
import org.storm.physics.math.Vector
import org.storm.physics.math.geometry.Line
import kotlin.math.acos
import kotlin.math.max
import kotlin.math.min

/**
 * Represents a polygon with N vertices in 2D space. Vertices are supplied in clockwise order such that edges would be
 * (v_i, v_i+1).
 *
 * Calculate if it's convex just calculate all interior angles are <= 180
 */
open class Polygon(vararg vertices: Point): CollidableShape {

    companion object {
        private const val RAY_CASTING_EPSILON = 0.00001
    }

    // Order and uniqueness matters for vertices
    val vertices: List<Point> = run {
        val vertices = vertices.distinct()

        require(vertices.size > 2) { "a polygon must have a minimum of 3 distinct vertices" }

        val first = vertices.first()

        // May want to revisit this if it causes problems
        require(vertices.any { it.x != first.x } || vertices.any { it.y != first.y }) {
            "Not all vertices can fall on the same x or y coordinate"
        }

        vertices
    }

    // e_i = <v_i, v_{i+1}> and e_V = <v, v_0> where v_i is the ith vertex of the polygon.
    val edges: List<Line> = (0 until this.vertices.size - 1)
        .map { Line(vertices[it], vertices[it + 1]) }
        .plus(Line(vertices.last(), vertices.first()))

    val isConvex: Boolean = checkConvex()

    override val center: Point = findCenter()

    /**
     * @param p point to check against
     * @return the vertex (Point) of the ConvexPolygon which is closest to p
     */
    fun getClosestVertex(p: Point): Point {
        var min = Double.POSITIVE_INFINITY
        var nearest = vertices[0]

        vertices.forEach {
            val d = p.getSquaredDistance(it)
            if (d < min) {
                min = d
                nearest = it
            }
        }

        return Point(nearest.x, nearest.y)
    }

    /**
     * Returns the projection of this Polygon onto the given axis
     *
     * The projection of a Polygon on a given axis is the 1d line segment (or interval)
     * [A, B] where A = min dot product between the axis and the vertices of the polygon
     * and B = max dot product between the axis and the vertices of the polygon
     *
     * @param axis the vector axis to project onto
     * @return Interval representing the projection
     */
    override fun project(axis: Vector): Interval {
        var min = Double.POSITIVE_INFINITY

        // Normally 0.0 is fine because 2D computer graphics use positive axes for the visible screen. However,
        // this helps covers all cases including negative positioning.
        var max = Double.NEGATIVE_INFINITY

        this.vertices.forEach {
            val d = axis.dot(it.toVector())
            if (d < min) min = d
            if (d > max) max = d
        }

        return Interval(min, max)
    }

    override fun boundary(): AABB {
        var minX = Double.MAX_VALUE
        var minY = Double.MAX_VALUE
        var maxX = Double.MIN_VALUE
        var maxY = Double.MIN_VALUE

        this.vertices.forEach { v ->
            if (v.x < minX) minX = v.x
            if (v.y < minY) minY = v.y
            if (v.x > maxX) maxX = v.x
            if (v.y > maxY) maxY = v.y
        }

        return AABB(
            x = minX,
            y = minY,
            width = maxX - minX,
            height = maxY - minY
        )
    }

    /**
     * An implementation of contains for a generic polygon using the Ray Casting Algorithm
     *
     * @param p Point to check
     * @return true if p is contained within the convex polygon
     */
    override operator fun contains(p: Point): Boolean {
        val totalIntersections = edges
            // Only look for non-horizontal edges
            .filter { it.start.y != it.end.y }
            .map { castRay(p, it) }
            .fold(0) { acc, it -> acc + it }
        return totalIntersections and 1 != 0 // Check if odd
    }

    override fun translate(dx: Double, dy: Double) {
        this.vertices.forEach { point -> point.translate(dx, dy) }
        this.edges.forEach { edge -> edge.translate(dx, dy) }
        this.center.translate(dx, dy)
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        val coordinates = DoubleArray(vertices.size * 2)

        var i = 0
        for ((x, y) in this.vertices) {
            coordinates[i++] = x
            coordinates[i++] = y
        }

        context.drawPolygon(coordinates)
    }

    override fun toString(): String = "Polygon(vertices=${this.vertices})"

    /**
     * @return calculates and returns the centre of a generic ConvexPolygon
     */
    private fun findCenter(): Point {
        var xNumerator = 0.0
        var yNumerator = 0.0
        var denominator = 0.0
        val vertexCount = vertices.size

        this.vertices.forEachIndexed { i, vertex ->
            val (x, y) = vertex


            // Neighbouring Vertex
            val (nx, ny) = if (i == vertexCount - 1) vertices[0] else vertices[i + 1]

            // Calculate the determinant of the follow 2x2 matrix
            // [a b] = [x   y]
            // [c d] = [nx ny]
            // --> ad - bc = x * ny - y * nx
            val det = x * ny - y * nx
            xNumerator += (x + nx) * det
            yNumerator += (y + ny) * det
            denominator += det
        }

        return Point(xNumerator / (3 * denominator), yNumerator / (3 * denominator))
    }

    /**
     * @param point Point to ray cast
     * @param edge edge (Line) to check against
     * @return 1 iff the ray cast of the given point passes through the given edge, 0 otherwise
     */
    private fun castRay(point: Point, edge: Line): Int {
        // Get the highest and lowest points
        val (hx, hy) = if (edge.end.y > edge.start.y) edge.end else edge.start
        val (lx, ly) = if (edge.end.y > edge.start.y) edge.start else edge.end

        // Considering "on vertex" case
        val p = if (point.y == hy || point.y == ly) Point(point.x, point.y + RAY_CASTING_EPSILON) else point

        if (p.y > hy || p.y < ly || p.x > max(hx, lx)) return 0

        if (p.x < min(hx, lx)) return 1

        // dividing a double by 0 --> INFINITY
        val higherLowerSlope = (hy - ly) / (hx - lx)
        val startLowerSlope = (p.y - ly) / (p.x - lx)

        return if (startLowerSlope >= higherLowerSlope) 1 else 0
    }

    private fun checkConvex(): Boolean {
        // Check all interior angles are less than 180 degrees or pi radians
        val n = vertices.size
        for (i in 0..<n) {
            val p1 = vertices[i]
            val p2 = vertices[(i + 1) % n]
            val p3 = vertices[(i + 2) % n]

            val v1 = Vector(p2, p1)
            val v2 = Vector(p2, p3)

            val angle = acos(v1.dot(v2) / (v1.magnitude * v2.magnitude))

            if (angle > Math.PI) {
                return false
            }
        }

        return true
    }

}
