package org.storm.core.transform

import org.storm.core.utils.linearAngleInterpolation
import org.storm.core.utils.linearInterpolate
import kotlin.math.abs

/**
 * A transform holds onto the spatial and positional data for a game object. Any object which wants a graphical
 * representation within a game should use this.
 *
 * [SimulationTransform] should be utilized to modify data during logical processes in your game while [RenderTransform]
 * will be updated and available at the time of rendering and should be used to determine where to render the game
 * object.
 */
class Transform(
    val sim: SimulationTransform = SimulationTransform(),
    val render: RenderTransform = RenderTransform()
) {

    constructor(
        x: Double,
        y: Double,
        rotation: Double = 0.0,
        xScale: Double = 1.0,
        yScale: Double = 1.0
    ): this() {
        this.sim.current.x = x
        this.sim.current.y = y
        this.sim.current.rotation = rotation
        this.sim.current.xScale = xScale
        this.sim.current.yScale = yScale
    }

    constructor(builder: SimulationTransform.Data.() -> Unit) : this() {
        this.sim.current.builder()
    }

    /**
     * Converts simulation transform information to render transform information for game entities to use.
     *
     * @param alpha a value between [0.0, 1.0] which represents how far along the game logic is to the next complete cycle.
     */
    fun updateRenderTransform(alpha: Double) {
        require(alpha in 0.0 .. 1.0) {
            "alpha value must be in range [0.0, 1.0]"
        }

        // Interpolate and scale the other data values
        render.x = linearInterpolate(sim.previous.x, sim.current.x, alpha)
        render.y = linearInterpolate(sim.previous.y, sim.current.y, alpha)
        render.rotation = linearAngleInterpolation(sim.previous.rotation, sim.current.rotation, alpha)
        render.xScale = linearInterpolate(sim.previous.xScale, sim.current.xScale, alpha)
        render.yScale = linearInterpolate(sim.previous.yScale, sim.current.yScale, alpha)
        render.flipX = render.xScale < 0.0
        render.flipY = render.yScale < 0.0
    }

}