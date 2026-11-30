package org.storm.core.graphics.transform

import org.storm.core.utils.linearAngleInterpolation
import org.storm.core.utils.linearInterpolate
import kotlin.math.abs

class Transform(
    val sim: SimulationTransform = SimulationTransform(),
    val render: RenderTransform = RenderTransform()
) {

    constructor(builder: SimulationTransform.Data.() -> Unit) : this() {
        this.sim.current.builder()
    }

    /**
     * Converts simulation transform information to render transform information for game entities to use.
     *
     * @param alpha a value between [0.0, 1.0] which represents how far along the game logic is to the next complete cycle.
     */
    fun updateRenderTransform(alpha: Double) {
        // First interpolate the scale, as we will be applying this across other data values
        val isx = linearInterpolate(sim.previous.xScale, sim.current.xScale, alpha)
        val isy = linearInterpolate(sim.previous.yScale, sim.current.yScale, alpha)

        // Interpolate and scale the other data values
        render.x = linearInterpolate(sim.previous.x, sim.current.x, alpha)
        render.y = linearInterpolate(sim.previous.y, sim.current.y, alpha)
        render.width = linearInterpolate(sim.previous.width, sim.current.width, alpha) * abs(isx)
        render.height = linearInterpolate(sim.previous.height, sim.current.height, alpha) * abs(isy)
        render.rotation = linearAngleInterpolation(sim.previous.rotation, sim.current.rotation, alpha)
        render.flipX = isx < 0.0
        render.flipY = isy < 0.0
    }

}