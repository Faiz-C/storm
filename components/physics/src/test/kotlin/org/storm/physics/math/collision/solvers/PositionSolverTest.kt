package org.storm.physics.math.collision.solvers

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.storm.physics.body.RigidBody
import org.storm.physics.body.StaticBody
import org.storm.physics.math.Vector
import org.storm.physics.math.collision.detectors.SeparationAxisTheoremCollisionDetector

class PositionSolverTest {

    private val p1 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0))
    private val p2 = createProxy(x = 3.0, y = 1.0, physicsBody = RigidBody(10.0))

    private val collisionDetector = SeparationAxisTheoremCollisionDetector
    private val collisionSolver = PositionSolver()

    @Test
    fun `ignore when both static or kinematic`() {
        val p3 = createProxy(x = 1.0, y = 1.0, physicsBody = StaticBody)
        val p4 = createProxy(x = 3.0, y = 1.0, physicsBody = StaticBody)
        val p5 = createProxy(x = 3.0, y = 1.0, physicsBody = RigidBody.kinematic())

        // These are both static bodies so they should be ignored. The MTV provided doesn't matter here
        this.collisionSolver.solve(p3, p4, Vector(-3.0, 0.0))
        assertEquals(1.0, p3.transform.sim.current.x)
        assertEquals(1.0, p3.transform.sim.current.y)
        assertEquals(3.0, p4.transform.sim.current.x)
        assertEquals(1.0, p4.transform.sim.current.y)

        // These are both static bodies so they should be ignored. The MTV provided doesn't matter here
        this.collisionSolver.solve(p3, p5, Vector(-3.0, 0.0))
        assertEquals(1.0, p3.transform.sim.current.x)
        assertEquals(1.0, p3.transform.sim.current.y)
        assertEquals(3.0, p5.transform.sim.current.x)
        assertEquals(1.0, p5.transform.sim.current.y)
    }

    @Test
    fun `valid horizontal correction`() {
        // Two AABBs, R1 (x=1.0, y=1.0, w=5.0, h=5.0) and R2 (x=3.0, y=1.0, w=5.0, h=5.0)
        // Normalized Axes: a1=<1, 0>, a2=<-1, 0>, a3=<0, 1>, a4=<0, -1>
        // Projections: R1a1=[6, 1], R1a2=[-1, -6], R1a3=[1, 6], R1a4=[-1, -6]
        //              R2a1=[3, 8], R2a2=[-3, -8], R2a3=[1, 6], R1a2=[-1, -6]
        // Minimum Overlap: 3
        // Axis of Overlap: <-1, 0>
        // MTV = <-3, 0>
        val mtv = this.collisionDetector.calculateMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)
        assertEquals(Vector(-3.0, 0.0), mtv)

        // Position calculations
        // p1InverseMass = p2InverseMass = 1/10 -> sum = 2/10 = 1/5
        // collisionNormal = <-1, 0>
        // mag = 3 - 0.001 (positional correction threshold) = 2.999
        // correction = mag / inverseSum * 0.2 (positional correction adjustment)
        //            = (2.999 / 1/5) * 0.2
        //            = 2.999 * 5 * 0.2
        //            = 2.999
        // p1CorrectionScalar = 2.999 * 1/10 = 0.2999
        // p2CorrectionScalar = 2.999 * 1/10 = 0.2999
        // p1CorrectionVector = collisionNormal * p1CorrectionScalar
        // p2CorrectionVector = -collisionNormal * p2CorrectionScalar
        // p1Pos = (0.7~, 1.0), p2Pos = (3.3~, 1.0)
        this.collisionSolver.solve(p1, p2, mtv)
        assertEquals(0.7, p1.transform.sim.current.x, 0.001)
        assertEquals(1.0, p1.transform.sim.current.y)
        assertEquals(3.3, p2.transform.sim.current.x, 0.001)
        assertEquals(1.0, p2.transform.sim.current.y)

        // Not fully pushed apart yet, only 20% of the correction was applied
        assertTrue(this.collisionDetector.collided(p1.collider.boundary!!, p2.collider.boundary!!))

        // Run it more times to simulate over multiple frames
        repeat(5) {
            this.collisionSolver.solve(p1, p2, mtv)
        }

        assertFalse(this.collisionDetector.collided(p1.collider.boundary!!, p2.collider.boundary!!))
    }

    @Test
    fun `valid vertical correction`() {
        val p3 = createProxy(x = 1.0, y = 1.0, physicsBody = RigidBody(10.0))
        val p4 = createProxy(x = 1.0, y = 3.0, physicsBody = RigidBody(10.0))

        // Two AABBs, R1 (x=1.0, y=1.0, w=5.0, h=5.0) and R2 (x=3.0, y=1.0, w=5.0, h=5.0)
        // Normalized Axes: a1=<1, 0>, a2=<-1, 0>, a3=<0, 1>, a4=<0, -1>
        // Projections: R1a1=[6, 1], R1a2=[-1, -6], R1a3=[1, 6], R1a4=[-1, -6]
        //              R2a1=[1, 6], R2a2=[-1, -6], R2a3=[3, 8], R1a2=[-3, -8]
        // Minimum Overlap: 3
        // Axis of Overlap: <0, -1>
        // MTV = <0, -3>
        val mtv = this.collisionDetector.calculateMtv(p3.collider!!.boundary!!, p4.collider!!.boundary!!)
        assertEquals(Vector(0.0, -3.0), mtv)

        // Position calculations
        // p1InverseMass = p2InverseMass = 1/10 -> sum = 2/10 = 1/5
        // collisionNormal = <0, -1>
        // mag = 3 - 0.001 (positional correction threshold) = 2.999
        // correction = mag / inverseSum * 0.2 (positional correction adjustment)
        //            = (2.999 / 1/5) * 0.2
        //            = 2.999 * 5 * 0.2
        //            = 2.999
        // p1CorrectionScalar = 2.999 * 1/10 = 0.2999
        // p2CorrectionScalar = 2.999 * 1/10 = 0.2999
        // p1CorrectionVector = collisionNormal * p1CorrectionScalar
        // p2CorrectionVector = -collisionNormal * p2CorrectionScalar
        // p1Pos = (1.0, 0.7~), p2Pos = (1.0, 3.3~)
        this.collisionSolver.solve(p3, p4, mtv)
        assertEquals(1.0, p3.transform.sim.current.x)
        assertEquals(0.7, p3.transform.sim.current.y, 0.001)
        assertEquals(1.0, p4.transform.sim.current.x)
        assertEquals(3.3, p4.transform.sim.current.y, 0.001)

        // Not fully pushed apart yet, only 20% of the correction was applied
        assertTrue(this.collisionDetector.collided(p3.collider.boundary!!, p4.collider.boundary!!))

        // Run it more times to simulate over multiple frames
        repeat(5) {
            this.collisionSolver.solve(p3, p4, mtv)
        }

        assertFalse(this.collisionDetector.collided(p3.collider.boundary!!, p4.collider.boundary!!))
    }

}