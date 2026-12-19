package io.github.anshuly315.gunjan.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val SimpIcons.FiberManualRecord: ImageVector
  get() {
    if (_FiberManualRecord != null) {
      return _FiberManualRecord!!
    }
    _FiberManualRecord =
      ImageVector.Builder(
          name = "FiberManualRecord",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(7.04f, 16.96f)
            quadTo(5f, 14.93f, 5f, 12f)
            quadTo(5f, 9.07f, 7.04f, 7.04f)
            reflectiveQuadTo(12f, 5f)
            reflectiveQuadToRelative(4.96f, 2.04f)
            reflectiveQuadTo(19f, 12f)
            reflectiveQuadToRelative(-2.04f, 4.96f)
            reflectiveQuadTo(12f, 19f)
            quadTo(9.08f, 19f, 7.04f, 16.96f)
            close()
          }
        }
        .buildSimpIcon()
    return _FiberManualRecord!!
  }

private var _FiberManualRecord: ImageVector? = null
