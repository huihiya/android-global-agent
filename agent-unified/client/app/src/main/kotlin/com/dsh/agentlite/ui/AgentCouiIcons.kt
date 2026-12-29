package com.dsh.agentlite.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Compose ImageVectors matching COUI-Demo (`NavigationBar`, `TopAppBarButton`, `Item` chevrons).
 */
internal object AgentCouiVectors {

  val BackArrow: ImageVector by lazy {
    ImageVector.Builder("BackArrow", 24.dp, 24.dp, 24f, 24f).apply {
      path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(19f, 12f)
        lineTo(5.6f, 12f)
        moveTo(11.6f, 6.2f)
        lineTo(5.6f, 12f)
        lineTo(11.6f, 17.8f)
      }
    }.build()
  }

  val ChevronRight: ImageVector by lazy {
    ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
      path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.7f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        moveTo(9.4f, 6.2f)
        lineTo(15.2f, 12f)
        lineTo(9.4f, 17.8f)
      }
    }.build()
  }

  val HalfMoon: ImageVector by lazy {
    ImageVector.Builder("HalfMoon", 24.dp, 24.dp, 24f, 24f).apply {
      path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f
      ) {
        moveTo(12f, 4.2f)
        arcTo(7.8f, 7.8f, 0f, true, true, 12f, 19.8f)
        arcTo(7.8f, 7.8f, 0f, true, true, 12f, 4.2f)
        close()
      }
      path(fill = SolidColor(Color.Black)) {
        moveTo(12f, 4.2f)
        arcTo(7.8f, 7.8f, 0f, false, false, 12f, 19.8f)
        close()
      }
    }.build()
  }

  val NavGridOutline: ImageVector by lazy {
    ImageVector.Builder("NavGridOutline", 24.dp, 24.dp, 24f, 24f).apply {
      listOf(4f to 4f, 13.5f to 4f, 4f to 13.5f, 13.5f to 13.5f).forEach { (x, y) ->
        path(
          stroke = SolidColor(Color.Black),
          strokeLineWidth = 1.7f,
          strokeLineJoin = StrokeJoin.Round
        ) {
          moveTo(x + 2f, y)
          lineTo(x + 4.5f, y)
          quadTo(x + 6.5f, y, x + 6.5f, y + 2f)
          lineTo(x + 6.5f, y + 4.5f)
          quadTo(x + 6.5f, y + 6.5f, x + 4.5f, y + 6.5f)
          lineTo(x + 2f, y + 6.5f)
          quadTo(x, y + 6.5f, x, y + 4.5f)
          lineTo(x, y + 2f)
          quadTo(x, y, x + 2f, y)
          close()
        }
      }
    }.build()
  }

  val NavGridFilled: ImageVector by lazy {
    ImageVector.Builder("NavGridFilled", 24.dp, 24.dp, 24f, 24f).apply {
      listOf(4f to 4f, 13.5f to 4f, 4f to 13.5f, 13.5f to 13.5f).forEach { (x, y) ->
        path(fill = SolidColor(Color.Black)) {
          moveTo(x + 2f, y)
          lineTo(x + 4.5f, y)
          quadTo(x + 6.5f, y, x + 6.5f, y + 2f)
          lineTo(x + 6.5f, y + 4.5f)
          quadTo(x + 6.5f, y + 6.5f, x + 4.5f, y + 6.5f)
          lineTo(x + 2f, y + 6.5f)
          quadTo(x, y + 6.5f, x, y + 4.5f)
          lineTo(x, y + 2f)
          quadTo(x, y, x + 2f, y)
          close()
        }
      }
    }.build()
  }

  val NavStarOutline: ImageVector by lazy { buildStarVector(filled = false) }
  val NavStarFilled: ImageVector by lazy { buildStarVector(filled = true) }

  private fun buildStarVector(filled: Boolean): ImageVector =
    ImageVector.Builder(if (filled) "NavStarFilled" else "NavStarOutline", 24.dp, 24.dp, 24f, 24f).apply {
      path(
        fill = if (filled) SolidColor(Color.Black) else null,
        stroke = if (filled) null else SolidColor(Color.Black),
        strokeLineWidth = 1.7f,
        strokeLineJoin = StrokeJoin.Round
      ) {
        val cx = 12f
        val cy = 12.2f
        val ro = 8.4f
        val ri = 3.9f
        for (i in 0 until 10) {
          val rad = (if (i % 2 == 0) ro else ri)
          val ang = (-90.0 + i * 36.0) * PI / 180.0
          val px = cx + (cos(ang) * rad).toFloat()
          val py = cy + (sin(ang) * rad).toFloat()
          if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
      }
    }.build()

  val NavSettingsOutline: ImageVector by lazy { buildGearVector(filled = false) }
  val NavSettingsFilled: ImageVector by lazy { buildGearVector(filled = true) }

  private fun buildGearVector(filled: Boolean): ImageVector =
    ImageVector.Builder(if (filled) "NavSettingsFilled" else "NavSettingsOutline", 24.dp, 24.dp, 24f, 24f).apply {
      if (filled) {
        // Solid 8-tooth gear silhouette with clean center hole (EvenOdd), matching COUI-Demo's selected Settings icon
        path(
          fill = SolidColor(Color.Black),
          pathFillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        ) {
          val cx = 12f
          val cy = 12f
          val rOuter = 9.4f
          val rInner = 7.0f
          val teeth = 8
          val step = 360.0 / teeth
          for (i in 0 until teeth) {
            val a0 = (i * step - 10.0) * PI / 180.0
            val a1 = (i * step + 10.0) * PI / 180.0
            val a2 = (i * step + 19.0) * PI / 180.0
            val a3 = ((i + 1) * step - 19.0) * PI / 180.0
            val p0x = cx + (cos(a0) * rOuter).toFloat()
            val p0y = cy + (sin(a0) * rOuter).toFloat()
            val p1x = cx + (cos(a1) * rOuter).toFloat()
            val p1y = cy + (sin(a1) * rOuter).toFloat()
            val p2x = cx + (cos(a2) * rInner).toFloat()
            val p2y = cy + (sin(a2) * rInner).toFloat()
            val p3x = cx + (cos(a3) * rInner).toFloat()
            val p3y = cy + (sin(a3) * rInner).toFloat()
            if (i == 0) moveTo(p0x, p0y) else lineTo(p0x, p0y)
            lineTo(p1x, p1y)
            lineTo(p2x, p2y)
            lineTo(p3x, p3y)
          }
          close()
          // Center cutout circle
          moveTo(12f, 8.6f)
          arcTo(3.4f, 3.4f, 0f, true, true, 12f, 15.4f)
          arcTo(3.4f, 3.4f, 0f, true, true, 12f, 8.6f)
          close()
        }
      } else {
        path(
          stroke = SolidColor(Color.Black),
          strokeLineWidth = 1.65f,
          strokeLineCap = StrokeCap.Round,
          strokeLineJoin = StrokeJoin.Round
        ) {
          moveTo(12f, 8.8f)
          arcTo(3.2f, 3.2f, 0f, true, true, 12f, 15.2f)
          arcTo(3.2f, 3.2f, 0f, true, true, 12f, 8.8f)
          close()
        }
        path(
          stroke = SolidColor(Color.Black),
          strokeLineWidth = 1.65f,
          strokeLineCap = StrokeCap.Round,
          strokeLineJoin = StrokeJoin.Round
        ) {
          moveTo(12f, 5.4f)
          arcTo(6.6f, 6.6f, 0f, true, true, 12f, 18.6f)
          arcTo(6.6f, 6.6f, 0f, true, true, 12f, 5.4f)
          for (i in 0 until 8) {
            val a = i * 45.0 * PI / 180.0
            val x1 = 12f + (cos(a) * 6.8).toFloat()
            val y1 = 12f + (sin(a) * 6.8).toFloat()
            val x2 = 12f + (cos(a) * 9.0).toFloat()
            val y2 = 12f + (sin(a) * 9.0).toFloat()
            moveTo(x1, y1)
            lineTo(x2, y2)
          }
        }
      }
    }.build()

  val Mic: ImageVector by lazy {
    ImageVector.Builder("Mic", 24.dp, 24.dp, 24f, 24f).apply {
      path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
      ) {
        // Capsule body
        moveTo(12f, 3.5f)
        quadTo(15.2f, 3.5f, 15.2f, 6.8f)
        lineTo(15.2f, 11.2f)
        quadTo(15.2f, 14.5f, 12f, 14.5f)
        quadTo(8.8f, 14.5f, 8.8f, 11.2f)
        lineTo(8.8f, 6.8f)
        quadTo(8.8f, 3.5f, 12f, 3.5f)
        close()
        // Outer cradle arc
        moveTo(6.2f, 11.4f)
        arcTo(5.8f, 5.8f, 0f, false, false, 17.8f, 11.4f)
        moveTo(12f, 17.2f)
        lineTo(12f, 20.5f)
        moveTo(9f, 20.5f)
        lineTo(15f, 20.5f)
      }
    }.build()
  }

  val Stop: ImageVector by lazy {
    ImageVector.Builder("Stop", 24.dp, 24.dp, 24f, 24f).apply {
      path(fill = SolidColor(Color.Black)) {
        moveTo(8f, 6.5f)
        lineTo(16f, 6.5f)
        quadTo(17.5f, 6.5f, 17.5f, 8f)
        lineTo(17.5f, 16f)
        quadTo(17.5f, 17.5f, 16f, 17.5f)
        lineTo(8f, 17.5f)
        quadTo(6.5f, 17.5f, 6.5f, 16f)
        lineTo(6.5f, 8f)
        quadTo(6.5f, 6.5f, 8f, 6.5f)
        close()
      }
    }.build()
  }
}

internal enum class AgentGlyph {
  HistoryClock,
  AuthLock,
  EcoShield,
  MemorySpark,
  AccountWallet,
  KeepAliveShield,
  ColorPalette,
  AdvancedCards,
  TokenBars,
  DisplaySun,
  SyncOrbit,
  VolumeWave,
  ChatBubble
}

private data class DualHue(val start: Color, val end: Color, val soft: Color)

private fun blueHue(d: Boolean) = if (d) DualHue(Color(0xFF2692FF), Color(0xFF54BAFF), Color(0xFF7CC8FF))
  else DualHue(Color(0xFF0076FF), Color(0xFF2EA5FF), Color(0xFF69BCFF))

private fun greenHue(d: Boolean) = if (d) DualHue(Color(0xFF22CF46), Color(0xFF54EA74), Color(0xFF7AF094))
  else DualHue(Color(0xFF08BA2C), Color(0xFF34DB58), Color(0xFF6EE688))

private fun orangeHue(d: Boolean) = if (d) DualHue(Color(0xFFFF7F2A), Color(0xFFFFA657), Color(0xFFFFBC82))
  else DualHue(Color(0xFFFF660F), Color(0xFFFF9136), Color(0xFFFFAE6B))

private fun goldHue(d: Boolean) = if (d) DualHue(Color(0xFFFFB520), Color(0xFFFFD84D), Color(0xFFFFE480))
  else DualHue(Color(0xFFFFA400), Color(0xFFFFCC24), Color(0xFFFFDC66))

private fun cyanHue(d: Boolean) = if (d) DualHue(Color(0xFF24B2FF), Color(0xFF5CD4FF), Color(0xFF8CE0FF))
  else DualHue(Color(0xFF009EFF), Color(0xFF32C5FF), Color(0xFF7CD9FF))

private fun violetHue(d: Boolean) = if (d) DualHue(Color(0xFF866BFF), Color(0xFFB29BFF), Color(0xFFCCBCFF))
  else DualHue(Color(0xFF6C4DFF), Color(0xFF9A7DFF), Color(0xFFBDA8FF))

/**
 * Borderless ColorOS 17 dual-tone jewel list indicator icons (matching COUI-Demo & ColorOS Settings).
 * Uses [drawWithCache] so [Path], [Brush], [Stroke] and ray geometry are built once per (glyph, dark, size)
 * instead of allocating on every 165Hz draw frame.
 */
@Composable
internal fun AgentGlyphIcon(
  glyph: AgentGlyph,
  dark: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp
) {
  Spacer(
    modifier
      .size(size)
      .drawWithCache {
        val u = this.size.minDimension / 24f
        val endPt = Offset(this.size.width, this.size.height)
        fun grad(h: DualHue) = Brush.linearGradient(listOf(h.start, h.end), Offset.Zero, endPt)

        when (glyph) {
          AgentGlyph.HistoryClock -> {
            val h = greenHue(dark)
            val g = grad(h)
            val soft = h.soft.copy(alpha = 0.40f)
            val center = Offset(12f * u, 12f * u)
            val hands = Path().apply {
              moveTo(12f * u, 8f * u); lineTo(12f * u, 12.2f * u); lineTo(15.2f * u, 13.9f * u)
            }
            val stroke = Stroke(2.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val white = Color.White.copy(alpha = 0.95f)
            onDrawBehind {
              drawCircle(soft, 9.6f * u, center)
              drawCircle(g, 7.5f * u, center)
              drawPath(hands, white, style = stroke)
            }
          }
          AgentGlyph.AuthLock -> {
            val h = blueHue(dark)
            val g = grad(h)
            val arcColor = h.soft.copy(alpha = 0.65f)
            val arcStroke = Stroke(2.4f * u, cap = StrokeCap.Round)
            val white = Color.White.copy(alpha = 0.92f)
            val arcTopLeft = Offset(7.2f * u, 2.8f * u)
            val arcSize = Size(9.6f * u, 9.6f * u)
            val bodyTopLeft = Offset(4f * u, 9.8f * u)
            val bodySize = Size(16f * u, 11.4f * u)
            val bodyCorner = CornerRadius(3.5f * u)
            val dotCenter = Offset(12f * u, 14.4f * u)
            val lineStart = Offset(12f * u, 15.6f * u)
            val lineEnd = Offset(12f * u, 18.2f * u)
            onDrawBehind {
              drawArc(
                color = arcColor,
                startAngle = 180f, sweepAngle = 180f, useCenter = false,
                topLeft = arcTopLeft, size = arcSize,
                style = arcStroke
              )
              drawRoundRect(g, bodyTopLeft, bodySize, bodyCorner)
              drawCircle(white, 1.6f * u, dotCenter)
              drawLine(white, lineStart, lineEnd, 1.8f * u, cap = StrokeCap.Round)
            }
          }
          AgentGlyph.EcoShield, AgentGlyph.KeepAliveShield -> {
            val h = if (glyph == AgentGlyph.EcoShield) cyanHue(dark) else greenHue(dark)
            val g = grad(h)
            val shield = Path().apply {
              moveTo(12f * u, 2.6f * u)
              lineTo(19.6f * u, 5.8f * u)
              lineTo(19.6f * u, 11.8f * u)
              cubicTo(19.6f * u, 16.6f * u, 16.2f * u, 19.8f * u, 12f * u, 21.4f * u)
              cubicTo(7.8f * u, 19.8f * u, 4.4f * u, 16.6f * u, 4.4f * u, 11.8f * u)
              lineTo(4.4f * u, 5.8f * u)
              close()
            }
            if (glyph == AgentGlyph.KeepAliveShield) {
              val ck = Path().apply {
                moveTo(8.4f * u, 12.2f * u); lineTo(11.0f * u, 14.8f * u); lineTo(15.8f * u, 9.6f * u)
              }
              val ckStroke = Stroke(2.1f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
              val white = Color.White.copy(alpha = 0.95f)
              onDrawBehind {
                drawPath(shield, g)
                drawPath(ck, white, style = ckStroke)
              }
            } else {
              val white = Color.White.copy(alpha = 0.92f)
              val dot = Offset(12f * u, 8.8f * u)
              val s = Offset(12f * u, 11.4f * u)
              val e = Offset(12f * u, 16.2f * u)
              onDrawBehind {
                drawPath(shield, g)
                drawCircle(white, 1.3f * u, dot)
                drawLine(white, s, e, 2.0f * u, cap = StrokeCap.Round)
              }
            }
          }
          AgentGlyph.MemorySpark -> {
            val h = violetHue(dark)
            val g = grad(h)
            val star = Path().apply {
              moveTo(10.8f * u, 3.4f * u)
              quadraticTo(11.4f * u, 10.6f * u, 18.6f * u, 11.2f * u)
              quadraticTo(11.4f * u, 11.8f * u, 10.8f * u, 19.0f * u)
              quadraticTo(10.2f * u, 11.8f * u, 3.0f * u, 11.2f * u)
              quadraticTo(10.2f * u, 10.6f * u, 10.8f * u, 3.4f * u)
              close()
            }
            val soft = h.soft.copy(alpha = 0.72f)
            val dot = Offset(18.6f * u, 5.8f * u)
            onDrawBehind {
              drawPath(star, g)
              drawCircle(soft, 2.3f * u, dot)
            }
          }
          AgentGlyph.AccountWallet -> {
            val h = blueHue(dark)
            val g = grad(h)
            val soft = h.soft.copy(alpha = 0.45f)
            val white = Color.White.copy(alpha = 0.90f)
            val o1 = Offset(4.4f * u, 3.8f * u); val s1 = Size(15.2f * u, 8.8f * u); val c1 = CornerRadius(3.0f * u)
            val o2 = Offset(2.6f * u, 6.8f * u); val s2 = Size(18.8f * u, 13.4f * u); val c2 = CornerRadius(4.2f * u)
            val o3 = Offset(14.8f * u, 11.4f * u); val s3 = Size(6.6f * u, 4.2f * u); val c3 = CornerRadius(2.1f * u)
            val dot = Offset(16.8f * u, 13.5f * u)
            onDrawBehind {
              drawRoundRect(soft, o1, s1, c1)
              drawRoundRect(g, o2, s2, c2)
              drawRoundRect(white, o3, s3, c3)
              drawCircle(h.start, 1.0f * u, dot)
            }
          }
          AgentGlyph.ColorPalette -> {
            val c1 = Color(0xFF0080FF)
            val c2 = Color(0xFFFF5C8A).copy(alpha = 0.90f)
            val c3 = Color(0xFF00C424).copy(alpha = 0.88f)
            val r = 4.6f * u
            val p1 = Offset(8.6f * u, 8.8f * u)
            val p2 = Offset(15.4f * u, 9.0f * u)
            val p3 = Offset(12.0f * u, 15.2f * u)
            onDrawBehind {
              drawCircle(c1, r, p1)
              drawCircle(c2, r, p2)
              drawCircle(c3, r, p3)
            }
          }
          AgentGlyph.AdvancedCards -> {
            val h = orangeHue(dark)
            val g = grad(h)
            val soft = h.soft.copy(alpha = 0.48f)
            val w1 = Color.White.copy(alpha = 0.92f)
            val w2 = Color.White.copy(alpha = 0.65f)
            val pivot = Offset(12f * u, 12f * u)
            val o1 = Offset(5.4f * u, 3.2f * u); val s1 = Size(14.2f * u, 14.4f * u); val c1 = CornerRadius(3.2f * u)
            val o2 = Offset(3.4f * u, 6.6f * u); val s2 = Size(16.2f * u, 13.8f * u); val c2 = CornerRadius(3.8f * u)
            val l1s = Offset(6.8f * u, 11.6f * u); val l1e = Offset(16.2f * u, 11.6f * u)
            val l2s = Offset(6.8f * u, 15.4f * u); val l2e = Offset(12.6f * u, 15.4f * u)
            onDrawBehind {
              rotate(-9f, pivot) { drawRoundRect(soft, o1, s1, c1) }
              drawRoundRect(g, o2, s2, c2)
              drawLine(w1, l1s, l1e, 1.9f * u, cap = StrokeCap.Round)
              drawLine(w2, l2s, l2e, 1.9f * u, cap = StrokeCap.Round)
            }
          }
          AgentGlyph.TokenBars -> {
            val h = greenHue(dark)
            val g = grad(h)
            val s1c = h.soft.copy(alpha = 0.45f)
            val s2c = h.soft.copy(alpha = 0.72f)
            val cr = CornerRadius(2.0f * u)
            val o1 = Offset(4.0f * u, 12.6f * u); val sz1 = Size(4.0f * u, 7.6f * u)
            val o2 = Offset(10.0f * u, 8.4f * u); val sz2 = Size(4.0f * u, 11.8f * u)
            val o3 = Offset(16.0f * u, 4.2f * u); val sz3 = Size(4.0f * u, 16.0f * u)
            onDrawBehind {
              drawRoundRect(s1c, o1, sz1, cr)
              drawRoundRect(s2c, o2, sz2, cr)
              drawRoundRect(g, o3, sz3, cr)
            }
          }
          AgentGlyph.DisplaySun -> {
            val h = goldHue(dark)
            val g = grad(h)
            val rayColor = h.soft.copy(alpha = 0.85f)
            val center = Offset(12f * u, 12f * u)
            val rays = Array(8) { i ->
              val a = i * 45.0 * PI / 180.0
              Offset(12f * u + (cos(a) * 7.2 * u).toFloat(), 12f * u + (sin(a) * 7.2 * u).toFloat()) to
                Offset(12f * u + (cos(a) * 9.8 * u).toFloat(), 12f * u + (sin(a) * 9.8 * u).toFloat())
            }
            onDrawBehind {
              drawCircle(g, 4.8f * u, center)
              for (r in rays) {
                drawLine(rayColor, r.first, r.second, 2.0f * u, cap = StrokeCap.Round)
              }
            }
          }
          AgentGlyph.SyncOrbit -> {
            val h = blueHue(dark)
            val g = grad(h)
            val soft = h.soft.copy(alpha = 0.65f)
            val stroke = Stroke(2.2f * u, cap = StrokeCap.Round)
            val tl = Offset(4f * u, 4f * u)
            val sz = Size(16f * u, 16f * u)
            val center = Offset(12f * u, 12f * u)
            onDrawBehind {
              drawArc(g, -150f, 140f, false, tl, sz, style = stroke)
              drawArc(soft, 30f, 140f, false, tl, sz, style = stroke)
              drawCircle(g, 2.4f * u, center)
            }
          }
          AgentGlyph.VolumeWave -> {
            val h = greenHue(dark)
            val g = grad(h)
            val sp = Path().apply {
              moveTo(3.4f * u, 9.6f * u); lineTo(7.4f * u, 9.6f * u); lineTo(12.2f * u, 5.2f * u)
              lineTo(13.2f * u, 5.6f * u); lineTo(13.2f * u, 18.4f * u); lineTo(12.2f * u, 18.8f * u)
              lineTo(7.4f * u, 14.4f * u); lineTo(3.4f * u, 14.4f * u); close()
            }
            val w1 = h.soft.copy(alpha = 0.72f)
            val w2 = h.soft.copy(alpha = 0.45f)
            val stroke = Stroke(2.0f * u, cap = StrokeCap.Round)
            val tl1 = Offset(11.2f * u, 7.8f * u); val sz1 = Size(6.4f * u, 8.4f * u)
            val tl2 = Offset(12.4f * u, 5.0f * u); val sz2 = Size(9.4f * u, 14.0f * u)
            onDrawBehind {
              drawPath(sp, g)
              drawArc(w1, -48f, 96f, false, tl1, sz1, style = stroke)
              drawArc(w2, -52f, 104f, false, tl2, sz2, style = stroke)
            }
          }
          AgentGlyph.ChatBubble -> {
            val h = greenHue(dark)
            val g = grad(h)
            val soft = h.soft.copy(alpha = 0.50f)
            val white = Color.White.copy(alpha = 0.92f)
            val o1 = Offset(7.4f * u, 3.6f * u); val s1 = Size(13.8f * u, 11.0f * u); val c1 = CornerRadius(5.2f * u)
            val o2 = Offset(2.8f * u, 7.6f * u); val s2 = Size(15.6f * u, 11.6f * u); val c2 = CornerRadius(5.4f * u)
            val d1 = Offset(7.8f * u, 13.4f * u)
            val d2 = Offset(11.4f * u, 13.4f * u)
            val d3 = Offset(15.0f * u, 13.4f * u)
            onDrawBehind {
              drawRoundRect(soft, o1, s1, c1)
              drawRoundRect(g, o2, s2, c2)
              drawCircle(white, 1.2f * u, d1)
              drawCircle(white, 1.2f * u, d2)
              drawCircle(white, 1.2f * u, d3)
            }
          }
        }
      }
  )
}
