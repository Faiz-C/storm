package org.storm.physics.math

import java.util.concurrent.ThreadLocalRandom

/**
 * Represents a direction in 2D space. There is 8 standard directions available in 2D space:
 * NORTH, NORTH EAST, EAST, SOUTH EAST, SOUTH, SOUTH WEST, WEST, NORTH WEST
 *
 * More precise directions must be created on a use case basis
 */
enum class Direction {

    NORTH,
    NORTH_EAST,
    EAST,
    SOUTH_EAST,
    SOUTH,
    SOUTH_WEST,
    WEST,
    NORTH_WEST;

    companion object {
        fun random(): Direction {
            return when (ThreadLocalRandom.current().nextInt(0, 8)) {
                0 -> NORTH
                1 -> NORTH_EAST
                2 -> EAST
                3 -> SOUTH_EAST
                4 -> SOUTH
                5 -> SOUTH_WEST
                6 -> WEST
                else -> NORTH_WEST
            }
        }
    }

    fun vector(): Vector {
        return when (this) {
            NORTH -> Vector(0.0, -1.0)
            NORTH_EAST -> Vector(1.0, -1.0)
            EAST -> Vector(1.0, 0.0)
            SOUTH_EAST -> Vector(1.0, 1.0)
            SOUTH -> Vector(0.0, 1.0)
            SOUTH_WEST -> Vector(-1.0, 1.0)
            WEST -> Vector(-1.0, 0.0)
            NORTH_WEST -> Vector(-1.0, -1.0)
        }
    }

}
