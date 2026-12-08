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
import org.storm.core.telemetry.TelemetryTracker
import org.storm.core.transform.Transform
import org.storm.engine.Controls
import org.storm.engine.events.EngineEvent
import org.storm.engine.events.getEngineEventStream
import org.storm.engine.physicsProxyAABB
import org.storm.engine.physicsProxyCircle
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.math.Direction

class AtRestTestState : SwitchableState() {

    private val gravity = Direction.SOUTH.vector.scale(25.0.units)
    private val resolution = Context.RESOLUTION_IN_UNITS

    private val platform = ImmovableRect(
        1.0.units,
        resolution.height - 20.units,
        resolution.width - 2.units,
        10.0.units
    )

    private val repellingRect: PhysicsProxy = physicsProxyAABB(75.0, 400.0, 20.0, 20.0, 100.0, 0.7)
    private val repellingRect2: PhysicsProxy = physicsProxyAABB(225.0, 200.0, 20.0, 20.0, 100.0, 1.0)
    private val repellingRect3: PhysicsProxy = physicsProxyAABB(300.0, 100.0, 20.0, 20.0, 100.0, 0.2)
    private val repellingBall: PhysicsProxy = physicsProxyCircle(150.0, 50.0, 20.0, 100.0, 0.5)

    override val physicsProxies: Set<PhysicsProxy> = setOf(platform.proxy, repellingRect, repellingRect2, repellingRect3, repellingBall)

    override val transforms: Set<Transform> = setOf()

    override fun onRegister(soundManager: SoundManager) {
        val bgm = Context.YAML_MAPPER.readValue(this::class.java.getResourceAsStream("/sound/bgm.yml"), Sound::class.java)
        soundManager.add("bgm", bgm)
        soundManager.adjustAllVolume(0.1)

        (repellingRect.physicsBody as RigidBody).addForce(gravity)
        (repellingRect2.physicsBody as RigidBody).addForce(gravity)
        (repellingRect3.physicsBody as RigidBody).addForce(gravity)
        (repellingBall.physicsBody as RigidBody).addForce(gravity)
    }

    override fun onSwapOff(soundManager: SoundManager) {
        soundManager.stop("bgm")
    }

    override fun onSwapOn(soundManager: SoundManager) {
        soundManager.play("bgm")
    }

    override fun process(actionState: ActionState) {
        super.process(actionState)
        if (actionState.isFirstActivation(Controls.SPACE)) {
            EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
        }
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        platform.render(context, x, y,)
        physicsProxies.drop(1).forEach {
            it.collider?.render(context, x, y,)
        }
        TelemetryTracker.render(context, x, y,)
    }
}
