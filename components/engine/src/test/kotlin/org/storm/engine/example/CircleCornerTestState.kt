package org.storm.engine.example

import org.storm.core.context.Context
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
import org.storm.physics.math.Vector
import org.storm.physics.math.geometry.shapes.Circle

class CircleCornerTestState : SwitchableState() {

    private data class Player(var speed: Double) {

        val proxy: PhysicsProxy = PhysicsProxy(
            Transform(25.0.units, 200.0.units),
            RigidBody(100.0.units),
            Collider(
                Circle(
                    25.0.units,
                    200.0.units,
                    10.0.units
                ),
                0.1
            ),
            this
        )
    }

    private val player = Player(2.0.units)
    private val rect = ImmovableRect(
        200.0.units,
        200.0.units,
        100.0.units,
        100.0.units
    )

    private val movementVectors = mapOf(
        Controls.W to Direction.NORTH.vector(),
        Controls.S to Direction.SOUTH.vector(),
        Controls.A to Direction.WEST.vector(),
        Controls.D to Direction.EAST.vector()
    )

    override val proxies: Set<PhysicsProxy> = setOf(rect.proxy, player.proxy)
    override val transforms: Set<Transform> = setOf()

    override fun onRegister(soundManager: SoundManager) {
        val bgm = Context.YAML_MAPPER.readValue(this::class.java.getResourceAsStream("/sound/bgm.yml"), Sound::class.java)
        soundManager.add("bgm", bgm)
        soundManager.adjustAllVolume(0.1)
    }

    override fun onSwapOff(soundManager: SoundManager) {
        soundManager.stop("bgm")
    }

    override fun onSwapOn(soundManager: SoundManager) {
        soundManager.play("bgm")
        EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
    }

    override fun process(actionState: ActionState) {
        super.process(actionState)

        if (actionState.isFirstActivation(Controls.SPACE)) {
            EventManager.getEngineEventStream().publish(EngineEvent.TogglePhysics())
        }

        // TODO: this is kinda jank, should update eventually
        (this.player.proxy.physicsBody as RigidBody).velocity.set(Vector(0.0, 0.0))
        this.movementVectors.forEach { (action, vector) ->
            if (actionState.isActionHeld(action, 1)) {
                (this.player.proxy.physicsBody as RigidBody).velocity += vector.scale(this.player.speed)
            }
        }
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        this.rect.render(context, x, y)
        this.player.proxy.collider?.render(context, x, y)
        TelemetryTracker.render(context, x, y)
    }

}
