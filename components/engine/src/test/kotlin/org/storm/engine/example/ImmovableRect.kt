package org.storm.engine.example

import org.storm.core.graphics.render.Renderable
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.render.brush.Color
import org.storm.engine.physicsProxyAABB
import org.storm.physics.PhysicsProxy

class ImmovableRect(
    x: Double,
    y: Double,
    width: Double,
    height: Double
): Renderable {

    val proxy: PhysicsProxy = physicsProxyAABB(x, y, width, height, Double.POSITIVE_INFINITY, 1.0)

    override fun render(context: RenderContext, x: Double, y: Double) {
        context.withSettings(context.settings.copy(color = Color(255.0, 0.0, 0.0, 1.0))) {
            proxy.collider?.render(context, x, y)
        }
    }

}
