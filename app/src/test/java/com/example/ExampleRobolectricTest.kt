package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Smart Puck", appName)
  }

  @Test
  fun `verify axis lock preferences default and update`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.PuckPreferences(context)
    
    // Default mapping: Horizontal = Brightness, Vertical = Volume (swapAxes = false)
    assertEquals(false, prefs.swapAxes)
    assertEquals(8, prefs.deadzoneDp)
    assertEquals(8, prefs.axisLockThresholdPx)

    // Updating swapAxes and threshold
    prefs.swapAxes = true
    assertEquals(true, prefs.swapAxes)
    assertEquals(true, prefs.swapAxesState.value)

    prefs.deadzoneDp = 14
    assertEquals(14, prefs.deadzoneDp)
    assertEquals(14, prefs.deadzoneDpState.value)
    assertEquals(14, prefs.axisLockThresholdPx)
    assertEquals(14, prefs.axisLockThresholdPxState.value)

    // Coercion test: arbitrary numbers coerce to closest supported deadzone
    prefs.deadzoneDp = 5
    assertEquals(4, prefs.deadzoneDp)
    prefs.deadzoneDp = 11
    assertEquals(8, prefs.deadzoneDp)
    prefs.deadzoneDp = 18
    assertEquals(20, prefs.deadzoneDp)
  }

  @Test
  fun `verify double tap circle to search preferences and speed modes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.PuckPreferences(context)

    // Enabled by default in Automatic speed mode
    assertEquals(true, prefs.doubleTapCtsEnabled)
    assertEquals(com.example.data.PuckPreferences.SPEED_MODE_AUTO, prefs.doubleTapSpeedMode)
    assertEquals(true, prefs.menuOrder.contains("circle_to_search"))

    // Switch to Manual speed mode and adjust delay
    prefs.doubleTapSpeedMode = com.example.data.PuckPreferences.SPEED_MODE_MANUAL
    prefs.doubleTapCustomDelayMs = 340
    assertEquals(com.example.data.PuckPreferences.SPEED_MODE_MANUAL, prefs.doubleTapSpeedMode)
    assertEquals(340, prefs.doubleTapCustomDelayMs)
    assertEquals(340, prefs.getEffectiveDoubleTapDelayMs())

    // Verify bounds clamping [140..500]
    prefs.doubleTapCustomDelayMs = 80
    assertEquals(com.example.data.PuckPreferences.MIN_DOUBLE_TAP_MS, prefs.doubleTapCustomDelayMs)
    prefs.doubleTapCustomDelayMs = 900
    assertEquals(com.example.data.PuckPreferences.MAX_DOUBLE_TAP_MS, prefs.doubleTapCustomDelayMs)

    // Verify Bottom Bar Hold Duration Automatic (850ms) and Manual [400..1500ms]
    assertEquals(com.example.data.PuckPreferences.SPEED_MODE_AUTO, prefs.ctsHoldMode)
    assertEquals(850, prefs.getEffectiveCtsHoldDurationMs())

    prefs.ctsHoldMode = com.example.data.PuckPreferences.SPEED_MODE_MANUAL
    prefs.ctsCustomHoldDurationMs = 1100
    assertEquals(com.example.data.PuckPreferences.SPEED_MODE_MANUAL, prefs.ctsHoldMode)
    assertEquals(1100, prefs.getEffectiveCtsHoldDurationMs())

    prefs.ctsCustomHoldDurationMs = 200
    assertEquals(com.example.data.PuckPreferences.MIN_CTS_HOLD_MS, prefs.ctsCustomHoldDurationMs)
    prefs.ctsCustomHoldDurationMs = 2000
    assertEquals(com.example.data.PuckPreferences.MAX_CTS_HOLD_MS, prefs.ctsCustomHoldDurationMs)
  }

  @Test
  fun `verify independent honest permission pipelines and directBootAware removal`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val componentName = android.content.ComponentName(
      context,
      com.example.service.PuckAccessibilityService::class.java
    )
    val componentString = "${context.packageName}/${com.example.service.PuckAccessibilityService::class.java.name}"

    // 1. Verify directBootAware is false on PuckAccessibilityService & FloatingPuckService
    val serviceInfo = context.packageManager.getServiceInfo(componentName, 0)
    assertEquals(false, serviceInfo.directBootAware)

    // 2. When OS Settings toggle is ON but binder is dead (!isServiceAliveAndBound),
    // honest checks MUST detect zombie ("Not working") state and NOT claim granted!
    android.provider.Settings.Secure.putString(
      context.contentResolver,
      android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
      componentString
    )
    assertEquals(true, com.example.util.PuckPermissionManager.isAccessibilityEnabledInOs(context))
    assertEquals(false, com.example.util.PuckPermissionManager.isLockScreenGranted(context))
    assertEquals(false, com.example.util.PuckPermissionManager.isScreenshotGranted(context))
    assertEquals(false, com.example.util.PuckPermissionManager.isCircleToSearchGranted(context))
    assertEquals(true, com.example.util.PuckPermissionManager.isLockScreenZombieState(context))
    assertEquals(true, com.example.util.PuckPermissionManager.isScreenshotZombieState(context))
    assertEquals(true, com.example.util.PuckPermissionManager.isCircleToSearchZombieState(context))

    // 3. Verify WRITE_SECURE_SETTINGS gating: returns false if permission not held
    com.example.util.PuckPermissionManager.resetSelfHealDebounce()
    assertEquals(false, com.example.util.PuckPermissionManager.ensureAccessibilityServiceAlive(context))

    // 4. Grant WRITE_SECURE_SETTINGS and verify Force Toggle-Cycle (Remove -> 80ms -> Re-Add)
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.WRITE_SECURE_SETTINGS)
    com.example.util.PuckPermissionManager.resetSelfHealDebounce()

    val healTriggered = com.example.util.PuckPermissionManager.ensureAccessibilityServiceAlive(
      context = context,
      forceImmediate = true
    )
    assertEquals(true, healTriggered)

    // Immediately after Phase A (0ms), our component was stripped from ENABLED_ACCESSIBILITY_SERVICES
    val duringFlush = android.provider.Settings.Secure.getString(
      context.contentResolver,
      android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: ""
    assertEquals(false, duringFlush.contains("PuckAccessibilityService"))

    // Advance main looper by 100ms (>= 80ms flush delay) and verify Phase B re-added the component
    org.robolectric.shadows.ShadowLooper.idleMainLooper(100, java.util.concurrent.TimeUnit.MILLISECONDS)
    val afterReAdd = android.provider.Settings.Secure.getString(
      context.contentResolver,
      android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: ""
    assertEquals(true, afterReAdd.contains(componentString))
    assertEquals(
      1,
      android.provider.Settings.Secure.getInt(
        context.contentResolver,
        android.provider.Settings.Secure.ACCESSIBILITY_ENABLED,
        0
      )
    )

    // 5. Verify in-process queued recovery accepts actions when OS setting is ON
    assertEquals(true, com.example.util.PuckPermissionManager.executeLockScreen(context))
    assertEquals(true, com.example.util.PuckPermissionManager.executeScreenshot(context))
    assertEquals(true, com.example.util.PuckPermissionManager.executeCircleToSearch(context, 850L))
  }

  @Test
  fun `verify DeadzoneMath conversions and legacy migration logic`() {
    // 1. Conversion dpToPx across densities
    assertEquals(8f, com.example.util.DeadzoneMath.dpToPx(8f, 1.0f), 0.001f)
    assertEquals(21f, com.example.util.DeadzoneMath.dpToPx(8f, 2.625f), 0.001f)
    assertEquals(28f, com.example.util.DeadzoneMath.dpToPx(8f, 3.5f), 0.001f)
    assertEquals(1f, com.example.util.DeadzoneMath.dpToPx(0.1f, 1.0f), 0.001f) // Clamped to at least 1f

    // 2. Coercion to allowed deadzone values
    assertEquals(4, com.example.util.DeadzoneMath.coerceDeadzone(3))
    assertEquals(4, com.example.util.DeadzoneMath.coerceDeadzone(4))
    assertEquals(4, com.example.util.DeadzoneMath.coerceDeadzone(5))
    assertEquals(8, com.example.util.DeadzoneMath.coerceDeadzone(7))
    assertEquals(8, com.example.util.DeadzoneMath.coerceDeadzone(8))
    assertEquals(8, com.example.util.DeadzoneMath.coerceDeadzone(10))
    assertEquals(14, com.example.util.DeadzoneMath.coerceDeadzone(12))
    assertEquals(14, com.example.util.DeadzoneMath.coerceDeadzone(14))
    assertEquals(14, com.example.util.DeadzoneMath.coerceDeadzone(16))
    assertEquals(20, com.example.util.DeadzoneMath.coerceDeadzone(18))
    assertEquals(20, com.example.util.DeadzoneMath.coerceDeadzone(20))
    assertEquals(20, com.example.util.DeadzoneMath.coerceDeadzone(25))

    // 3. Legacy threshold migration (2..10 px -> 4, 8, 14, 20 dp)
    assertEquals(4, com.example.util.DeadzoneMath.migrateLegacyThreshold(2))
    assertEquals(4, com.example.util.DeadzoneMath.migrateLegacyThreshold(3))
    assertEquals(8, com.example.util.DeadzoneMath.migrateLegacyThreshold(4))
    assertEquals(8, com.example.util.DeadzoneMath.migrateLegacyThreshold(6))
    assertEquals(14, com.example.util.DeadzoneMath.migrateLegacyThreshold(7))
    assertEquals(14, com.example.util.DeadzoneMath.migrateLegacyThreshold(8))
    assertEquals(20, com.example.util.DeadzoneMath.migrateLegacyThreshold(9))
    assertEquals(20, com.example.util.DeadzoneMath.migrateLegacyThreshold(10))
    assertEquals(8, com.example.util.DeadzoneMath.migrateLegacyThreshold(null))
    assertEquals(8, com.example.util.DeadzoneMath.migrateLegacyThreshold(99))

    // 4. Outside deadzone check
    assertEquals(false, com.example.util.DeadzoneMath.isOutsideDeadzone(2f, 3f, 8f)) // 4+9 = 13 <= 64
    assertEquals(true, com.example.util.DeadzoneMath.isOutsideDeadzone(6f, 6f, 8f)) // 36+36 = 72 > 64
  }

  @Test
  fun `verify PuckGestureArbiter micro-jitter tolerance and drag re-anchoring`() {
    val arbiter = com.example.service.PuckGestureArbiter(deadzonePx = 16f)

    // DOWN event
    val downActions = arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1000L, doubleTapEnabled = true, menuWasOpen = false)
    assertEquals(com.example.service.PuckGestureArbiter.State.PENDING, arbiter.state)
    assertEquals(true, downActions.any { it is com.example.service.PuckGestureArbiter.Action.ScheduleLongPress })

    // Micro-jitter: moves of 3px and 5px (total distance <= 16f) MUST be ignored
    val move1Actions = arbiter.onMove(rawX = 103f, rawY = 204f) // dist = 5 <= 16
    assertEquals(com.example.service.PuckGestureArbiter.State.PENDING, arbiter.state)
    assertEquals(0, move1Actions.size)

    val move2Actions = arbiter.onMove(rawX = 108f, rawY = 208f) // dist = hypot(8, 8) = 11.3 <= 16
    assertEquals(com.example.service.PuckGestureArbiter.State.PENDING, arbiter.state)
    assertEquals(0, move2Actions.size)

    // Crossing deadzone: moves to (115, 215) -> dist = hypot(15, 15) = 21.2 > 16
    val move3Actions = arbiter.onMove(rawX = 115f, rawY = 215f)
    assertEquals(com.example.service.PuckGestureArbiter.State.DRAGGING, arbiter.state)
    assertEquals(true, move3Actions.any { it is com.example.service.PuckGestureArbiter.Action.CancelLongPress })
    val startDrag = move3Actions.firstOrNull { it is com.example.service.PuckGestureArbiter.Action.StartDragging }
        as? com.example.service.PuckGestureArbiter.Action.StartDragging
    org.junit.Assert.assertNotNull(startDrag)
    // T2: Re-anchored to the moment threshold was crossed (115, 215)
    assertEquals(115f, startDrag!!.anchorX, 0.001f)
    assertEquals(215f, startDrag.anchorY, 0.001f)

    // Further drag updates are relative to re-anchored position
    val move4Actions = arbiter.onMove(rawX = 120f, rawY = 225f)
    val updateDrag = move4Actions.firstOrNull { it is com.example.service.PuckGestureArbiter.Action.UpdateDragging }
        as? com.example.service.PuckGestureArbiter.Action.UpdateDragging
    org.junit.Assert.assertNotNull(updateDrag)
    assertEquals(5f, updateDrag!!.deltaX, 0.001f)
    assertEquals(10f, updateDrag.deltaY, 0.001f)
  }

  @Test
  fun `verify second tap candidate isolates long press timer and triggers Circle to Search`() {
    val arbiter = com.example.service.PuckGestureArbiter(deadzonePx = 16f, doubleTapTimeoutMs = 280L)

    // First tap DOWN + UP
    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1000L, doubleTapEnabled = true, menuWasOpen = false)
    arbiter.onUp(rawX = 100f, rawY = 200f, nowMs = 1050L, doubleTapEnabled = true, menuWasOpen = false, velX = 0f)
    assertEquals(true, arbiter.isWaitingForSecondTap)

    // Second tap DOWN within delay (120ms later)
    val secondTapActions = arbiter.onDown(rawX = 102f, rawY = 201f, nowMs = 1170L, doubleTapEnabled = true, menuWasOpen = false)
    assertEquals(com.example.service.PuckGestureArbiter.State.CTS_PENDING, arbiter.state)
    // CRITICAL: ScheduleLongPress MUST NOT be emitted!
    assertEquals(false, secondTapActions.any { it is com.example.service.PuckGestureArbiter.Action.ScheduleLongPress })

    // Micro-jitter during second tap inside deadzone
    arbiter.onMove(rawX = 104f, rawY = 202f)
    assertEquals(com.example.service.PuckGestureArbiter.State.CTS_PENDING, arbiter.state)

    // UP inside deadzone: triggers Circle to Search!
    val upActions = arbiter.onUp(rawX = 104f, rawY = 202f, nowMs = 1220L, doubleTapEnabled = true, menuWasOpen = false, velX = 0f)
    assertEquals(com.example.service.PuckGestureArbiter.State.IDLE, arbiter.state)
    assertEquals(true, upActions.any { it is com.example.service.PuckGestureArbiter.Action.TriggerCircleToSearch })
  }

  @Test
  fun `verify second tap moving outside deadzone cancels CTS and switches to dragging`() {
    val arbiter = com.example.service.PuckGestureArbiter(deadzonePx = 16f, doubleTapTimeoutMs = 280L)

    // First tap DOWN + UP
    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1000L, doubleTapEnabled = true, menuWasOpen = false)
    arbiter.onUp(rawX = 100f, rawY = 200f, nowMs = 1050L, doubleTapEnabled = true, menuWasOpen = false, velX = 0f)

    // Second tap DOWN -> CTS_PENDING
    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1170L, doubleTapEnabled = true, menuWasOpen = false)
    assertEquals(com.example.service.PuckGestureArbiter.State.CTS_PENDING, arbiter.state)

    // Second tap drags outside deadzone: (100, 200) -> (130, 200) (dist 30 > 16)
    val moveActions = arbiter.onMove(rawX = 130f, rawY = 200f)
    assertEquals(com.example.service.PuckGestureArbiter.State.DRAGGING, arbiter.state)
    assertEquals(true, moveActions.any { it is com.example.service.PuckGestureArbiter.Action.StartDragging })

    // UP does NOT trigger Circle to Search
    val upActions = arbiter.onUp(rawX = 150f, rawY = 200f, nowMs = 1300L, doubleTapEnabled = true, menuWasOpen = false, velX = 50f)
    assertEquals(com.example.service.PuckGestureArbiter.State.IDLE, arbiter.state)
    assertEquals(false, upActions.any { it is com.example.service.PuckGestureArbiter.Action.TriggerCircleToSearch })
    assertEquals(true, upActions.any { it is com.example.service.PuckGestureArbiter.Action.EndDragging })
  }

  @Test
  fun `verify control mode locks dominant axis once and re-anchors origin`() {
    val arbiter = com.example.service.PuckGestureArbiter(deadzonePx = 16f)

    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1000L, doubleTapEnabled = false, menuWasOpen = false)
    arbiter.onLongPressTriggered(rawX = 100f, rawY = 200f)
    assertEquals(com.example.service.PuckGestureArbiter.State.CONTROL_FREE, arbiter.state)
    assertEquals(com.example.service.PuckGestureArbiter.LockedAxis.NONE, arbiter.lockedAxis)

    // Micro-jitter inside deadzone in control mode does not lock axis
    arbiter.onMove(rawX = 105f, rawY = 204f)
    assertEquals(com.example.service.PuckGestureArbiter.State.CONTROL_FREE, arbiter.state)

    // Exceeding deadzone with dominant horizontal movement: dx = 25, dy = 8
    val lockActions = arbiter.onMove(rawX = 125f, rawY = 208f)
    assertEquals(com.example.service.PuckGestureArbiter.State.CONTROL_LOCKED, arbiter.state)
    assertEquals(com.example.service.PuckGestureArbiter.LockedAxis.HORIZONTAL, arbiter.lockedAxis)
    val lockAction = lockActions.firstOrNull { it is com.example.service.PuckGestureArbiter.Action.LockAxis }
        as? com.example.service.PuckGestureArbiter.Action.LockAxis
    org.junit.Assert.assertNotNull(lockAction)
    assertEquals(com.example.service.PuckGestureArbiter.LockedAxis.HORIZONTAL, lockAction!!.axis)
    assertEquals(125f, lockAction.anchorX, 0.001f)

    // Further diagonal move: horizontal remains locked, vertical drift ignored
    val controlActions = arbiter.onMove(rawX = 145f, rawY = 280f)
    val updateAction = controlActions.firstOrNull { it is com.example.service.PuckGestureArbiter.Action.UpdateControl }
        as? com.example.service.PuckGestureArbiter.Action.UpdateControl
    org.junit.Assert.assertNotNull(updateAction)
    assertEquals(20f, updateAction!!.delta, 0.001f) // 145 - 125 (re-anchored at lock point)
    assertEquals(com.example.service.PuckGestureArbiter.LockedAxis.HORIZONTAL, updateAction.axis)
  }

  @Test
  fun `verify touch cancellation resets to IDLE cleanly without CTS`() {
    val arbiter = com.example.service.PuckGestureArbiter(deadzonePx = 16f)

    // Start in second tap candidate
    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1000L, doubleTapEnabled = true, menuWasOpen = false)
    arbiter.onUp(rawX = 100f, rawY = 200f, nowMs = 1050L, doubleTapEnabled = true, menuWasOpen = false, velX = 0f)
    arbiter.onDown(rawX = 100f, rawY = 200f, nowMs = 1150L, doubleTapEnabled = true, menuWasOpen = false)
    assertEquals(com.example.service.PuckGestureArbiter.State.CTS_PENDING, arbiter.state)

    // ACTION_CANCEL or ACTION_POINTER_DOWN occurs
    val cancelActions = arbiter.onCancelOrPointerDown()
    assertEquals(com.example.service.PuckGestureArbiter.State.IDLE, arbiter.state)
    assertEquals(false, cancelActions.any { it is com.example.service.PuckGestureArbiter.Action.TriggerCircleToSearch })
    assertEquals(true, cancelActions.any { it is com.example.service.PuckGestureArbiter.Action.ResetToIdle })
  }

  @Test
  fun `verify hudColorMode defaults updates normalizes and remains independent of menuColorMode`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.PuckPreferences(context)

    // Defaults to classic brown independently
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN, prefs.hudColorMode)
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN, prefs.hudColorModeState.value)
    assertEquals(0xFF795548.toInt(), prefs.getEffectiveHudColor())

    // Update hudColorMode to match puck without altering menuColorMode
    prefs.puckColor = 0xFF1A73E8.toInt() // Blue puck
    prefs.menuColorMode = com.example.data.PuckPreferences.MENU_COLOR_CLASSIC_BROWN
    prefs.hudColorMode = com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK, prefs.hudColorMode)
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK, prefs.hudColorModeState.value)
    assertEquals(0xFF1A73E8.toInt(), prefs.getEffectiveHudColor())
    assertEquals(com.example.data.PuckPreferences.MENU_COLOR_CLASSIC_BROWN, prefs.menuColorMode)

    // Select independent color from ball swatches for HUD preview pill
    val tealSwatch = com.example.data.PuckPreferences.PUCK_COLOR_SWATCHES.first { it == 0xFF00897B.toInt() }
    prefs.hudColor = tealSwatch
    prefs.hudColorMode = com.example.data.PuckPreferences.HUD_COLOR_CUSTOM
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_CUSTOM, prefs.hudColorMode)
    assertEquals(tealSwatch, prefs.hudColor)
    assertEquals(tealSwatch, prefs.hudColorState.value)
    assertEquals(tealSwatch, prefs.getEffectiveHudColor())
    // Puck color must remain Blue
    assertEquals(0xFF1A73E8.toInt(), prefs.puckColor)

    // Invalid value normalizes back to classic brown
    prefs.hudColorMode = "unsupported_style"
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN, prefs.hudColorMode)
    assertEquals(com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN, prefs.hudColorModeState.value)
    assertEquals(0xFF795548.toInt(), prefs.getEffectiveHudColor())
  }

  @Test
  fun `verify doubleTapLockEnabled enforces mutual exclusion with doubleTapCtsEnabled`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.PuckPreferences(context)

    // By default CTS double-tap is enabled, so double-tap lock must be false
    assertEquals(true, prefs.doubleTapCtsEnabled)
    assertEquals(false, prefs.doubleTapLockEnabled)
    assertEquals(false, prefs.doubleTapLockEnabledState.value)
    assertEquals(true, prefs.isAnyDoubleTapEnabled)

    // Attempting to enable double-tap lock while CTS is enabled must be rejected
    prefs.doubleTapLockEnabled = true
    assertEquals(false, prefs.doubleTapLockEnabled)
    assertEquals(false, prefs.doubleTapLockEnabledState.value)

    // Turning CTS off disables any double-tap until lock is enabled
    prefs.doubleTapCtsEnabled = false
    assertEquals(false, prefs.doubleTapCtsEnabled)
    assertEquals(false, prefs.isAnyDoubleTapEnabled)

    // Now double-tap lock can be enabled
    prefs.doubleTapLockEnabled = true
    assertEquals(true, prefs.doubleTapLockEnabled)
    assertEquals(true, prefs.doubleTapLockEnabledState.value)
    assertEquals(true, prefs.isAnyDoubleTapEnabled)

    // Re-enabling CTS automatically turns off double-tap lock and syncs state flow
    prefs.doubleTapCtsEnabled = true
    assertEquals(true, prefs.doubleTapCtsEnabled)
    assertEquals(false, prefs.doubleTapLockEnabled)
    assertEquals(false, prefs.doubleTapLockEnabledState.value)
    assertEquals(true, prefs.isAnyDoubleTapEnabled)
  }
}
