package org.storm.physics.impulse

import org.storm.physics.math.Vector

data class RigidImpulseResolution(
    val v1: Vector,
    val v2: Vector,
    val mtv1: Vector,
    val mtv2: Vector
)
