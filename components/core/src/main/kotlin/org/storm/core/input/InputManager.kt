package org.storm.core.input

import org.storm.core.utils.toMilliseconds
import java.time.Duration
import java.util.*
import kotlin.math.min

/**
 * Handles input, input history and input debouncing. Stores states of different inputs which occur and offers snapshot
 * functionality.
 */
class InputManager(
    private val debounceTime: Duration = Duration.ofMillis(200),
    private val maxInputHistory: Int = 5,
    private val maxInputDeadTimeMillis: Double = 1000.0, // time until we can safely drop
    private val maxTrackedActivations: Int = 500, // 500 consecutive activations
    private val maxTrackedFrames: Int = 100, // 100 consecutive frames
    private val maxTrackedHoldTimeMillis: Double = 60000.0 // 1m
) {

    /**
     * Number of inputs since the last state snapshot was taken
     */
    var inputsSinceLastSnapshot: Int = 0
        private set

    /**
     * Historical record of inputs in order.
     */
    val inputHistory: List<Input> get() = synchronized(this.lock) { this._inputHistory.toList() }

    private val lock = Any()
    private val activeInputs: MutableMap<String, Input> = HashMap()
    private val _inputHistory: ArrayDeque<Input> = ArrayDeque()

    /**
     * Submits an action event to the manager. This will update the state of active actions, event history and action history.
     *
     * @param event The input event to submit
     */
    fun processInput(event: InputEvent) {
        synchronized(this.lock) {
            updateActiveInputs(event)

            activeInputs[event.type]?.let { input ->
                if (input.inDebounce) return@synchronized

                updateInputHistory(input)
            }
        }
    }

    /**
     * Updates the current input state, removing dead inputs and incrementing active frames of non-dead inputs.
     *
     * @param currentTime current time in milliseconds
     */
    fun updateInputState(currentTime: Double) {
        synchronized(this.lock) {
            activeInputs.entries
                .forEach { (inputName, input) ->
                    if (currentTime - input.lastUpdateTime >= maxInputDeadTimeMillis) {
                        activeInputs.remove(inputName, input)
                    } else {
                        activeInputs[inputName] = input.copy(
                            activeFrames = min(input.activeFrames + 1, maxTrackedFrames)
                        )
                    }
                }
        }
    }

    /**
     * Resets the state of the InputManager
     */
    fun reset() {
        synchronized(this.lock) {
            this.activeInputs.clear()
            this._inputHistory.clear()
            this.inputsSinceLastSnapshot = 0
        }
    }

    /**
     * @return A snapshot of the current state of the InputManager
     */
    fun getCurrentInputState(): InputState {
        return synchronized(this.lock) {
            val inputState = InputState(
                this.activeInputs,
                this.inputHistory,
                this.inputsSinceLastSnapshot
            )

            this.inputsSinceLastSnapshot = 0

            inputState
        }
    }

    /**
     * Updates the input history with the given input while the maintaining the max history length.
     *
     * @param input Input to add to history
     */
    private fun updateInputHistory(input: Input) {
        this._inputHistory.add(input)

        if (this._inputHistory.size > maxInputHistory) {
            this._inputHistory.removeFirst()
        }

        this.inputsSinceLastSnapshot++
    }

    /**
     * Updates the active inputs based on the given input event
     *
     * @param event The input event to update the active input with
     */
    private fun updateActiveInputs(event: InputEvent) {
        if (!event.active) {
            this.activeInputs.remove(event.type)
            return
        }

        val currentTime = toMilliseconds(System.nanoTime())

        this.activeInputs.computeIfPresent(event.type) { _, info ->
            val elapsedTime = currentTime - info.lastUpdateTime
            val inDebounce = elapsedTime < debounceTime.toMillis()

            info.copy(
                activations = if (inDebounce) min(info.activations + 1, this.maxTrackedActivations) else 1,
                inDebounce = inDebounce,
                timeHeld = min(info.timeHeld + elapsedTime, this.maxTrackedHoldTimeMillis),
                lastUpdateTime = currentTime,
                rawInput = event.input
            )
        }

        this.activeInputs.putIfAbsent(
            event.type,
            Input(inDebounce = false, timeHeld = 0.0, lastUpdateTime = currentTime, rawInput = event.input)
        )
    }
}