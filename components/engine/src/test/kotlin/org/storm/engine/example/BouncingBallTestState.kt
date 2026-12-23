package org.storm.engine.example

import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.context.YAML_MAPPER
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.core.graphics.render.RenderContext
import org.storm.core.input.ActionState
import org.storm.core.sound.Sound
import org.storm.core.sound.SoundManager
import org.storm.engine.Controls
import org.storm.engine.events.EngineEvent
import org.storm.engine.events.getEngineEventStream
import org.storm.core.telemetry.TelemetryTracker
import org.storm.core.transform.Transform
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.math.Direction
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.geometry.shapes.Circle

class BouncingBallTestState : SwitchableState() {

    private val resolution = Context.RESOLUTION_IN_UNITS

    private val rects: Set<ImmovableRect> = setOf(
        ImmovableRect(
            0.0,
            0.0,
            resolution.width,
            5.0.units
        ),
        ImmovableRect(
            0.0,
            0.0,
            5.0.units,
            resolution.height
        ),
        ImmovableRect(
            resolution.width - 5.units,
            0.0,
            5.0.units,
            resolution.height
        ),
        ImmovableRect(
            0.0,
            resolution.height - 5.units,
            resolution.width,
            5.0.units
        )
    )

    override val transforms: Set<Transform> = setOf()

    override val proxies: Set<PhysicsProxy> = rects.map { it.proxy }.plus(
        PhysicsProxy(
            Transform(25.0.units, 200.0.units),
            RigidBody(100.0.units),
            Collider(
                Circle(
                    25.0.units,
                    200.0.units,
                    15.0.units
                ),
                1.0
            )
        )
    ).toSet()

    override fun onRegister(soundManager: SoundManager) {
        val bgm = Context.YAML_MAPPER.readValue(this::class.java.getResourceAsStream("/sound/bgm.yml"), Sound::class.java)
        soundManager.add("bgm", bgm)
        soundManager.adjustAllVolume(0.1)

        (this.proxies.last().physicsBody as RigidBody).addForce(Direction.SOUTH_EAST.vector().scale(100.0.units), 0.1)
    }

    override fun onSwapOn(soundManager: SoundManager) {
        soundManager.play("bgm")
    }

    override fun onSwapOff(soundManager: SoundManager) {
        soundManager.pause("bgm")
    }

    override fun process(actionState: ActionState) {
        super.process(actionState)
        if (actionState.isFirstActivation(Controls.SPACE)) {
            EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
        }
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        rects.forEach {
            it.render(context, x, y)
        }

        this.proxies.last().collider?.render(context, x, y)
        TelemetryTracker.render(context, x, y)
    }
}
