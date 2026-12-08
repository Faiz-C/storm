package org.storm.physics

/**
 * A [PhysicsEngine] handles simulating physics for the StormEngine.
 */
interface PhysicsEngine {

    /**
     * Temporarily pauses the [PhysicsEngine]
     */
    var paused: Boolean

    /**
     * Simulates physics for all [proxies] over the [elapsedTime] seconds.
     *
     * This is called potentially multiple times per frame depending on accumulated
     * delay.
     *
     * @param proxies The physic proxies to process physics for
     * @param elapsedTime The time elapsed since the last simulate call in seconds
     */
    fun simulate(proxies: Set<PhysicsProxy>, elapsedTime: Double)

}