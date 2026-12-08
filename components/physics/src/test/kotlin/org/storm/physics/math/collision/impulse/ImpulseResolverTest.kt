package org.storm.physics.math.collision.impulse

import org.junit.jupiter.api.Test
import org.storm.core.transform.Transform
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.PhysicsBody
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.collision.CollisionDetector
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.CollidableShape

class ImpulseResolverTest {

    // Rigid Resolution Testing Start

    @Test
    fun `objects moving apart are ignored`() {
        val p1 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0).also { it.velocity = Vector(-2.0, 0.0) })
        val p2 = createProxy(x = 3.0, y = 1.0, physicsBody = RigidBody(10.0).also { it.velocity = Vector(2.0, 0.0) })

        CollisionDetector.checkMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)
    }

    // Rigid Resolution Testing End

    private fun createProxy(
        x: Double,
        y: Double,
        physicsBody: PhysicsBody = StaticBody,
        collidableShape: CollidableShape = AABB(x, y, 5.0, 5.0),
        restitution: Double = 1.0
    ): PhysicsProxy {
        return PhysicsProxy(
            transform = Transform {
                this.x = x
                this.y = y
            },
            physicsBody = physicsBody,
            collider = Collider(collidableShape, restitution, false)
        )
    }
}