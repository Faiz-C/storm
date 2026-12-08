package org.storm.engine.state

import org.storm.core.input.ActionStateProcessor
import org.storm.core.graphics.render.Renderable
import org.storm.core.graphics.render.RenderContext
import org.storm.core.transform.Transform
import org.storm.core.input.InputTranslator
import org.storm.core.sound.SoundManager
import org.storm.core.update.Updatable
import org.storm.physics.PhysicsProxy
import org.storm.physics.math.collision.Collider

interface GameState: Updatable, Renderable, InputTranslator, ActionStateProcessor {

    val transforms: Set<Transform>

    val physicsProxies: Set<PhysicsProxy>

    fun onRegister(soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onUnregister(soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onSwapOff(soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onSwapOn(soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    override fun update(time: Double, elapsedTime: Double) {
        // Default behaviour is a noop
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        this.physicsProxies.forEach { proxy ->
            proxy.collider?.render(context, x, y)
        }
    }

}