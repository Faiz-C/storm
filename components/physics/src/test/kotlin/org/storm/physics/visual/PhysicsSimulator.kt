package org.storm.physics.visual

import org.storm.core.event.EventManager
import org.storm.physics.PhysicsProxy
import org.storm.physics.StormPhysicsEngine
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

class PhysicsSimulator(
    private val targetFps: Double,
    private val proxies: Set<PhysicsProxy>,
    private val render: () -> Unit
): Runnable {

    companion object {
        private fun toSeconds(nanoSeconds: Double): Double {
            return nanoSeconds * 0.000000001
        }
    }

    val physicsEngine: StormPhysicsEngine = StormPhysicsEngine()

    private val executor = Executors.newSingleThreadScheduledExecutor() {
        Thread(it).apply { isDaemon = true }
    }

    private var lastUpdateTime: Double = System.nanoTime().toDouble()
    private val fixedStepInterval: Double = 1000000000.0 / this.targetFps
    private var accumulator = 0.0

    private lateinit var future: ScheduledFuture<*>

    fun simulate() {
        this.future = executor.scheduleAtFixedRate(
            this,
            0,
            (1000.0 / targetFps).toLong(),
            TimeUnit.SECONDS
        )
    }

    fun stop() {
        this.future.cancel(true)
    }

    override fun run() {
        val now = System.nanoTime().toDouble()
        val elapsedFrameTime = now - lastUpdateTime
        lastUpdateTime = now
        accumulator += elapsedFrameTime

        EventManager.processEvents()

        while (accumulator >= fixedStepInterval) {
            physicsEngine.simulate(proxies, toSeconds(elapsedFrameTime))
            accumulator -= fixedStepInterval
            lastUpdateTime += fixedStepInterval
        }

        render()
    }

}
