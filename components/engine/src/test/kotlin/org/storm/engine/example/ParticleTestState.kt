package org.storm.engine.example

import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.geometry.Point
import org.storm.core.input.ActionState
import org.storm.core.sound.SoundManager
import org.storm.engine.Controls
import org.storm.engine.events.EngineEvent
import org.storm.engine.events.getEngineEventStream
import org.storm.core.telemetry.TelemetryTracker
import org.storm.core.transform.Transform
import org.storm.engine.physicsProxyCircle
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.Direction
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.Circle
import java.util.concurrent.ThreadLocalRandom

class ParticleTestState : SwitchableState() {

    private val resolution = Context.RESOLUTION_IN_UNITS

    override val transforms: Set<Transform> = emptySet()

    override val proxies: Set<PhysicsProxy> = run {
        val proxies = mutableSetOf(
            PhysicsProxy(
                Transform(),
                StaticBody,
                Collider(
                    mutableMapOf(
                        "platformTop" to AABB(
                            0.0,
                            0.0,
                            resolution.width,
                            5.0.units
                        ),
                        "platformLeft" to AABB(
                            0.0,
                            0.0,
                            5.0.units,
                            resolution.height
                        ),
                        "platformRight" to AABB(
                            resolution.width - 5.units,
                            0.0,
                            5.0.units,
                            resolution.height
                        ),
                        "platformBottom" to AABB(
                            0.0,
                            resolution.height - 5.units,
                            resolution.width,
                            5.0.units
                        )
                    ),
                    1.0
                )
            )
        )

        val usedPoints: MutableSet<Point> = mutableSetOf()

        for (i in 0..400) {
            var topLeft = Point(
                ThreadLocalRandom.current().nextInt(5, (Context.RESOLUTION.width - 5).toInt()).toDouble(),
                ThreadLocalRandom.current().nextInt(5, (Context.RESOLUTION.height - 5).toInt()).toDouble()
            )

            while (usedPoints.contains(topLeft)) {
                topLeft = Point(
                    ThreadLocalRandom.current().nextInt(5, (Context.RESOLUTION.width - 5).toInt()).toDouble(),
                    ThreadLocalRandom.current().nextInt(5, (Context.RESOLUTION.height - 5).toInt()).toDouble()
                )
            }

            usedPoints.add(topLeft)
            proxies.add(physicsProxyCircle(topLeft.x, topLeft.y, 2.0, 5.0))
        }

        proxies
    }

    override fun onRegister(soundManager: SoundManager) {
        proxies.forEach {
            (it.physicsBody as? RigidBody)?.addForce(Direction.random().vector.scale(2.0.units), 0.1)
        }
    }

    override fun process(actionState: ActionState) {
        super.process(actionState)

        if (actionState.isFirstActivation(Controls.SPACE)) {
            EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
        }
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        super.render(context, x, y,)
        TelemetryTracker.render(context, x, y,)
    }

}
