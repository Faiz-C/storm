package org.storm.engine.state

import org.storm.core.input.ActionStateProcessor
import org.storm.core.graphics.render.Renderable
import org.storm.core.graphics.render.RenderContext
import org.storm.core.graphics.transform.Transform
import org.storm.core.input.InputTranslator
import org.storm.core.sound.SoundManager
import org.storm.core.update.Updatable
import org.storm.physics.PhysicsEngine
import org.storm.physics.collision.Collider

interface GameState: Updatable, Renderable, InputTranslator, ActionStateProcessor {

    val colliders: Set<Collider>

    val transforms: Set<Transform>

    fun onRegister(physicsEngine: PhysicsEngine, soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onUnregister(physicsEngine: PhysicsEngine, soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onSwapOff(physicsEngine: PhysicsEngine, soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    fun onSwapOn(physicsEngine: PhysicsEngine, soundManager: SoundManager) {
        // Default behaviour is a noop
    }

    override fun update(time: Double, elapsedTime: Double) {
        // Default behaviour is a noop
    }

    override fun render(context: RenderContext, x: Double, y: Double) {
        this.colliders.forEach { it.render(context, x, y,) }
    }

}