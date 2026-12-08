package org.storm.physics.visual

import javafx.application.Application
import javafx.scene.input.KeyCode
import javafx.scene.input.KeyEvent
import javafx.stage.Stage
import kotlinx.coroutines.runBlocking
import org.apache.commons.lang3.compare.ComparableUtils.le
import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.context.setResolution
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.core.graphics.render.brush.Color
import org.storm.core.graphics.render.Settings
import org.storm.core.graphics.geometry.Point
import org.storm.core.graphics.Resolution
import org.storm.core.transform.Transform
import org.storm.impl.jfx.extensions.getJfxKeyEventStream
import org.storm.impl.jfx.extensions.registerJfxKeyEvents
import org.storm.impl.jfx.graphics.JfxWindow
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.Direction
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.Circle
import java.util.concurrent.ThreadLocalRandom

class ParticleTest : Application() {

    private val boundingBox: PhysicsProxy
    private val proxies: MutableSet<PhysicsProxy> = mutableSetOf()

    private lateinit var physicsSimulator: PhysicsSimulator
    private val ballColour = Color(
        ThreadLocalRandom.current().nextDouble(255.0),
        ThreadLocalRandom.current().nextDouble(255.0),
        ThreadLocalRandom.current().nextDouble(255.0),
        1.0
    )

    init {
        Context.setResolution(Resolution.HD)
        val resolution = Context.RESOLUTION_IN_UNITS
        this.boundingBox = PhysicsProxy(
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
    }

    override fun start(stage: Stage) {
        // Make a Display
        val resolution = Context.RESOLUTION_IN_UNITS
        val window = JfxWindow()

        EventManager.registerJfxKeyEvents(window)

        this.proxies.add(boundingBox)

        for (i in 0..999) {
            val (x, y) = Point(
                ThreadLocalRandom.current().nextInt(10, (resolution.width - 10.units).toInt())
                    .toDouble(),
                ThreadLocalRandom.current().nextInt(10, (resolution.height - 10.units).toInt())
                    .toDouble()
            )
            this.proxies.add(PhysicsProxy(
                Transform {
                    this.x = x
                    this.y = y
                },
                RigidBody(5.units),
                Collider(Circle(x, y, 2.0.units), 1.0)
            ))
        }

        this.physicsSimulator = PhysicsSimulator(144.0, proxies) { render(window) }

        runBlocking {
            physicsSimulator.physicsEngine.paused = true

            proxies.forEach {
                (it.physicsBody as RigidBody).addForce(Direction.random().vector.scale(2.0.units), 0.1)
            }

            EventManager.getJfxKeyEventStream().subscribe {
                if (it.code == KeyCode.SPACE && it.eventType == KeyEvent.KEY_PRESSED) {
                    physicsSimulator.physicsEngine.paused = !physicsSimulator.physicsEngine.paused
                }
            }
        }

        this.physicsSimulator.simulate()
        stage.scene = window
        stage.show()
    }

    private fun render(window: JfxWindow) {
        window.renderingEngine.render {
            this@ParticleTest.physicsSimulator.physicsEngine.render(this, 0.0, 0.0,)
            this@ParticleTest.proxies.forEach { p: PhysicsProxy ->
                val canvasSettings = if (p.physicsBody is StaticBody) {
                    Settings(color = Color(255.0, 0.0, 0.0, 1.0))
                } else {
                    Settings(color = ballColour)
                }
                this.withSettings(canvasSettings) {
                    p.collider?.render(this, 0.0, 0.0,)
                }
            }
        }
    }
}
