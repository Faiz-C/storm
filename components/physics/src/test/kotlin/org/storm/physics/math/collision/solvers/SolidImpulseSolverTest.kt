package org.storm.physics.math.collision.solvers

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.storm.core.transform.Transform
import org.storm.physics.PhysicsProxy
import org.storm.physics.body.PhysicsBody
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import org.storm.physics.math.collision.Collider
import org.storm.physics.math.collision.detectors.SeparationAxisTheoremCollisionDetector
import org.storm.physics.math.geometry.shapes.AABB
import org.storm.physics.math.geometry.shapes.CollidableShape

class SolidImpulseSolverTest {

    private val p1 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0))
    private val p2 = createProxy(x = 3.0, y = 1.0, physicsBody = RigidBody(10.0))

    private val collisionDetector = SeparationAxisTheoremCollisionDetector

    @AfterEach
    fun cleanUp() {
        (p1.physicsBody as RigidBody).velocity.set(Vector.ZERO_VECTOR)
        (p2.physicsBody as RigidBody).velocity.set(Vector.ZERO_VECTOR)
    }

    @Test
    fun `objects moving apart are ignored`() {
        (p1.physicsBody as RigidBody).velocity.set(-2.0, 0.0)
        (p2.physicsBody as RigidBody).velocity.set(2.0, 0.0)

        // See PositionSolverTest for the full math
        val mtv = this.collisionDetector.calculateMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)
        assertEquals(Vector(-3.0, 0.0), mtv)

        // During impulse calculations we should find that the contact velocity is > 0 which means these objects are
        // moving away from one another already. This should result in nothing happening.
        SolidImpulseSolver.solve(p1, p2, mtv)

        // No change in velocity should happen
        assertEquals(Vector(-2.0, 0.0), p1.physicsBody.velocity)
        assertEquals(Vector(2.0, 0.0), p2.physicsBody.velocity)
    }

    @Test
    fun `valid vertical impulse resolution`() {
        (p1.physicsBody as RigidBody).velocity.set(2.0, 0.0)
        (p2.physicsBody as RigidBody).velocity.set(-2.0, 0.0)

        val mtv = this.collisionDetector.calculateMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)
        assertEquals(Vector(-3.0, 0.0), mtv)

        // Impulse calculation
        // collisionNormal = <-1, 0>
        // minRestitution = 1.0
        // relativeVelocity = <2, 0> - <-2, 0> = <4, 0>
        // contactVelocity = <-1, 0> dot <4, 0> = -1 * 4 + 0 * 0
        // impulse = -(1 + minRestitution) * contactVelocity) / inverseMassSum = (-(1 + 1) * -4) / 2/10
        //         = 8 * 5 = 40
        // p1Impulse = impulse * p1InverseMass = 40 * 1/10 = 4
        // p2Impulse = 4
        // p1Velocity += <-4, 0> (collisionNormal.scale(p1Impulse))
        // p2Velocity -= <-4, 0>
        SolidImpulseSolver.solve(p1, p2, mtv)

        // Since restitution is 1.0 (no energy loss) and masses are the same it just results in equal
        // impulse and essentially just flips their velocities. Now they are moving away from each other
        assertEquals(Vector(-2.0, 0.0), p1.physicsBody.velocity)
        assertEquals(Vector(2.0, 0.0), p2.physicsBody.velocity)
    }

    @Test
    fun `valid horizontal impulse resolution`() {
        val p3 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0))
        val p4 = createProxy(x = 1.0, y = 3.0, physicsBody = RigidBody(10.0))

        (p3.physicsBody as RigidBody).velocity.set(0.0, 2.0)
        (p4.physicsBody as RigidBody).velocity.set(0.0, -2.0)

        val mtv = this.collisionDetector.calculateMtv(p3.collider!!.boundary!!, p4.collider!!.boundary!!)
        assertEquals(Vector(0.0, -3.0), mtv)

        // Impulse calculation
        // collisionNormal = <0, -1>
        // minRestitution = 1.0
        // relativeVelocity = <0, 2> - <0, -2> = <0, 4>
        // contactVelocity = <0, -1> dot <0, 4> = 0 * 0 + (-1) * 4
        // impulse = -(1 + minRestitution) * contactVelocity) / inverseMassSum = (-(1 + 1) * -4) / 2/10
        //         = 8 * 5 = 40
        // p1Impulse = impulse * p1InverseMass = 40 * 1/10 = 4
        // p2Impulse = 4
        // p1Velocity += <0, -4> (collisionNormal.scale(p1Impulse))
        // p2Velocity -= <0, -4>
        SolidImpulseSolver.solve(p3, p4, mtv)

        // Since restitution is 1.0 (no energy loss) and masses are the same it just results in equal
        // impulse and essentially just flips their velocities. Now they are moving away from each other
        assertEquals(Vector(0.0, -2.0), p3.physicsBody.velocity)
        assertEquals(Vector(0.0, 2.0), p4.physicsBody.velocity)
    }
}