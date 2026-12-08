package org.storm.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.storm.core.context.Context
import org.storm.core.event.EventManager
import org.storm.core.extensions.scheduleOnInterval
import org.storm.core.graphics.render.RenderingEngine
import org.storm.core.input.InputManager
import org.storm.core.sound.SoundManager
import org.storm.core.telemetry.TelemetryTracker
import org.storm.core.utils.toMilliseconds
import org.storm.core.utils.toSeconds
import org.storm.engine.events.ENGINE_EVENT_STREAM_ID
import org.storm.engine.events.EngineEvent
import org.storm.engine.events.getEngineEventStream
import org.storm.engine.exception.StormEngineException
import org.storm.engine.state.GameState
import org.storm.physics.PhysicsEngine
import org.storm.physics.StormPhysicsEngine

/**
 * The StormEngine combines the multiple components of the Storm libraries to create a simple, straight forward and
 * efficient 2D game engine.
 */
class StormEngine(
    private val renderingEngine: RenderingEngine,
    private val physicsEngine: PhysicsEngine = StormPhysicsEngine(),
    private val inputManager: InputManager,
    private val soundManager: SoundManager,
    renderFps: Int = 60,
    logicFps: Int = 60,
) {

    companion object {
        // The upper bound allowed for elapsed time is 1/4 a second, but we represent it in nanoseconds so multiply by
        // 1000000000 -> 1000000000/4 = 250000000
        private const val ELAPSED_TIME_UPPER_BOUND: Long = 250000000L
    }

    // Game Loop Vars
    private var accumulator: Long = 0L
    private var fixedTimeStepInterval: Long = 0L
    private var lastUpdateTime: Long = 0L

    private var gameLoop: Job? = null
    private val engineCoroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default.limitedParallelism(2))

    // Stateful Vars
    private var currentState: GameState? = null
    private val states: MutableMap<String, GameState> = mutableMapOf()

    // Internal var is used to determine if the Engine has been started at least once and to avoid starting it multiple times
    private var running: Boolean = false

    // External var used to toggle rendering, input translation, and physics. Essentially the entire game loop.
    var paused: Boolean = false

    var fpsChangeAllow: Boolean = true

    var renderFps: Int = renderFps
        set(value) {
            field = value
            this.renderingEngine.setFps(value)
        }

    var logicFps: Int = logicFps
        set(value) {
            if (!this.fpsChangeAllow) {
                throw StormEngineException("fps change not allowed at this time")
            }

            this.gameLoop?.cancel() // Stop the current loop if its running

            // 1 / fps == fixed number of calls per second, but we want it in terms of nanoseconds as that is our tracking
            // metric, therefore we multiply by 1000000000 to go from seconds to nanoseconds -> 1000000000 / fps
            this.fixedTimeStepInterval = 1_000_000_000L / value

            // Restart the loop with the new interval rate
            this.gameLoop = this.engineCoroutineScope.scheduleOnInterval(1000L / value, this::runGameLogic)

            field = value
        }

    init {
        this.renderFps = this.renderFps
        this.logicFps = this.logicFps
        this.physicsEngine.paused = true

        EventManager.getEngineEventStream().subscribe { event ->
            when (event) {
                is EngineEvent.StateChange -> {
                    if (event.targetStateId != null) {
                        this.swapState(event.targetStateId)
                    } else if (event.targetState != null) {
                        this.swapState(event.targetState)
                    } else {
                        throw StormEngineException("One of `stateId` or `state` must not be null in a state change event")
                    }
                }
                is EngineEvent.TogglePhysics -> {
                    if (event.enabled != null) {
                        this.physicsEngine.paused = event.enabled
                    } else {
                        this.physicsEngine.paused = !physicsEngine.paused
                    }
                }
            }
        }
    }

    /**
     * Adds the given State under the given unique id. This will also initialize the state
     *
     * @param stateId unique id to identify the state by
     * @param state   State to add
     */
    fun registerState(stateId: String, state: GameState) {
        state.onRegister(this.soundManager)
        this.states[stateId] = state
    }

    /**
     * Removes the State associated with the given id
     *
     * @param stateId unique id of the State to remove
     */
    fun unregisterState(stateId: String) {
        this.states[stateId]?.onUnregister(this.soundManager)
        this.states.remove(stateId)
    }

    /**
     * Swaps the current active State to the one associated with the given id. This state must be registered to the
     * engine beforehand.
     *
     * @param stateId unique id of the state to switch to
     */
    fun swapState(stateId: String) {
        val newState = this.states[stateId] ?: throw StormEngineException("could not find state for id $stateId")

        swapState(newState)
    }

    /**
     * Swaps the current active State to the given state. The given state does not need to be registered to the engine.
     * Specifically useful for when your state is not a singleton.
     *
     * @param newState the new state to switch to
     */
    fun swapState(newState: GameState) {
        if (newState == this.currentState) return

        // Stop the engine temporarily during the swap
        this.paused = true

        this.currentState?.onSwapOff(this.soundManager)

        this.currentState = newState

        this.currentState!!.onSwapOn(this.soundManager)

        // Resume the engine
        this.paused = false
    }

    /**
     * Runs the StormEngine
     */
    fun run() {
        if (this.running) throw StormEngineException("StormEngine is already running")

        this.lastUpdateTime = System.nanoTime()
        this.running = true
    }

    /**
     * Internal run method which represents the game loop and actually runs the engine
     */
    private fun runGameLogic() {
        if (this.paused || !this.running || this.currentState == null) return

        val now = System.nanoTime()
        val elapsedFrameTime = now - this.lastUpdateTime

        // Don't let it creep up too much, upper bound it
        val adjustedElapsedFrameTime = if (elapsedFrameTime > ELAPSED_TIME_UPPER_BOUND) {
            ELAPSED_TIME_UPPER_BOUND
        } else {
            elapsedFrameTime
        }

        this.lastUpdateTime = now
        this.accumulator += adjustedElapsedFrameTime

        // Run all scheduled context updates
        Context.runScheduledUpdates()

        // Engine events must be processed first before any game state is captured/changed
        EventManager.processEvents(ENGINE_EVENT_STREAM_ID)

        // Capture the current state of the game here so the next steps of the game loop doesn't
        // get disrupted by potential changes to the current state
        val frameState = this.currentState!!
        val transforms = frameState.transforms + frameState.physicsProxies.map { it.transform }
        val colliders = frameState.physicsProxies

        // Capture current states of all available transforms
        for (transform in transforms) {
            transform.sim.save()
        }

        // Stage 1 Event Processing: Inputs and other async events
        EventManager.processEvents()

        // Process Input
        TelemetryTracker.recordInputProcessing {
            this.inputManager.updateInputState(toMilliseconds(this.lastUpdateTime))
            val actionState = frameState.getActionState(this.inputManager.getCurrentInputState())
            frameState.process(actionState)
        }

        val elapsedTimeSeconds = toSeconds(elapsedFrameTime)
        val currentTimeSeconds = toSeconds(this.lastUpdateTime)

        // Then allow the state to do any internal updating
        TelemetryTracker.recordUpdate {
            frameState.update(currentTimeSeconds, elapsedTimeSeconds)
        }

        TelemetryTracker.recordPhysics {
            // Apply Physics for as long as we have leeway through our accumulator
            val timeStepSeconds = toSeconds(this.fixedTimeStepInterval)
            while (this.accumulator >= this.fixedTimeStepInterval) {
                // To keep consistent physics regardless of hiccups in time taken in the loop we add the *fixed
                // time step* value instead of the elapsed seconds.
                this.physicsEngine.simulate(colliders, timeStepSeconds)
                this.accumulator -= this.fixedTimeStepInterval
            }
        }

        val alpha = (this.accumulator / this.fixedTimeStepInterval)
            .toDouble()
            .coerceIn(0.0, 1.0)

        // Stage 2 Event Processing: Produced events from game updates
        EventManager.processEvents()

        // Update render transforms with the calculated alpha value for frame smoothing and ready them for
        // game entities to use them directly.
        for (transform in transforms) {
            transform.updateRenderTransform(alpha)
        }

        // Finally render using the provided rendering engine
        // We don't record here because this may not be where rendering actually occurs. The rendering engine
        // is responsible for recording render timings.
        this.renderingEngine.render {
            this@StormEngine.currentState!!.render(this, 0.0, 0.0)
        }

        // Update the internal snapshot of the TelemetryTracker
        TelemetryTracker.update(currentTimeSeconds, elapsedTimeSeconds)
    }
}
