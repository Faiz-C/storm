package org.storm.engine.example

import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.physics.math.geometry.Point
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.render.brush.Color
import org.storm.core.input.ActionState
import org.storm.core.sound.SoundManager
import org.storm.core.transform.Transform
import org.storm.engine.Controls
import org.storm.engine.events.EngineEvent
import org.storm.engine.events.getEngineEventStream
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Direction
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.Circle

class MultiPartBoundaryState : SwitchableState() {

    private val resolution = Context.RESOLUTION_IN_UNITS

    private val boundingBox = PhysicsProxy(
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
                "platformRight" to AABB(
                    0.0,
                    0.0,
                    5.0.units,
                    resolution.height
                ),
                "platformBottom" to AABB(
                    resolution.width - 5.units,
                    0.0,
                    5.0.units,
                    resolution.height
                ),
                "platformLeft" to AABB(
                    0.0,
                    resolution.height - 5.units,
                    resolution.width,
                    5.0.units
                )
            ),
            1.0
        )
    )

    private val multiPartBoundaryEntity = PhysicsProxy(
        Transform {
            this.x = 110.0.units
            this.y = 175.0.units
        },
        RigidBody(100.0.units),
        Collider(
            mutableMapOf(
                "centerCircle" to Circle(
                    Point(150.0.units, 215.0.units),
                    18.0.units
                ),
                "rectangleTop" to AABB(
                    145.0.units,
                    175.0.units,
                    10.0.units,
                    40.0.units
                ),
                "rectangleRight" to AABB(
                    150.0.units,
                    210.0.units,
                    40.0.units,
                    10.0.units
                ),
                "rectangleLeft" to AABB(
                    110.0.units,
                    210.0.units,
                    40.0.units,
                    10.0.units
                ),
                "rectangleBottom" to AABB(
                    145.0.units,
                    215.0.units,
                    10.0.units,
                    40.0.units
                )
            ),
            1.0
        )
    )

    override val proxies: Set<PhysicsProxy> = setOf(multiPartBoundaryEntity, boundingBox)
    override val transforms: Set<Transform> = setOf(multiPartBoundaryEntity.transform, boundingBox.transform)

    override fun onRegister(soundManager: SoundManager) {
        (multiPartBoundaryEntity.physicsBody as RigidBody).addForce(Direction.NORTH_WEST.vector().scale(100.0.units), 0.1)
        (multiPartBoundaryEntity.physicsBody as RigidBody).addForce(Direction.NORTH.vector().scale(100.0.units), 0.1)
    }

    override fun process(actionState: ActionState) {
        super.process(actionState)
        if (actionState.isFirstActivation(Controls.SPACE)) {
            EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
        }
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        this.proxies.forEach { p: PhysicsProxy ->
            val color = if (p.physicsBody is StaticBody) {
                Color(255.0, 0.0, 0.0, 1.0)
            } else {
                Color(0.0, 255.0, 0.0, 1.0)
            }
            context.withSettings(color = color) {
                p.collider?.render(this, 0.0, 0.0)
            }
        }
    }
}
