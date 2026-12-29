package com.dsh.agentlite.perf

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.view.Display
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.roundToInt

enum class PerfTier {
  HIGH_REFRESH,
  BALANCED,
  LOW_END
}

/**
 * Hardware-adaptive rendering & frame-rate profile (zero root, pure Android APIs).
 *
 * - Flagship high-refresh devices (e.g. OnePlus 15 165Hz / 120Hz+ with >= 6GB RAM):
 *   negotiates the display's native peak refresh mode at current resolution, keeps real AGSL
 *   progressive blur, floating glass NavigationBar, and Fast Kawase dialog blur.
 * - Balanced mid-range devices (4-6GB RAM / API 31-33 / power-saver):
 *   keeps high refresh rate where supported, disables offscreen contour glow & offscreen pager pages.
 * - Low-end devices (<= 4GB RAM / isLowRamDevice / user-selected "low"):
 *   eliminates multi-pass AGSL shaders (solid translucent bars, zero-shader floating capsule,
 *   no Kawase blur, no eager 180MB Whisper preload) so even entry-level hardware stays smooth.
 */
@Immutable
data class AgentPerfConfig(
  val tier: PerfTier,
  val modeKey: String,
  val targetRefreshHz: Float,
  val maxDisplayHz: Float,
  val totalRamMb: Int,
  val liveBlurEnabled: Boolean,
  val floatingGlassNavBar: Boolean,
  val contourGlowEnabled: Boolean,
  val dialogKawaseBlur: Boolean,
  val pagerOffscreenPages: Int,
  val eagerAsrWarmup: Boolean,
  val summaryLabel: String
)

internal val LocalAgentPerfConfig = staticCompositionLocalOf {
  AgentPerfConfig(
    tier = PerfTier.HIGH_REFRESH,
    modeKey = "auto",
    targetRefreshHz = 120f,
    maxDisplayHz = 120f,
    totalRamMb = 8192,
    liveBlurEnabled = true,
    floatingGlassNavBar = true,
    contourGlowEnabled = true,
    dialogKawaseBlur = true,
    pagerOffscreenPages = 1,
    eagerAsrWarmup = true,
    summaryLabel = "旗舰高刷"
  )
}

object DevicePerfProfile {

  @JvmStatic
  fun isLowRamDevice(ctx: Context): Boolean {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
    if (am.isLowRamDevice) return true
    val mi = ActivityManager.MemoryInfo()
    am.getMemoryInfo(mi)
    val totalMb = (mi.totalMem / (1024L * 1024L)).toInt()
    return totalMb in 1..4400
  }

  fun resolve(ctx: Context, requestedMode: String): AgentPerfConfig {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val mi = ActivityManager.MemoryInfo()
    val totalRamMb = if (am != null) {
      am.getMemoryInfo(mi)
      (mi.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1024)
    } else 6144
    val lowRamFlag = am?.isLowRamDevice == true
    val cores = Runtime.getRuntime().availableProcessors()
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val powerSave = pm?.isPowerSaveMode == true

    val maxDisplayHz = findMaxRefreshHz(ctx)
    val tier = when (requestedMode) {
      "high" -> PerfTier.HIGH_REFRESH
      "low" -> PerfTier.LOW_END
      else -> when {
        lowRamFlag || totalRamMb <= 4400 || (cores <= 4 && Build.VERSION.SDK_INT < 34) -> PerfTier.LOW_END
        powerSave || totalRamMb <= 6400 || Build.VERSION.SDK_INT < 34 -> PerfTier.BALANCED
        else -> PerfTier.HIGH_REFRESH
      }
    }

    val ramGb = ((totalRamMb + 512) / 1024).coerceAtLeast(1)
    val hzInt = maxDisplayHz.roundToInt()

    return when (tier) {
      PerfTier.HIGH_REFRESH -> AgentPerfConfig(
        tier = tier,
        modeKey = requestedMode,
        targetRefreshHz = maxDisplayHz,
        maxDisplayHz = maxDisplayHz,
        totalRamMb = totalRamMb,
        liveBlurEnabled = Build.VERSION.SDK_INT >= 33,
        floatingGlassNavBar = Build.VERSION.SDK_INT >= 34,
        contourGlowEnabled = Build.VERSION.SDK_INT >= 34 && !powerSave,
        dialogKawaseBlur = Build.VERSION.SDK_INT >= 33,
        pagerOffscreenPages = 1,
        eagerAsrWarmup = totalRamMb >= 6000,
        summaryLabel = "高刷旗舰（${hzInt}Hz · ${ramGb}GB 内存）"
      )
      PerfTier.BALANCED -> AgentPerfConfig(
        tier = tier,
        modeKey = requestedMode,
        targetRefreshHz = maxDisplayHz.coerceAtMost(120f),
        maxDisplayHz = maxDisplayHz,
        totalRamMb = totalRamMb,
        liveBlurEnabled = Build.VERSION.SDK_INT >= 33 && !powerSave,
        floatingGlassNavBar = Build.VERSION.SDK_INT >= 34 && !powerSave,
        contourGlowEnabled = false,
        dialogKawaseBlur = false,
        pagerOffscreenPages = 0,
        eagerAsrWarmup = totalRamMb >= 6000,
        summaryLabel = if (powerSave) "省电均衡（已减重毛玻璃）" else "均衡模式（${hzInt}Hz · ${ramGb}GB 内存）"
      )
      PerfTier.LOW_END -> AgentPerfConfig(
        tier = tier,
        modeKey = requestedMode,
        targetRefreshHz = 60f,
        maxDisplayHz = maxDisplayHz,
        totalRamMb = totalRamMb,
        liveBlurEnabled = false,
        floatingGlassNavBar = false,
        contourGlowEnabled = false,
        dialogKawaseBlur = false,
        pagerOffscreenPages = 0,
        eagerAsrWarmup = false,
        summaryLabel = "低配流畅（关闭重度模糊 · ${ramGb}GB 内存）"
      )
    }
  }

  /**
   * Requests the display's native peak refresh rate mode at the current physical resolution
   * (e.g. 165Hz on OnePlus 15 PLK110) so ColorOS / Android does not throttle scrolling down to 60/90Hz.
   * On LOW_END mode, releases the high-refresh lock to save battery and GPU fill-rate.
   */
  @JvmStatic
  fun applyWindowRefreshRate(activity: Activity, perf: AgentPerfConfig) {
    val window = activity.window ?: return
    val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      activity.display
    } else {
      @Suppress("DEPRECATION")
      window.windowManager.defaultDisplay
    } ?: return

    val lp = window.attributes
    if (perf.tier == PerfTier.LOW_END) {
      if (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f) {
        lp.preferredDisplayModeId = 0
        lp.preferredRefreshRate = 0f
        window.attributes = lp
      }
      return
    }

    val current = display.mode
    val modes = display.supportedModes
    val best = modes
      .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
      .filter { it.refreshRate <= perf.targetRefreshHz + 1f }
      .maxByOrNull { it.refreshRate }
      ?: current

    if (lp.preferredDisplayModeId != best.modeId || lp.preferredRefreshRate != best.refreshRate) {
      lp.preferredDisplayModeId = best.modeId
      lp.preferredRefreshRate = best.refreshRate
      window.attributes = lp
    }
  }

  private fun findMaxRefreshHz(ctx: Context): Float {
    return try {
      val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        ctx.display
      } else null
      val d = display ?: run {
        val dm = ctx.getSystemService(Context.DISPLAY_SERVICE) as? android.hardware.display.DisplayManager
        dm?.getDisplay(Display.DEFAULT_DISPLAY)
      } ?: return 60f
      val cur = d.mode
      d.supportedModes
        .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
        .maxOfOrNull { it.refreshRate }
        ?: cur.refreshRate
    } catch (_: Throwable) {
      60f
    }
  }
}
