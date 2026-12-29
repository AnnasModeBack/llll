package com.whatsappisland.v24.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun IconBriefcase(tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.52f), CornerRadius(w * 0.10f), style = Stroke(sw))
        drawRoundRect(tint, Offset(w * 0.34f, h * 0.15f), Size(w * 0.32f, h * 0.16f), CornerRadius(w * 0.06f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.14f, h * 0.52f), Offset(w * 0.86f, h * 0.52f), strokeWidth = sw * 0.85f)
    }
}

@Composable
fun IconLock(tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.40f), CornerRadius(w * 0.09f), style = Stroke(sw))
        drawArc(tint, 180f, 180f, false, Offset(w * 0.30f, h * 0.16f), Size(w * 0.40f, h * 0.40f), style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@Composable
fun IconShield(tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        val p = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.26f)
            lineTo(w * 0.82f, h * 0.52f)
            cubicTo(w * 0.82f, h * 0.72f, w * 0.66f, h * 0.84f, w * 0.5f, h * 0.90f)
            cubicTo(w * 0.34f, h * 0.84f, w * 0.18f, h * 0.72f, w * 0.18f, h * 0.52f)
            lineTo(w * 0.18f, h * 0.26f)
            close()
        }
        drawPath(p, tint, style = Stroke(sw, join = StrokeJoin.Round))
    }
}

@Composable
fun IconInstall(tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.09f
        drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.68f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.50f), Offset(w * 0.5f, h * 0.68f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.68f, h * 0.50f), Offset(w * 0.5f, h * 0.68f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.22f, h * 0.82f), Offset(w * 0.78f, h * 0.82f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconRefresh(tint: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.09f
        drawArc(tint, -40f, 270f, false, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@Composable
fun IconTrash(tint: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        drawLine(tint, Offset(w * 0.20f, h * 0.26f), Offset(w * 0.80f, h * 0.26f), sw, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.26f, h * 0.28f), Size(w * 0.48f, h * 0.54f), CornerRadius(w * 0.07f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.40f, h * 0.16f), Offset(w * 0.60f, h * 0.16f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconTheme(isDark: Boolean, tint: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.09f
        if (isDark) {
            drawCircle(tint, radius = w * 0.22f, style = Stroke(sw))
            drawLine(tint, Offset(w * 0.5f, h * 0.10f), Offset(w * 0.5f, h * 0.18f), sw, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.5f, h * 0.82f), Offset(w * 0.5f, h * 0.90f), sw, StrokeCap.Round)
        } else {
            drawArc(tint, 40f, 260f, false, Offset(w * 0.22f, h * 0.22f), Size(w * 0.56f, h * 0.56f), style = Stroke(sw, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun IconChat(tint: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.48f), CornerRadius(w * 0.14f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.30f, h * 0.68f), Offset(w * 0.22f, h * 0.84f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.46f, h * 0.68f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconHome(tint: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        val roof = Path().apply {
            moveTo(w * 0.16f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.48f)
        }
        drawPath(roof, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawRoundRect(tint, Offset(w * 0.26f, h * 0.46f), Size(w * 0.48f, h * 0.36f), CornerRadius(w * 0.06f), style = Stroke(sw))
    }
}

@Composable
fun IconSettings(tint: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val sw = w * 0.085f
        drawCircle(tint, radius = w * 0.16f, style = Stroke(sw))
        drawCircle(tint, radius = w * 0.34f, style = Stroke(sw))
    }
}
