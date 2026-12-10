package org.storm.physics.math.collision.impulse

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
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

    private val p1 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0))
    private val p2 = createProxy(x = 3.0, y = 1.0, physicsBody = RigidBody(10.0))

    @AfterEach
    fun cleanUp() {
        (p1.physicsBody as RigidBody).velocity = Vector.ZERO_VECTOR
        (p2.physicsBody as RigidBody).velocity = Vector.ZERO_VECTOR
    }

    // Rigid Resolution Testing Start

    @Test
    fun `objects moving apart are ignored`() {
        (p1.physicsBody as RigidBody).velocity = Vector(-2.0, 0.0)
        (p2.physicsBody as RigidBody).velocity = Vector(2.0, 0.0)

        // Two AABBs, R1 (x=1.0, y=1.0, w=5.0, h=5.0) and R2 (x=3.0, y=1.0, w=5.0, h=5.0)
        // Normalized Axes: a1=<1, 0>, a2=<-1, 0>, a3=<0, 1>, a4=<0, -1>
        // Projections: R1a1=[6, 1], R1a2=[-1, -6], R1a3=[1, 6], R1a4=[-1, -6]
        //              R2a1=[3, 8], R2a2=[-3, -8], R2a3=[1, 6], R1a2=[-1, -6]
        // Minimum Overlap: 3
        // Axis of Overlap: <-1, 0>
        // MTV = <-3, 0>
        val mtv = CollisionDetector.checkMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)

        assert(mtv == Vector(-3.0, 0.0)) {
            "Unexpected value for mtv"
        }

        // During impulse calculations we should find that the contact velocity is > 0 which means these objects are
        // moving away from one another already. This should result in nothing happening.
        ImpulseResolver.resolveRigids(p1, p2, mtv)

        // No change in velocity should happen
        assert((p1.physicsBody as RigidBody).velocity == Vector(-2.0, 0.0))
        assert((p2.physicsBody as RigidBody).velocity == Vector(2.0, 0.0))

        // No change in position should happen
        assert(p1.transform.sim.current.x == 1.0 && p1.transform.sim.current.y == 1.0)
        assert(p2.transform.sim.current.x == 3.0 && p2.transform.sim.current.y == 1.0)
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