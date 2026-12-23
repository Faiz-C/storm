package org.storm.physics.visual

import javafx.application.Application
import javafx.scene.input.KeyCode
import javafx.scene.input.KeyEvent
import javafx.stage.Stage
import org.storm.core.context.Context
import org.storm.core.context.RESOLUTION_IN_UNITS
import org.storm.core.event.EventManager
import org.storm.core.extensions.units
import org.storm.core.transform.Transform
import org.storm.impl.jfx.extensions.getJfxKeyEventStream
import org.storm.impl.jfx.extensions.registerJfxKeyEvents
import org.storm.impl.jfx.graphics.JfxWindow
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Direction
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.geometry.shapes.AABB

class VisualAtRestTest : Application() {

    private val resolution = Context.RESOLUTION_IN_UNITS

    private val platform: PhysicsProxy = PhysicsProxy(
        Transform(1.units, resolution.height - 20.units),
        StaticBody,
        Collider(
            AABB(
                1.units,
                resolution.height - 20.units,
                resolution.width - 2.units,
                10.units
            ),
            1.0
        )
    )

    private val repellingBall: PhysicsProxy = PhysicsProxy(
        Transform(1.units, resolution.height - 20.units),
        RigidBody(10.0.units),
        Collider(
            AABB(
                75.0.units,
                400.0.units,
                20.0.units,
                20.0.units
            ),
            0.7
        )
    )

    private val repellingBall2: PhysicsProxy = PhysicsProxy(
        Transform(1.units, resolution.height - 20.units),
        RigidBody(100.0.units),
        Collider(
            AABB(
                150.0.units,
                50.0.units,
                20.0.units,
                20.0.units
            ),
            0.5
        )
    )

    private val repellingBall3: PhysicsProxy = PhysicsProxy(
        Transform(220.0.units, 200.0.units),
        RigidBody(100.0.units),
        Collider(
            AABB(
                220.0.units,
                200.0.units,
                20.0.units,
                20.0.units
            ),
            1.0
        )
    )

    private val repellingBall4: PhysicsProxy = PhysicsProxy(
        Transform(300.0.units, 100.0.units),
        RigidBody(100.0.units),
        Collider(
            AABB(
                300.0.units,
                100.0.units,
                20.0.units,
                20.0.units
            ),
            0.2
        )
    )

    private lateinit var physicsSimulator: PhysicsSimulator

    override fun start(stage: Stage) {
        // Make a Display
        val window = JfxWindow()
        physicsSimulator = PhysicsSimulator(400.0, setOf(
            platform,
            repellingBall,
            repellingBall2,
            repellingBall3,
            repellingBall4
        )) {
            window.renderingEngine.render {
                this@VisualAtRestTest.physicsSimulator.physicsEngine.render(this, 0.0, 0.0)

                this.withSettings(fill = true) {
                    platform.collider?.render(this, 0.0, 0.0)
                    repellingBall.collider?.render(this, 0.0, 0.0)
                    repellingBall2.collider?.render(this, 0.0, 0.0)
                    repellingBall3.collider?.render(this, 0.0, 0.0)
                    repellingBall4.collider?.render(this, 0.0, 0.0)
                }
            }
        }

        EventManager.registerJfxKeyEvents(window)

        physicsSimulator.physicsEngine.paused = true

        (repellingBall.physicsBody as RigidBody).addForce(Direction.SOUTH.vector().scale(10.0.units))
        repellingBall.physicsBody.addForce(Direction.NORTH.vector().scale(30.0.units), 2.0)
        (repellingBall2.physicsBody as RigidBody).addForce(Direction.SOUTH.vector().scale(30.0.units))
        (repellingBall3.physicsBody as RigidBody).addForce(Direction.SOUTH.vector().scale(25.0.units))
        (repellingBall4.physicsBody as RigidBody).addForce(Direction.SOUTH.vector().scale(25.0.units))

        EventManager.getJfxKeyEventStream().subscribe {
            if (it.code == KeyCode.SPACE && it.eventType == KeyEvent.KEY_PRESSED) {
                physicsSimulator.physicsEngine.paused = !physicsSimulator.physicsEngine.paused
            }
        }

        window.renderingEngine.start()
        physicsSimulator.simulate()
        stage.scene = window
        stage.onCloseRequest = {
            window.renderingEngine.stop()
            physicsSimulator.stop()
        }
        stage.show()
    }

}
