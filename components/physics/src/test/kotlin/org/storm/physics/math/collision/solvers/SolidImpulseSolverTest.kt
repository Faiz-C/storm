package org.storm.physics.math.collision.solvers

import org.junit.jupiter.api.AfterEach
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
        p1.physicsBody as RigidBody
        p2.physicsBody as RigidBody

        p1.physicsBody.velocity.set(-2.0, 0.0)
        p2.physicsBody.velocity.set(2.0, 0.0)

        // Two AABBs, R1 (x=1.0, y=1.0, w=5.0, h=5.0) and R2 (x=3.0, y=1.0, w=5.0, h=5.0)
        // Normalized Axes: a1=<1, 0>, a2=<-1, 0>, a3=<0, 1>, a4=<0, -1>
        // Projections: R1a1=[6, 1], R1a2=[-1, -6], R1a3=[1, 6], R1a4=[-1, -6]
        //              R2a1=[3, 8], R2a2=[-3, -8], R2a3=[1, 6], R1a2=[-1, -6]
        // Minimum Overlap: 3
        // Axis of Overlap: <-1, 0>
        // MTV = <-3, 0>
        val mtv = this.collisionDetector.calculateMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)

        assert(mtv == Vector(-3.0, 0.0)) {
            "Unexpected value for mtv"
        }

        // During impulse calculations we should find that the contact velocity is > 0 which means these objects are
        // moving away from one another already. This should result in nothing happening.
        SolidImpulseSolver.solve(p1, p2, mtv)

        // No change in velocity should happen
        assert(p1.physicsBody.velocity == Vector(-2.0, 0.0))
        assert(p2.physicsBody.velocity == Vector(2.0, 0.0))

        // No change in position should happen
        assert(p1.transform.sim.current.x == 1.0 && p1.transform.sim.current.y == 1.0)
        assert(p2.transform.sim.current.x == 3.0 && p2.transform.sim.current.y == 1.0)
    }

    @Test
    fun `simple rigid impulse`() {
        p1.physicsBody as RigidBody
        p2.physicsBody as RigidBody

        p1.physicsBody.velocity.set(2.0, 0.0)
        p2.physicsBody.velocity.set(-2.0, 0.0)

        // Two AABBs, R1 (x=1.0, y=1.0, w=5.0, h=5.0) and R2 (x=3.0, y=1.0, w=5.0, h=5.0)
        // Normalized Axes: a1=<1, 0>, a2=<-1, 0>, a3=<0, 1>, a4=<0, -1>
        // Projections: R1a1=[6, 1], R1a2=[-1, -6], R1a3=[1, 6], R1a4=[-1, -6]
        //              R2a1=[3, 8], R2a2=[-3, -8], R2a3=[1, 6], R1a2=[-1, -6]
        // Minimum Overlap: 3
        // Axis of Overlap: <-1, 0>
        // MTV = <-3, 0>
        val mtv = this.collisionDetector.calculateMtv(p1.collider!!.boundary!!, p2.collider!!.boundary!!)

        assert(mtv == Vector(-3.0, 0.0)) {
            "Unexpected value for mtv"
        }

        // Impulse calculation
        //
        SolidImpulseSolver.solve(p1, p2, mtv)

        // No change in velocity should happen
        assert(p1.physicsBody.velocity == Vector(-2.0, 0.0))
        assert(p2.physicsBody.velocity == Vector(2.0, 0.0))

        // No change in position should happen
        assert(p1.transform.sim.current.x == 1.0 && p1.transform.sim.current.y == 1.0)
        assert(p2.transform.sim.current.x == 3.0 && p2.transform.sim.current.y == 1.0)
    }
}