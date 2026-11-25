package com.example.service

import com.example.util.DeadzoneMath
import kotlin.math.abs

/**
 * Pure state machine that arbitrates touch gestures on the floating puck:
 * - Micro-jitter tolerance vs Puck dragging initiation
 * - Separation of Double-Tap Circle to Search vs Long-Press control mode
 * - Single-axis locking for Brightness / Volume control
 * - Clean cancellation and multi-touch safety
 */
class PuckGestureArbiter(
    var deadzonePx: Float,
    var doubleTapTimeoutMs: Long = 280L,
    var doubleTapSlopPx: Float = 50f
) {
    enum class State {
        IDLE,
        PENDING,         // First tap DOWN, waiting for long-press timer or drag > deadzone
        CTS_PENDING,     // Second tap DOWN within window, candidate for Circle to Search
        DRAGGING,        // Puck actively moving across screen
        CONTROL_FREE,    // Long press activated, waiting for axis lock > deadzone
        CONTROL_LOCKED   // Axis locked to horizontal or vertical
    }

    enum class LockedAxis { NONE, HORIZONTAL, VERTICAL }

    sealed class Action {
        object ScheduleLongPress : Action()
        object CancelLongPress : Action()
        object CancelSingleTap : Action()
        data class ScheduleSingleTap(val delayMs: Long) : Action()
        data class StartDragging(val anchorX: Float, val anchorY: Float) : Action()
        data class UpdateDragging(val deltaX: Float, val deltaY: Float) : Action()
        data class EndDragging(val velX: Float) : Action()
        object EnterControlMode : Action()
        data class LockAxis(val axis: LockedAxis, val anchorX: Float, val anchorY: Float) : Action()
        data class UpdateControl(val delta: Float, val axis: LockedAxis) : Action()
        object EndControlMode : Action()
        object TriggerCircleToSearch : Action()
        object ShowMenu : Action()
        object ResetToIdle : Action()
    }

    var state: State = State.IDLE
        private set
    var lockedAxis: LockedAxis = LockedAxis.NONE
        private set

    var downRawX: Float = 0f
        private set
    var downRawY: Float = 0f
        private set
    var dragAnchorX: Float = 0f
        private set
    var dragAnchorY: Float = 0f
        private set
    var controlAnchorX: Float = 0f
        private set
    var controlAnchorY: Float = 0f
        private set
    var lockAnchorX: Float = 0f
        private set
    var lockAnchorY: Float = 0f
        private set

    private var firstTapUpTimeMs = 0L
    private var firstTapUpX = 0f
    private var firstTapUpY = 0f
    var isWaitingForSecondTap = false
        private set

    fun onDown(
        rawX: Float,
        rawY: Float,
        nowMs: Long,
        doubleTapEnabled: Boolean,
        menuWasOpen: Boolean
    ): List<Action> {
        val actions = mutableListOf<Action>()
        downRawX = rawX
        downRawY = rawY

        val isSecondTap = doubleTapEnabled &&
                isWaitingForSecondTap &&
                (nowMs - firstTapUpTimeMs) <= doubleTapTimeoutMs &&
                DeadzoneMath.distance(rawX, rawY, firstTapUpX, firstTapUpY) <= doubleTapSlopPx

        isWaitingForSecondTap = false
        actions.add(Action.CancelSingleTap)

        if (isSecondTap) {
            state = State.CTS_PENDING
            // Decision 2: Do NOT schedule long-press timer on second tap candidate!
        } else {
            state = State.PENDING
            actions.add(Action.ScheduleLongPress)
        }
        return actions
    }

    fun onMove(rawX: Float, rawY: Float): List<Action> {
        val actions = mutableListOf<Action>()
        val totalDisplacement = DeadzoneMath.distance(downRawX, downRawY, rawX, rawY)

        when (state) {
            State.PENDING -> {
                if (DeadzoneMath.isOutsideDeadzone(rawX - downRawX, rawY - downRawY, deadzonePx)) {
                    // Jitter exceeded -> cancel long press, begin dragging with re-anchor (Decision 4 / T2)
                    actions.add(Action.CancelLongPress)
                    state = State.DRAGGING
                    dragAnchorX = rawX
                    dragAnchorY = rawY
                    actions.add(Action.StartDragging(dragAnchorX, dragAnchorY))
                }
                // If within deadzone: ignore as jitter! Long press timer continues!
            }
            State.CTS_PENDING -> {
                if (DeadzoneMath.isOutsideDeadzone(rawX - downRawX, rawY - downRawY, deadzonePx)) {
                    // Exceeded deadzone during second tap -> cancel CTS candidate and switch to dragging (Decision 5 / T3)
                    state = State.DRAGGING
                    dragAnchorX = rawX
                    dragAnchorY = rawY
                    actions.add(Action.StartDragging(dragAnchorX, dragAnchorY))
                }
            }
            State.DRAGGING -> {
                actions.add(Action.UpdateDragging(rawX - dragAnchorX, rawY - dragAnchorY))
            }
            State.CONTROL_FREE -> {
                val dx = rawX - controlAnchorX
                val dy = rawY - controlAnchorY
                val absX = abs(dx)
                val absY = abs(dy)
                if (maxOf(absX, absY) > deadzonePx) {
                    // Lock axis once (Decision 6 / T7)
                    lockedAxis = if (absX > absY) LockedAxis.HORIZONTAL else LockedAxis.VERTICAL
                    lockAnchorX = rawX
                    lockAnchorY = rawY
                    state = State.CONTROL_LOCKED
                    actions.add(Action.LockAxis(lockedAxis, lockAnchorX, lockAnchorY))
                }
            }
            State.CONTROL_LOCKED -> {
                val delta = when (lockedAxis) {
                    LockedAxis.HORIZONTAL -> rawX - lockAnchorX
                    LockedAxis.VERTICAL -> -(rawY - lockAnchorY)
                    LockedAxis.NONE -> 0f
                }
                actions.add(Action.UpdateControl(delta, lockedAxis))
            }
            State.IDLE -> {}
        }
        return actions
    }

    fun onLongPressTriggered(rawX: Float, rawY: Float): List<Action> {
        val actions = mutableListOf<Action>()
        if (state == State.PENDING) {
            state = State.CONTROL_FREE
            controlAnchorX = rawX
            controlAnchorY = rawY
            lockedAxis = LockedAxis.NONE
            actions.add(Action.EnterControlMode)
        }
        return actions
    }

    fun onUp(
        rawX: Float,
        rawY: Float,
        nowMs: Long,
        doubleTapEnabled: Boolean,
        menuWasOpen: Boolean,
        velX: Float
    ): List<Action> {
        val actions = mutableListOf<Action>()
        when (state) {
            State.CTS_PENDING -> {
                // If it remained within deadzone on UP -> Trigger Circle to Search!
                val dist = DeadzoneMath.distance(downRawX, downRawY, rawX, rawY)
                if (dist <= deadzonePx) {
                    actions.add(Action.TriggerCircleToSearch)
                }
                state = State.IDLE
            }
            State.PENDING -> {
                actions.add(Action.CancelLongPress)
                if (doubleTapEnabled) {
                    isWaitingForSecondTap = true
                    firstTapUpTimeMs = nowMs
                    firstTapUpX = rawX
                    firstTapUpY = rawY
                    if (!menuWasOpen) {
                        actions.add(Action.ScheduleSingleTap(doubleTapTimeoutMs))
                    }
                } else if (!menuWasOpen) {
                    actions.add(Action.ShowMenu)
                }
                state = State.IDLE
            }
            State.DRAGGING -> {
                actions.add(Action.EndDragging(velX))
                state = State.IDLE
            }
            State.CONTROL_FREE, State.CONTROL_LOCKED -> {
                actions.add(Action.EndControlMode)
                state = State.IDLE
                lockedAxis = LockedAxis.NONE
            }
            State.IDLE -> {}
        }
        return actions
    }

    fun onCancelOrPointerDown(): List<Action> {
        val actions = mutableListOf<Action>()
        actions.add(Action.CancelLongPress)
        actions.add(Action.CancelSingleTap)
        if (state == State.DRAGGING) {
            actions.add(Action.EndDragging(0f))
        } else if (state == State.CONTROL_FREE || state == State.CONTROL_LOCKED) {
            actions.add(Action.EndControlMode)
        }
        state = State.IDLE
        lockedAxis = LockedAxis.NONE
        isWaitingForSecondTap = false
        actions.add(Action.ResetToIdle)
        return actions
    }
}
