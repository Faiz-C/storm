package org.storm.core.transform

import org.storm.core.graphics.geometry.Geometric

data class SimulationTransform(
    val current: Data = Data(),
    val previous: Data = Data()
): Geometric {

    data class Data(
        var x: Double = 0.0,
        var y: Double = 0.0,
        var rotation: Double = 0.0,
        var xScale: Double = 1.0,
        var yScale: Double = 1.0
    )

    /**
     * Saves the current position of the transform.
     */
    fun save() {
        this.previous.x = this.current.x
        this.previous.y = this.current.y
        this.previous.rotation = this.current.rotation
        this.previous.xScale = this.current.xScale
        this.previous.xScale = this.current.yScale
    }

    /**
     * Restores the position of the transform from the last save point.
     */
    fun restore() {
        this.current.x = this.previous.x
        this.current.y = this.previous.y
        this.current.rotation = this.previous.rotation
        this.current.xScale = this.previous.xScale
        this.current.yScale = this.previous.yScale
    }

    /**
     * Immediately moves the transform to the given [x], [y]
     *
     * @param x the x position to move to
     * @param y the y position to move to
     */
    fun snapTo(x: Double, y: Double) {
        this.translate(x - this.current.x, y - this.current.y)
        this.save()
    }

    override fun translate(dx: Double, dy: Double) {
        this.current.x += dx
        this.current.y += dy
    }

}
