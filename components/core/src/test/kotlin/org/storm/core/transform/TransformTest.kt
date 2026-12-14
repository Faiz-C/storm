package org.storm.core.transform

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class TransformTest {

    @Test
    fun `simulation transform saves and restores properly`() {
        val transform = Transform(x = 1.0, y = 1.0)

        transform.sim.save()

        transform.sim.current.x = 3.0
        transform.sim.current.xScale = 5.0

        assertEquals(3.0, transform.sim.current.x)
        assertEquals(5.0, transform.sim.current.xScale)
        assertEquals(1.0, transform.sim.current.y)

        transform.sim.restore()

        assertEquals(1.0, transform.sim.current.x)
        assertEquals(1.0, transform.sim.current.xScale)
        assertEquals(1.0, transform.sim.current.y)
    }

    @Test
    fun `simulation transform translates and snaps properly`() {
        val transform = Transform(x = 1.0, y = 1.0)

        transform.sim.translate(2.0, 3.0)
        assertEquals(3.0, transform.sim.current.x)
        assertEquals(4.0, transform.sim.current.y)

        transform.sim.snapTo(-1.0, 8.0)
        assertEquals(-1.0, transform.sim.current.x)
        assertEquals(8.0, transform.sim.current.y)
    }

    @Test
    fun `render transform updates work properly`() {
        val transform = Transform(x = 1.0, y = 1.0)

        // Save the current transform state before modifying
        transform.sim.save()

        // Now move the transform a decent distance and rotate
        transform.sim.translate(14.0, 10.0)
        transform.sim.current.rotation = 60.0
        transform.sim.current.xScale = -5.0
        transform.sim.current.yScale = -1.0

        // Ensure alpha values must be within [0, 1]
        assertThrows<IllegalArgumentException> {
            transform.updateRenderTransform(-0.5)
        }

        assertThrows<IllegalArgumentException> {
            transform.updateRenderTransform(1.2)
        }

        // Update the transforms with an alpha of 0.25 (25% towards the next frame)
        // x = 1.0 + (15.0 - 1.0) * 0.25 = 4.5
        // y = 1.0 + (11.0 - 1.0) * 0.25 = 3.25
        // rotation = 0.0 + (60.0 - 0.0).IEEErem(PI * 2) * 0.25 = 0.7~
        // xScale = 1.0 + (-5.0 - 1.0) * 0.25 = -0.5
        // yScale = 1.0 + (-1.0 - 1.0) * 0.25 = 0.5
        // flipX = xScale < 0 = true
        // flipY = yScale < 0 = false
        transform.updateRenderTransform(0.25)
        assertEquals(4.5, transform.render.x)
        assertEquals(3.5, transform.render.y)
        assertEquals(-0.7, transform.render.rotation, 0.01)
        assertEquals(-0.5, transform.render.xScale)
        assertEquals(0.5, transform.render.yScale)
        assertTrue(transform.render.flipX)
        assertFalse(transform.render.flipY)
    }

}