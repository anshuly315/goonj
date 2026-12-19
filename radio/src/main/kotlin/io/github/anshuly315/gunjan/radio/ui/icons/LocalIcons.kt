package io.github.anshuly315.gunjan.radio.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded (opsz 24, wght 400, FILL 1, GRAD 0, ROND 50; FavoriteBorder, AlbumOutline and ArtistOutline are FILL 0), from
 * Google's generator, for the Local tab. The radio module cannot see composeApp's SimpIcons.
 */
internal object LocalIcons

@Suppress("CheckReturnValue")
internal val LocalIcons.Album: ImageVector
  get() {
    if (_Album != null) {
      return _Album!!
    }
    _Album =
      ImageVector.Builder(
          name = "Album",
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
            moveTo(12f, 16.5f)
            quadToRelative(1.88f, 0f, 3.19f, -1.31f)
            reflectiveQuadTo(16.5f, 12f)
            reflectiveQuadTo(15.19f, 8.81f)
            reflectiveQuadTo(12f, 7.5f)
            reflectiveQuadTo(8.81f, 8.81f)
            reflectiveQuadTo(7.5f, 12f)
            reflectiveQuadToRelative(1.31f, 3.19f)
            reflectiveQuadTo(12f, 16.5f)
            close()
            moveTo(11.29f, 12.71f)
            quadTo(11f, 12.43f, 11f, 12f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(12f, 11f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 12f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(12f, 13f)
            reflectiveQuadTo(11.29f, 12.71f)
            close()
            moveTo(12f, 22f)
            quadTo(9.93f, 22f, 8.1f, 21.21f)
            quadTo(6.28f, 20.43f, 4.93f, 19.08f)
            quadTo(3.58f, 17.73f, 2.79f, 15.9f)
            reflectiveQuadTo(2f, 12f)
            quadTo(2f, 9.92f, 2.79f, 8.1f)
            quadTo(3.58f, 6.27f, 4.93f, 4.93f)
            quadTo(6.28f, 3.57f, 8.1f, 2.79f)
            quadTo(9.93f, 2f, 12f, 2f)
            reflectiveQuadToRelative(3.9f, 0.79f)
            reflectiveQuadToRelative(3.17f, 2.14f)
            quadToRelative(1.35f, 1.35f, 2.14f, 3.17f)
            quadTo(22f, 9.92f, 22f, 12f)
            reflectiveQuadToRelative(-0.79f, 3.9f)
            reflectiveQuadToRelative(-2.14f, 3.17f)
            quadToRelative(-1.35f, 1.35f, -3.17f, 2.14f)
            reflectiveQuadTo(12f, 22f)
            close()
          }
        }
        .build()
    return _Album!!
  }

private var _Album: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.ArrowBack: ImageVector
  get() {
    if (_ArrowBack != null) {
      return _ArrowBack!!
    }
    _ArrowBack =
      ImageVector.Builder(
          name = "ArrowBack",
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
            moveTo(7.83f, 13f)
            lineToRelative(4.9f, 4.9f)
            quadToRelative(0.3f, 0.3f, 0.29f, 0.7f)
            reflectiveQuadTo(12.7f, 19.3f)
            quadTo(12.4f, 19.58f, 12f, 19.59f)
            reflectiveQuadTo(11.3f, 19.3f)
            lineTo(4.7f, 12.7f)
            quadTo(4.55f, 12.55f, 4.49f, 12.38f)
            reflectiveQuadTo(4.43f, 12f)
            reflectiveQuadTo(4.49f, 11.63f)
            reflectiveQuadTo(4.7f, 11.3f)
            lineTo(11.3f, 4.7f)
            quadTo(11.58f, 4.42f, 11.99f, 4.42f)
            reflectiveQuadTo(12.7f, 4.7f)
            quadTo(13f, 5f, 13f, 5.41f)
            reflectiveQuadTo(12.7f, 6.13f)
            lineTo(7.83f, 11f)
            horizontalLineTo(19f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(20f, 12f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(19f, 13f)
            horizontalLineTo(7.83f)
            close()
          }
        }
        .build()
    return _ArrowBack!!
  }

private var _ArrowBack: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Check: ImageVector
  get() {
    if (_Check != null) {
      return _Check!!
    }
    _Check =
      ImageVector.Builder(
          name = "Check",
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
            moveTo(9.55f, 15.15f)
            lineTo(18.03f, 6.68f)
            quadToRelative(0.3f, -0.3f, 0.7f, -0.3f)
            reflectiveQuadToRelative(0.7f, 0.3f)
            quadToRelative(0.3f, 0.3f, 0.3f, 0.71f)
            reflectiveQuadTo(19.43f, 8.1f)
            lineToRelative(-9.18f, 9.2f)
            quadToRelative(-0.3f, 0.3f, -0.7f, 0.3f)
            reflectiveQuadTo(8.85f, 17.3f)
            lineTo(4.55f, 13f)
            quadTo(4.25f, 12.7f, 4.26f, 12.29f)
            reflectiveQuadTo(4.58f, 11.58f)
            reflectiveQuadToRelative(0.71f, -0.3f)
            reflectiveQuadTo(6f, 11.58f)
            lineToRelative(3.55f, 3.58f)
            close()
          }
        }
        .build()
    return _Check!!
  }

private var _Check: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Delete: ImageVector
  get() {
    if (_Delete != null) {
      return _Delete!!
    }
    _Delete =
      ImageVector.Builder(
          name = "Delete",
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
            moveTo(7f, 21f)
            quadTo(6.18f, 21f, 5.59f, 20.41f)
            reflectiveQuadTo(5f, 19f)
            verticalLineTo(6f)
            quadTo(4.58f, 6f, 4.29f, 5.71f)
            quadTo(4f, 5.43f, 4f, 5f)
            reflectiveQuadTo(4.29f, 4.29f)
            reflectiveQuadTo(5f, 4f)
            horizontalLineTo(9f)
            quadTo(9f, 3.57f, 9.29f, 3.29f)
            quadTo(9.58f, 3f, 10f, 3f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(15f, 4f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(20f, 5f)
            reflectiveQuadTo(19.71f, 5.71f)
            reflectiveQuadTo(19f, 6f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(17f, 21f)
            horizontalLineTo(7f)
            close()
            moveToRelative(3.71f, -4.29f)
            quadTo(11f, 16.43f, 11f, 16f)
            verticalLineTo(9f)
            quadTo(11f, 8.57f, 10.71f, 8.29f)
            reflectiveQuadTo(10f, 8f)
            quadTo(9.58f, 8f, 9.29f, 8.29f)
            reflectiveQuadTo(9f, 9f)
            verticalLineToRelative(7f)
            quadToRelative(0f, 0.43f, 0.29f, 0.71f)
            quadTo(9.58f, 17f, 10f, 17f)
            reflectiveQuadToRelative(0.71f, -0.29f)
            close()
            moveToRelative(4f, 0f)
            quadTo(15f, 16.43f, 15f, 16f)
            verticalLineTo(9f)
            quadTo(15f, 8.57f, 14.71f, 8.29f)
            reflectiveQuadTo(14f, 8f)
            reflectiveQuadTo(13.29f, 8.29f)
            reflectiveQuadTo(13f, 9f)
            verticalLineToRelative(7f)
            quadToRelative(0f, 0.43f, 0.29f, 0.71f)
            reflectiveQuadTo(14f, 17f)
            reflectiveQuadToRelative(0.71f, -0.29f)
            close()
          }
        }
        .build()
    return _Delete!!
  }

private var _Delete: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Favorite: ImageVector
  get() {
    if (_Favorite != null) {
      return _Favorite!!
    }
    _Favorite =
      ImageVector.Builder(
          name = "Favorite",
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
            moveTo(11.29f, 20.2f)
            quadTo(10.93f, 20.08f, 10.65f, 19.8f)
            lineTo(8.93f, 18.23f)
            quadTo(6.28f, 15.8f, 4.14f, 13.41f)
            quadTo(2f, 11.02f, 2f, 8.15f)
            quadTo(2f, 5.8f, 3.58f, 4.22f)
            reflectiveQuadTo(7.5f, 2.65f)
            quadToRelative(1.33f, 0f, 2.5f, 0.56f)
            reflectiveQuadToRelative(2f, 1.54f)
            quadTo(12.83f, 3.77f, 14f, 3.21f)
            reflectiveQuadTo(16.5f, 2.65f)
            quadToRelative(2.35f, 0f, 3.93f, 1.57f)
            reflectiveQuadTo(22f, 8.15f)
            quadToRelative(0f, 2.88f, -2.13f, 5.28f)
            reflectiveQuadToRelative(-4.82f, 4.83f)
            lineToRelative(-1.7f, 1.55f)
            quadToRelative(-0.28f, 0.27f, -0.64f, 0.4f)
            reflectiveQuadTo(12f, 20.33f)
            reflectiveQuadTo(11.29f, 20.2f)
            close()
          }
        }
        .build()
    return _Favorite!!
  }

private var _Favorite: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.FavoriteBorder: ImageVector
  get() {
    if (_FavoriteBorder != null) {
      return _FavoriteBorder!!
    }
    _FavoriteBorder =
      ImageVector.Builder(
          name = "FavoriteBorder",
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
            moveTo(11.29f, 20.2f)
            quadTo(10.93f, 20.08f, 10.65f, 19.8f)
            lineTo(8.93f, 18.23f)
            quadTo(6.28f, 15.8f, 4.14f, 13.41f)
            quadTo(2f, 11.02f, 2f, 8.15f)
            quadTo(2f, 5.8f, 3.58f, 4.22f)
            reflectiveQuadTo(7.5f, 2.65f)
            quadToRelative(1.33f, 0f, 2.5f, 0.56f)
            reflectiveQuadToRelative(2f, 1.54f)
            quadTo(12.83f, 3.77f, 14f, 3.21f)
            reflectiveQuadTo(16.5f, 2.65f)
            quadToRelative(2.35f, 0f, 3.93f, 1.57f)
            reflectiveQuadTo(22f, 8.15f)
            quadToRelative(0f, 2.88f, -2.13f, 5.28f)
            reflectiveQuadToRelative(-4.82f, 4.83f)
            lineToRelative(-1.7f, 1.55f)
            quadToRelative(-0.28f, 0.27f, -0.64f, 0.4f)
            reflectiveQuadTo(12f, 20.33f)
            reflectiveQuadTo(11.29f, 20.2f)
            close()
            moveTo(11.05f, 6.75f)
            quadTo(10.33f, 5.72f, 9.5f, 5.19f)
            quadTo(8.68f, 4.65f, 7.5f, 4.65f)
            quadTo(6f, 4.65f, 5f, 5.65f)
            reflectiveQuadTo(4f, 8.15f)
            quadToRelative(0f, 1.3f, 0.93f, 2.76f)
            reflectiveQuadToRelative(2.21f, 2.84f)
            reflectiveQuadToRelative(2.65f, 2.57f)
            reflectiveQuadTo(12f, 18.3f)
            quadToRelative(0.85f, -0.78f, 2.21f, -1.98f)
            reflectiveQuadToRelative(2.65f, -2.57f)
            reflectiveQuadToRelative(2.21f, -2.84f)
            reflectiveQuadTo(20f, 8.15f)
            quadToRelative(0f, -1.5f, -1f, -2.5f)
            reflectiveQuadToRelative(-2.5f, -1f)
            quadToRelative(-1.17f, 0f, -2f, 0.54f)
            quadTo(13.68f, 5.72f, 12.95f, 6.75f)
            quadTo(12.78f, 7f, 12.53f, 7.13f)
            reflectiveQuadTo(12f, 7.25f)
            reflectiveQuadTo(11.48f, 7.13f)
            reflectiveQuadTo(11.05f, 6.75f)
            close()
            moveTo(12f, 11.48f)
            close()
          }
        }
        .build()
    return _FavoriteBorder!!
  }

private var _FavoriteBorder: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Folder: ImageVector
  get() {
    if (_Folder != null) {
      return _Folder!!
    }
    _Folder =
      ImageVector.Builder(
          name = "Folder",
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
            moveTo(4f, 20f)
            quadTo(3.18f, 20f, 2.59f, 19.41f)
            reflectiveQuadTo(2f, 18f)
            verticalLineTo(6f)
            quadTo(2f, 5.18f, 2.59f, 4.59f)
            reflectiveQuadTo(4f, 4f)
            horizontalLineTo(9.18f)
            quadToRelative(0.4f, 0f, 0.76f, 0.15f)
            reflectiveQuadToRelative(0.64f, 0.43f)
            lineTo(12f, 6f)
            horizontalLineToRelative(8f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(22f, 7.18f, 22f, 8f)
            verticalLineTo(18f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(20f, 20f)
            horizontalLineTo(4f)
            close()
          }
        }
        .build()
    return _Folder!!
  }

private var _Folder: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Image: ImageVector
  get() {
    if (_Image != null) {
      return _Image!!
    }
    _Image =
      ImageVector.Builder(
          name = "Image",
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
            moveTo(5f, 21f)
            quadTo(4.18f, 21f, 3.59f, 20.41f)
            reflectiveQuadTo(3f, 19f)
            verticalLineTo(5f)
            quadTo(3f, 4.17f, 3.59f, 3.59f)
            reflectiveQuadTo(5f, 3f)
            horizontalLineTo(19f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(21f, 5f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 21f)
            horizontalLineTo(5f)
            close()
            moveTo(7f, 17f)
            horizontalLineTo(17f)
            quadToRelative(0.3f, 0f, 0.45f, -0.27f)
            reflectiveQuadTo(17.4f, 16.2f)
            lineTo(14.65f, 12.52f)
            quadToRelative(-0.15f, -0.2f, -0.4f, -0.2f)
            reflectiveQuadToRelative(-0.4f, 0.2f)
            lineTo(11.25f, 16f)
            lineTo(9.4f, 13.52f)
            quadTo(9.25f, 13.33f, 9f, 13.33f)
            reflectiveQuadToRelative(-0.4f, 0.2f)
            lineToRelative(-2f, 2.68f)
            quadTo(6.4f, 16.45f, 6.55f, 16.73f)
            reflectiveQuadTo(7f, 17f)
            close()
          }
        }
        .build()
    return _Image!!
  }

private var _Image: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Info: ImageVector
  get() {
    if (_Info != null) {
      return _Info!!
    }
    _Info =
      ImageVector.Builder(
          name = "Info",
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
            moveTo(12.71f, 16.71f)
            quadTo(13f, 16.43f, 13f, 16f)
            verticalLineTo(12f)
            quadToRelative(0f, -0.43f, -0.29f, -0.71f)
            reflectiveQuadTo(12f, 11f)
            reflectiveQuadToRelative(-0.71f, 0.29f)
            reflectiveQuadTo(11f, 12f)
            verticalLineToRelative(4f)
            quadToRelative(0f, 0.43f, 0.29f, 0.71f)
            reflectiveQuadTo(12f, 17f)
            reflectiveQuadToRelative(0.71f, -0.29f)
            close()
            moveToRelative(0f, -8f)
            quadTo(13f, 8.42f, 13f, 8f)
            quadTo(13f, 7.57f, 12.71f, 7.29f)
            reflectiveQuadTo(12f, 7f)
            reflectiveQuadTo(11.29f, 7.29f)
            reflectiveQuadTo(11f, 8f)
            quadToRelative(0f, 0.42f, 0.29f, 0.71f)
            reflectiveQuadTo(12f, 9f)
            reflectiveQuadTo(12.71f, 8.71f)
            close()
            moveTo(12f, 22f)
            quadTo(9.93f, 22f, 8.1f, 21.21f)
            quadTo(6.28f, 20.43f, 4.93f, 19.08f)
            quadTo(3.58f, 17.73f, 2.79f, 15.9f)
            reflectiveQuadTo(2f, 12f)
            quadTo(2f, 9.92f, 2.79f, 8.1f)
            quadTo(3.58f, 6.27f, 4.93f, 4.93f)
            quadTo(6.28f, 3.57f, 8.1f, 2.79f)
            quadTo(9.93f, 2f, 12f, 2f)
            reflectiveQuadToRelative(3.9f, 0.79f)
            reflectiveQuadToRelative(3.17f, 2.14f)
            quadToRelative(1.35f, 1.35f, 2.14f, 3.17f)
            quadTo(22f, 9.92f, 22f, 12f)
            reflectiveQuadToRelative(-0.79f, 3.9f)
            reflectiveQuadToRelative(-2.14f, 3.17f)
            quadToRelative(-1.35f, 1.35f, -3.17f, 2.14f)
            reflectiveQuadTo(12f, 22f)
            close()
          }
        }
        .build()
    return _Info!!
  }

private var _Info: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.MoreHoriz: ImageVector
  get() {
    if (_MoreHoriz != null) {
      return _MoreHoriz!!
    }
    _MoreHoriz =
      ImageVector.Builder(
          name = "MoreHoriz",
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
            moveTo(6f, 14f)
            quadTo(5.18f, 14f, 4.59f, 13.41f)
            reflectiveQuadTo(4f, 12f)
            reflectiveQuadTo(4.59f, 10.59f)
            reflectiveQuadTo(6f, 10f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(8f, 11.18f, 8f, 12f)
            reflectiveQuadTo(7.41f, 13.41f)
            reflectiveQuadTo(6f, 14f)
            close()
            moveToRelative(6f, 0f)
            quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
            reflectiveQuadTo(10f, 12f)
            reflectiveQuadToRelative(0.59f, -1.41f)
            reflectiveQuadTo(12f, 10f)
            reflectiveQuadToRelative(1.41f, 0.59f)
            quadTo(14f, 11.18f, 14f, 12f)
            reflectiveQuadToRelative(-0.59f, 1.41f)
            reflectiveQuadTo(12f, 14f)
            close()
            moveToRelative(6f, 0f)
            quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
            reflectiveQuadTo(16f, 12f)
            reflectiveQuadToRelative(0.59f, -1.41f)
            reflectiveQuadTo(18f, 10f)
            reflectiveQuadToRelative(1.41f, 0.59f)
            quadTo(20f, 11.18f, 20f, 12f)
            reflectiveQuadToRelative(-0.59f, 1.41f)
            reflectiveQuadTo(18f, 14f)
            close()
          }
        }
        .build()
    return _MoreHoriz!!
  }

private var _MoreHoriz: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Person: ImageVector
  get() {
    if (_Person != null) {
      return _Person!!
    }
    _Person =
      ImageVector.Builder(
          name = "Person",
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
            moveTo(9.18f, 10.83f)
            quadTo(8f, 9.65f, 8f, 8f)
            reflectiveQuadTo(9.18f, 5.18f)
            reflectiveQuadTo(12f, 4f)
            reflectiveQuadToRelative(2.83f, 1.18f)
            reflectiveQuadTo(16f, 8f)
            reflectiveQuadToRelative(-1.17f, 2.82f)
            reflectiveQuadTo(12f, 12f)
            reflectiveQuadTo(9.18f, 10.83f)
            close()
            moveTo(4f, 18f)
            verticalLineTo(17.2f)
            quadTo(4f, 16.35f, 4.44f, 15.64f)
            quadTo(4.88f, 14.93f, 5.6f, 14.55f)
            quadTo(7.15f, 13.77f, 8.75f, 13.39f)
            reflectiveQuadTo(12f, 13f)
            reflectiveQuadToRelative(3.25f, 0.39f)
            reflectiveQuadToRelative(3.15f, 1.16f)
            quadToRelative(0.72f, 0.38f, 1.16f, 1.09f)
            reflectiveQuadTo(20f, 17.2f)
            verticalLineTo(18f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 20f)
            horizontalLineTo(6f)
            quadTo(5.18f, 20f, 4.59f, 19.41f)
            reflectiveQuadTo(4f, 18f)
            close()
          }
        }
        .build()
    return _Person!!
  }

private var _Person: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.PlayArrow: ImageVector
  get() {
    if (_PlayArrow != null) {
      return _PlayArrow!!
    }
    _PlayArrow =
      ImageVector.Builder(
          name = "PlayArrow",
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
            moveTo(8f, 17.18f)
            verticalLineTo(6.82f)
            quadTo(8f, 6.4f, 8.3f, 6.11f)
            quadTo(8.6f, 5.82f, 9f, 5.82f)
            quadToRelative(0.13f, 0f, 0.26f, 0.04f)
            reflectiveQuadTo(9.53f, 5.97f)
            lineToRelative(8.15f, 5.18f)
            quadToRelative(0.23f, 0.15f, 0.34f, 0.38f)
            quadToRelative(0.11f, 0.23f, 0.11f, 0.48f)
            reflectiveQuadToRelative(-0.11f, 0.47f)
            reflectiveQuadToRelative(-0.34f, 0.38f)
            lineTo(9.53f, 18.02f)
            quadTo(9.4f, 18.1f, 9.26f, 18.14f)
            quadTo(9.13f, 18.18f, 9f, 18.18f)
            quadToRelative(-0.4f, 0f, -0.7f, -0.29f)
            reflectiveQuadTo(8f, 17.18f)
            close()
          }
        }
        .build()
    return _PlayArrow!!
  }

private var _PlayArrow: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.PlaylistAdd: ImageVector
  get() {
    if (_PlaylistAdd != null) {
      return _PlaylistAdd!!
    }
    _PlaylistAdd =
      ImageVector.Builder(
          name = "PlaylistAdd",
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
            moveTo(4f, 16f)
            quadTo(3.58f, 16f, 3.29f, 15.71f)
            reflectiveQuadTo(3f, 15f)
            reflectiveQuadTo(3.29f, 14.29f)
            reflectiveQuadTo(4f, 14f)
            horizontalLineTo(9f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(10f, 15f)
            reflectiveQuadTo(9.71f, 15.71f)
            reflectiveQuadTo(9f, 16f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 12f)
            quadTo(3.58f, 12f, 3.29f, 11.71f)
            quadTo(3f, 11.43f, 3f, 11f)
            reflectiveQuadTo(3.29f, 10.29f)
            reflectiveQuadTo(4f, 10f)
            horizontalLineToRelative(9f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(14f, 11f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(13f, 12f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 8f)
            quadTo(3.58f, 8f, 3.29f, 7.71f)
            quadTo(3f, 7.43f, 3f, 7f)
            reflectiveQuadTo(3.29f, 6.29f)
            reflectiveQuadTo(4f, 6f)
            horizontalLineToRelative(9f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(14f, 7f)
            reflectiveQuadTo(13.71f, 7.71f)
            reflectiveQuadTo(13f, 8f)
            horizontalLineTo(4f)
            close()
            moveTo(16.29f, 19.71f)
            quadTo(16f, 19.43f, 16f, 19f)
            verticalLineTo(16f)
            horizontalLineTo(13f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            reflectiveQuadTo(12f, 15f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(13f, 14f)
            horizontalLineToRelative(3f)
            verticalLineTo(11f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(17f, 10f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(18f, 11f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(3f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(22f, 15f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(21f, 16f)
            horizontalLineTo(18f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(17f, 20f)
            reflectiveQuadTo(16.29f, 19.71f)
            close()
          }
        }
        .build()
    return _PlaylistAdd!!
  }

private var _PlaylistAdd: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.PlaylistPlay: ImageVector
  get() {
    if (_PlaylistPlay != null) {
      return _PlaylistPlay!!
    }
    _PlaylistPlay =
      ImageVector.Builder(
          name = "PlaylistPlay",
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
            moveTo(4f, 16f)
            quadTo(3.58f, 16f, 3.29f, 15.71f)
            reflectiveQuadTo(3f, 15f)
            reflectiveQuadTo(3.29f, 14.29f)
            reflectiveQuadTo(4f, 14f)
            horizontalLineToRelative(6f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(11f, 15f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(10f, 16f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 12f)
            quadTo(3.58f, 12f, 3.29f, 11.71f)
            quadTo(3f, 11.43f, 3f, 11f)
            reflectiveQuadTo(3.29f, 10.29f)
            reflectiveQuadTo(4f, 10f)
            horizontalLineTo(14f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(15f, 11f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(14f, 12f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 8f)
            quadTo(3.58f, 8f, 3.29f, 7.71f)
            quadTo(3f, 7.43f, 3f, 7f)
            reflectiveQuadTo(3.29f, 6.29f)
            reflectiveQuadTo(4f, 6f)
            horizontalLineTo(14f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(15f, 7f)
            reflectiveQuadTo(14.71f, 7.71f)
            reflectiveQuadTo(14f, 8f)
            horizontalLineTo(4f)
            close()
            moveTo(16.78f, 20.48f)
            quadToRelative(-0.13f, 0.07f, -0.25f, 0.07f)
            reflectiveQuadTo(16.28f, 20.5f)
            reflectiveQuadToRelative(-0.2f, -0.16f)
            quadTo(16f, 20.23f, 16f, 20.08f)
            verticalLineTo(13.93f)
            quadToRelative(0f, -0.15f, 0.07f, -0.26f)
            reflectiveQuadToRelative(0.2f, -0.16f)
            reflectiveQuadToRelative(0.25f, -0.05f)
            reflectiveQuadToRelative(0.25f, 0.07f)
            lineToRelative(4.6f, 3.05f)
            quadToRelative(0.13f, 0.07f, 0.18f, 0.19f)
            reflectiveQuadTo(21.6f, 17f)
            reflectiveQuadToRelative(-0.05f, 0.24f)
            reflectiveQuadToRelative(-0.18f, 0.19f)
            lineToRelative(-4.6f, 3.05f)
            close()
          }
        }
        .build()
    return _PlaylistPlay!!
  }

private var _PlaylistPlay: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.QueueMusic: ImageVector
  get() {
    if (_QueueMusic != null) {
      return _QueueMusic!!
    }
    _QueueMusic =
      ImageVector.Builder(
          name = "QueueMusic",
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
            moveTo(16f, 20f)
            quadToRelative(-1.25f, 0f, -2.13f, -0.88f)
            reflectiveQuadTo(13f, 17f)
            reflectiveQuadToRelative(0.88f, -2.13f)
            reflectiveQuadTo(16f, 14f)
            quadToRelative(0.28f, 0f, 0.53f, 0.04f)
            reflectiveQuadTo(17f, 14.2f)
            verticalLineTo(7f)
            quadTo(17f, 6.57f, 17.29f, 6.29f)
            reflectiveQuadTo(18f, 6f)
            horizontalLineToRelative(3f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(22f, 7f)
            reflectiveQuadTo(21.71f, 7.71f)
            reflectiveQuadTo(21f, 8f)
            horizontalLineTo(19f)
            verticalLineToRelative(9f)
            quadToRelative(0f, 1.25f, -0.88f, 2.13f)
            reflectiveQuadTo(16f, 20f)
            close()
            moveTo(4f, 16f)
            quadTo(3.58f, 16f, 3.29f, 15.71f)
            reflectiveQuadTo(3f, 15f)
            reflectiveQuadTo(3.29f, 14.29f)
            reflectiveQuadTo(4f, 14f)
            horizontalLineToRelative(6f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(11f, 15f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(10f, 16f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 12f)
            quadTo(3.58f, 12f, 3.29f, 11.71f)
            quadTo(3f, 11.43f, 3f, 11f)
            reflectiveQuadTo(3.29f, 10.29f)
            reflectiveQuadTo(4f, 10f)
            horizontalLineTo(14f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(15f, 11f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(14f, 12f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 8f)
            quadTo(3.58f, 8f, 3.29f, 7.71f)
            quadTo(3f, 7.43f, 3f, 7f)
            reflectiveQuadTo(3.29f, 6.29f)
            reflectiveQuadTo(4f, 6f)
            horizontalLineTo(14f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(15f, 7f)
            reflectiveQuadTo(14.71f, 7.71f)
            reflectiveQuadTo(14f, 8f)
            horizontalLineTo(4f)
            close()
          }
        }
        .build()
    return _QueueMusic!!
  }

private var _QueueMusic: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Refresh: ImageVector
  get() {
    if (_Refresh != null) {
      return _Refresh!!
    }
    _Refresh =
      ImageVector.Builder(
          name = "Refresh",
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
            moveTo(12f, 20f)
            quadTo(8.65f, 20f, 6.33f, 17.68f)
            reflectiveQuadTo(4f, 12f)
            reflectiveQuadTo(6.33f, 6.32f)
            reflectiveQuadTo(12f, 4f)
            quadToRelative(1.73f, 0f, 3.3f, 0.71f)
            quadTo(16.88f, 5.43f, 18f, 6.75f)
            verticalLineTo(5f)
            quadTo(18f, 4.57f, 18.29f, 4.29f)
            reflectiveQuadTo(19f, 4f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(20f, 5f)
            verticalLineToRelative(5f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(19f, 11f)
            horizontalLineTo(14f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(13f, 10.43f, 13f, 10f)
            quadTo(13f, 9.57f, 13.29f, 9.29f)
            reflectiveQuadTo(14f, 9f)
            horizontalLineToRelative(3.2f)
            quadTo(16.4f, 7.6f, 15.01f, 6.8f)
            reflectiveQuadTo(12f, 6f)
            quadTo(9.5f, 6f, 7.75f, 7.75f)
            reflectiveQuadTo(6f, 12f)
            reflectiveQuadToRelative(1.75f, 4.25f)
            reflectiveQuadTo(12f, 18f)
            quadToRelative(1.7f, 0f, 3.11f, -0.86f)
            quadToRelative(1.41f, -0.86f, 2.19f, -2.31f)
            quadToRelative(0.2f, -0.35f, 0.56f, -0.49f)
            reflectiveQuadTo(18.6f, 14.33f)
            quadToRelative(0.4f, 0.13f, 0.57f, 0.53f)
            reflectiveQuadTo(19.15f, 15.6f)
            quadToRelative(-1.03f, 2f, -2.93f, 3.2f)
            reflectiveQuadTo(12f, 20f)
            close()
          }
        }
        .build()
    return _Refresh!!
  }

private var _Refresh: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Repeat: ImageVector
  get() {
    if (_Repeat != null) {
      return _Repeat!!
    }
    _Repeat =
      ImageVector.Builder(
          name = "Repeat",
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
            moveTo(6.85f, 19f)
            lineTo(7.7f, 19.85f)
            quadToRelative(0.3f, 0.3f, 0.29f, 0.7f)
            reflectiveQuadTo(7.7f, 21.25f)
            quadToRelative(-0.3f, 0.3f, -0.71f, 0.31f)
            reflectiveQuadTo(6.28f, 21.28f)
            lineTo(3.7f, 18.7f)
            quadTo(3.55f, 18.55f, 3.49f, 18.38f)
            reflectiveQuadTo(3.43f, 18f)
            reflectiveQuadTo(3.49f, 17.63f)
            reflectiveQuadTo(3.7f, 17.3f)
            lineTo(6.28f, 14.73f)
            quadToRelative(0.3f, -0.3f, 0.71f, -0.29f)
            reflectiveQuadTo(7.7f, 14.75f)
            quadToRelative(0.28f, 0.3f, 0.29f, 0.7f)
            reflectiveQuadTo(7.7f, 16.15f)
            lineTo(6.85f, 17f)
            horizontalLineTo(17f)
            verticalLineTo(14f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(18f, 13f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(19f, 14f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(17f, 19f)
            horizontalLineTo(6.85f)
            close()
            moveTo(17.15f, 7f)
            horizontalLineTo(7f)
            verticalLineToRelative(3f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(6f, 11f)
            quadTo(5.58f, 11f, 5.29f, 10.71f)
            quadTo(5f, 10.43f, 5f, 10f)
            verticalLineTo(7f)
            quadTo(5f, 6.18f, 5.59f, 5.59f)
            reflectiveQuadTo(7f, 5f)
            horizontalLineTo(17.15f)
            lineTo(16.3f, 4.15f)
            quadTo(16f, 3.85f, 16.01f, 3.45f)
            quadToRelative(0.01f, -0.4f, 0.29f, -0.7f)
            quadToRelative(0.3f, -0.3f, 0.71f, -0.31f)
            quadToRelative(0.41f, -0.01f, 0.71f, 0.29f)
            lineTo(20.3f, 5.3f)
            quadToRelative(0.15f, 0.15f, 0.21f, 0.32f)
            reflectiveQuadTo(20.58f, 6f)
            reflectiveQuadTo(20.51f, 6.38f)
            reflectiveQuadTo(20.3f, 6.7f)
            lineTo(17.73f, 9.27f)
            quadToRelative(-0.3f, 0.3f, -0.71f, 0.29f)
            reflectiveQuadTo(16.3f, 9.25f)
            quadTo(16.03f, 8.95f, 16.01f, 8.55f)
            reflectiveQuadTo(16.3f, 7.85f)
            lineTo(17.15f, 7f)
            close()
          }
        }
        .build()
    return _Repeat!!
  }

private var _Repeat: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.RingVolume: ImageVector
  get() {
    if (_RingVolume != null) {
      return _RingVolume!!
    }
    _RingVolume =
      ImageVector.Builder(
          name = "RingVolume",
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
            moveTo(11.29f, 6.71f)
            quadTo(11f, 6.43f, 11f, 6f)
            verticalLineTo(3f)
            quadTo(11f, 2.57f, 11.29f, 2.29f)
            reflectiveQuadTo(12f, 2f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 3f)
            verticalLineTo(6f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(12f, 7f)
            reflectiveQuadTo(11.29f, 6.71f)
            close()
            moveTo(16.9f, 9.1f)
            quadTo(16.63f, 8.8f, 16.61f, 8.4f)
            reflectiveQuadTo(16.9f, 7.7f)
            lineTo(19.03f, 5.57f)
            quadToRelative(0.3f, -0.3f, 0.71f, -0.29f)
            reflectiveQuadTo(20.45f, 5.6f)
            quadToRelative(0.27f, 0.3f, 0.29f, 0.7f)
            reflectiveQuadTo(20.45f, 7f)
            lineTo(18.33f, 9.13f)
            quadToRelative(-0.3f, 0.3f, -0.71f, 0.29f)
            reflectiveQuadTo(16.9f, 9.1f)
            close()
            moveToRelative(-9.8f, 0f)
            quadTo(6.8f, 9.4f, 6.39f, 9.41f)
            quadTo(5.98f, 9.42f, 5.68f, 9.13f)
            lineTo(3.55f, 7f)
            quadTo(3.25f, 6.7f, 3.26f, 6.3f)
            reflectiveQuadTo(3.55f, 5.6f)
            quadTo(3.85f, 5.3f, 4.26f, 5.29f)
            reflectiveQuadTo(4.98f, 5.57f)
            lineTo(7.1f, 7.7f)
            quadTo(7.4f, 8f, 7.39f, 8.4f)
            reflectiveQuadTo(7.1f, 9.1f)
            close()
            moveTo(3.4f, 20.4f)
            lineTo(1.1f, 18.15f)
            quadTo(0.8f, 17.85f, 0.8f, 17.45f)
            reflectiveQuadToRelative(0.3f, -0.7f)
            quadTo(3.3f, 14.38f, 6.18f, 13.19f)
            reflectiveQuadTo(12f, 12f)
            reflectiveQuadToRelative(5.81f, 1.19f)
            quadToRelative(2.86f, 1.19f, 5.09f, 3.56f)
            quadToRelative(0.3f, 0.3f, 0.3f, 0.7f)
            reflectiveQuadToRelative(-0.3f, 0.7f)
            lineTo(20.6f, 20.4f)
            quadToRelative(-0.27f, 0.28f, -0.64f, 0.3f)
            reflectiveQuadTo(19.3f, 20.5f)
            lineTo(16.4f, 18.3f)
            quadTo(16.2f, 18.15f, 16.1f, 17.95f)
            reflectiveQuadTo(16f, 17.5f)
            verticalLineTo(14.65f)
            quadToRelative(-0.95f, -0.3f, -1.95f, -0.48f)
            reflectiveQuadTo(12f, 14f)
            reflectiveQuadTo(9.95f, 14.18f)
            reflectiveQuadTo(8f, 14.65f)
            verticalLineTo(17.5f)
            quadToRelative(0f, 0.25f, -0.1f, 0.45f)
            reflectiveQuadTo(7.6f, 18.3f)
            lineTo(4.7f, 20.5f)
            quadTo(4.4f, 20.73f, 4.04f, 20.7f)
            quadTo(3.68f, 20.68f, 3.4f, 20.4f)
            close()
          }
        }
        .build()
    return _RingVolume!!
  }

private var _RingVolume: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Settings: ImageVector
  get() {
    if (_Settings != null) {
      return _Settings!!
    }
    _Settings =
      ImageVector.Builder(
          name = "Settings",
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
            moveTo(10.83f, 22f)
            quadTo(10.15f, 22f, 9.66f, 21.55f)
            reflectiveQuadTo(9.08f, 20.45f)
            lineTo(8.85f, 18.8f)
            quadTo(8.53f, 18.68f, 8.24f, 18.5f)
            reflectiveQuadTo(7.68f, 18.13f)
            lineTo(6.13f, 18.77f)
            quadTo(5.5f, 19.05f, 4.88f, 18.83f)
            reflectiveQuadTo(3.9f, 18.02f)
            lineTo(2.73f, 15.98f)
            quadTo(2.38f, 15.4f, 2.53f, 14.75f)
            reflectiveQuadTo(3.2f, 13.68f)
            lineToRelative(1.33f, -1f)
            quadTo(4.5f, 12.5f, 4.5f, 12.34f)
            quadToRelative(0f, -0.16f, 0f, -0.34f)
            reflectiveQuadToRelative(0f, -0.34f)
            reflectiveQuadTo(4.53f, 11.33f)
            lineToRelative(-1.33f, -1f)
            quadTo(2.68f, 9.9f, 2.53f, 9.25f)
            reflectiveQuadTo(2.73f, 8.02f)
            lineTo(3.9f, 5.97f)
            quadTo(4.25f, 5.4f, 4.88f, 5.18f)
            reflectiveQuadTo(6.13f, 5.22f)
            lineTo(7.68f, 5.88f)
            quadTo(7.95f, 5.68f, 8.25f, 5.5f)
            reflectiveQuadTo(8.85f, 5.2f)
            lineTo(9.08f, 3.55f)
            quadTo(9.18f, 2.9f, 9.66f, 2.45f)
            reflectiveQuadTo(10.83f, 2f)
            horizontalLineToRelative(2.35f)
            quadToRelative(0.68f, 0f, 1.16f, 0.45f)
            reflectiveQuadToRelative(0.59f, 1.1f)
            lineTo(15.15f, 5.2f)
            quadToRelative(0.33f, 0.13f, 0.61f, 0.3f)
            reflectiveQuadToRelative(0.56f, 0.38f)
            lineTo(17.88f, 5.22f)
            quadTo(18.5f, 4.95f, 19.13f, 5.18f)
            reflectiveQuadToRelative(0.98f, 0.8f)
            lineToRelative(1.18f, 2.05f)
            quadToRelative(0.35f, 0.58f, 0.2f, 1.23f)
            reflectiveQuadTo(20.8f, 10.33f)
            lineToRelative(-1.32f, 1f)
            quadToRelative(0.02f, 0.18f, 0.02f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(0f, 0.34f)
            reflectiveQuadToRelative(-0.05f, 0.34f)
            lineToRelative(1.32f, 1f)
            quadToRelative(0.52f, 0.43f, 0.68f, 1.08f)
            reflectiveQuadToRelative(-0.2f, 1.22f)
            lineToRelative(-1.2f, 2.05f)
            quadToRelative(-0.35f, 0.58f, -0.98f, 0.8f)
            reflectiveQuadTo(17.83f, 18.77f)
            lineToRelative(-1.5f, -0.65f)
            quadToRelative(-0.27f, 0.2f, -0.57f, 0.38f)
            reflectiveQuadToRelative(-0.6f, 0.3f)
            lineToRelative(-0.22f, 1.65f)
            quadToRelative(-0.1f, 0.65f, -0.59f, 1.1f)
            reflectiveQuadTo(13.18f, 22f)
            horizontalLineTo(10.83f)
            close()
            moveToRelative(1.22f, -6.5f)
            quadToRelative(1.45f, 0f, 2.47f, -1.03f)
            reflectiveQuadTo(15.55f, 12f)
            reflectiveQuadTo(14.53f, 9.52f)
            reflectiveQuadTo(12.05f, 8.5f)
            quadToRelative(-1.47f, 0f, -2.49f, 1.02f)
            reflectiveQuadTo(8.55f, 12f)
            reflectiveQuadToRelative(1.01f, 2.47f)
            reflectiveQuadToRelative(2.49f, 1.03f)
            close()
          }
        }
        .build()
    return _Settings!!
  }

private var _Settings: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Share: ImageVector
  get() {
    if (_Share != null) {
      return _Share!!
    }
    _Share =
      ImageVector.Builder(
          name = "Share",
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
            moveTo(17f, 22f)
            quadToRelative(-1.25f, 0f, -2.13f, -0.88f)
            reflectiveQuadTo(14f, 19f)
            quadToRelative(0f, -0.15f, 0.08f, -0.7f)
            lineTo(7.05f, 14.2f)
            quadToRelative(-0.4f, 0.38f, -0.93f, 0.59f)
            reflectiveQuadTo(5f, 15f)
            quadTo(3.75f, 15f, 2.88f, 14.13f)
            reflectiveQuadTo(2f, 12f)
            reflectiveQuadTo(2.88f, 9.88f)
            reflectiveQuadTo(5f, 9f)
            quadTo(5.6f, 9f, 6.13f, 9.21f)
            reflectiveQuadTo(7.05f, 9.8f)
            lineTo(14.08f, 5.7f)
            quadTo(14.03f, 5.52f, 14.01f, 5.36f)
            reflectiveQuadTo(14f, 5f)
            quadTo(14f, 3.75f, 14.88f, 2.88f)
            reflectiveQuadTo(17f, 2f)
            reflectiveQuadToRelative(2.13f, 0.88f)
            reflectiveQuadTo(20f, 5f)
            reflectiveQuadTo(19.13f, 7.13f)
            reflectiveQuadTo(17f, 8f)
            quadTo(16.4f, 8f, 15.88f, 7.79f)
            reflectiveQuadTo(14.95f, 7.2f)
            lineTo(7.93f, 11.3f)
            quadToRelative(0.05f, 0.18f, 0.06f, 0.34f)
            reflectiveQuadTo(8f, 12f)
            reflectiveQuadTo(7.99f, 12.36f)
            reflectiveQuadTo(7.93f, 12.7f)
            lineToRelative(7.03f, 4.1f)
            quadToRelative(0.4f, -0.38f, 0.92f, -0.59f)
            reflectiveQuadTo(17f, 16f)
            quadToRelative(1.25f, 0f, 2.13f, 0.88f)
            reflectiveQuadTo(20f, 19f)
            reflectiveQuadToRelative(-0.88f, 2.13f)
            reflectiveQuadTo(17f, 22f)
            close()
          }
        }
        .build()
    return _Share!!
  }

private var _Share: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Shuffle: ImageVector
  get() {
    if (_Shuffle != null) {
      return _Shuffle!!
    }
    _Shuffle =
      ImageVector.Builder(
          name = "Shuffle",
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
            moveTo(15f, 20f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(14f, 19.43f, 14f, 19f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(15f, 18f)
            horizontalLineToRelative(1.6f)
            lineTo(14.13f, 15.53f)
            quadToRelative(-0.3f, -0.3f, -0.29f, -0.71f)
            reflectiveQuadTo(14.15f, 14.1f)
            reflectiveQuadToRelative(0.71f, -0.3f)
            reflectiveQuadToRelative(0.71f, 0.3f)
            lineTo(18f, 16.55f)
            verticalLineTo(15f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(19f, 14f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(20f, 15f)
            verticalLineToRelative(4f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(19f, 20f)
            horizontalLineTo(15f)
            close()
            moveTo(4.3f, 19.7f)
            quadTo(4.03f, 19.43f, 4.03f, 19f)
            reflectiveQuadTo(4.3f, 18.3f)
            lineTo(16.6f, 6f)
            horizontalLineTo(15f)
            quadTo(14.58f, 6f, 14.29f, 5.71f)
            quadTo(14f, 5.43f, 14f, 5f)
            reflectiveQuadTo(14.29f, 4.29f)
            reflectiveQuadTo(15f, 4f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(20f, 5f)
            verticalLineTo(9f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(19f, 10f)
            reflectiveQuadTo(18.29f, 9.71f)
            reflectiveQuadTo(18f, 9f)
            verticalLineTo(7.4f)
            lineTo(5.7f, 19.7f)
            quadTo(5.43f, 19.98f, 5f, 19.98f)
            quadToRelative(-0.42f, 0f, -0.7f, -0.28f)
            close()
            moveTo(4.28f, 5.7f)
            quadTo(4f, 5.43f, 4f, 5f)
            reflectiveQuadTo(4.28f, 4.3f)
            reflectiveQuadTo(4.96f, 4.02f)
            reflectiveQuadTo(5.68f, 4.3f)
            lineToRelative(4.2f, 4.18f)
            quadToRelative(0.28f, 0.28f, 0.29f, 0.69f)
            reflectiveQuadTo(9.88f, 9.88f)
            quadTo(9.6f, 10.15f, 9.18f, 10.15f)
            reflectiveQuadTo(8.48f, 9.88f)
            lineTo(4.28f, 5.7f)
            close()
          }
        }
        .build()
    return _Shuffle!!
  }

private var _Shuffle: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.VisibilityOff: ImageVector
  get() {
    if (_VisibilityOff != null) {
      return _VisibilityOff!!
    }
    _VisibilityOff =
      ImageVector.Builder(
          name = "VisibilityOff",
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
            moveTo(19.1f, 21.9f)
            lineTo(15.6f, 18.45f)
            quadToRelative(-0.88f, 0.28f, -1.78f, 0.41f)
            reflectiveQuadTo(12f, 19f)
            quadTo(8.65f, 19f, 5.88f, 17.2f)
            reflectiveQuadTo(1.53f, 12.45f)
            quadTo(1.4f, 12.23f, 1.34f, 11.99f)
            reflectiveQuadTo(1.28f, 11.5f)
            reflectiveQuadTo(1.34f, 11.01f)
            reflectiveQuadTo(1.53f, 10.55f)
            quadTo(2.08f, 9.57f, 2.7f, 8.65f)
            reflectiveQuadTo(4.15f, 7f)
            lineTo(2.08f, 4.9f)
            quadTo(1.8f, 4.63f, 1.8f, 4.21f)
            reflectiveQuadTo(2.1f, 3.5f)
            quadTo(2.38f, 3.22f, 2.8f, 3.22f)
            reflectiveQuadTo(3.5f, 3.5f)
            lineToRelative(17f, 17f)
            quadToRelative(0.28f, 0.27f, 0.29f, 0.69f)
            reflectiveQuadTo(20.5f, 21.9f)
            quadToRelative(-0.27f, 0.28f, -0.7f, 0.28f)
            reflectiveQuadTo(19.1f, 21.9f)
            close()
            moveTo(12f, 16f)
            quadToRelative(0.28f, 0f, 0.53f, -0.03f)
            reflectiveQuadToRelative(0.5f, -0.1f)
            lineToRelative(-5.4f, -5.4f)
            quadToRelative(-0.07f, 0.25f, -0.1f, 0.5f)
            reflectiveQuadTo(7.5f, 11.5f)
            quadToRelative(0f, 1.88f, 1.31f, 3.19f)
            reflectiveQuadTo(12f, 16f)
            close()
            moveTo(12f, 4f)
            quadToRelative(3.35f, 0f, 6.14f, 1.81f)
            quadToRelative(2.79f, 1.81f, 4.36f, 4.76f)
            quadToRelative(0.13f, 0.2f, 0.19f, 0.44f)
            reflectiveQuadToRelative(0.06f, 0.49f)
            reflectiveQuadTo(22.7f, 11.99f)
            quadToRelative(-0.05f, 0.24f, -0.18f, 0.44f)
            quadToRelative(-0.48f, 0.93f, -1.06f, 1.75f)
            reflectiveQuadToRelative(-1.31f, 1.55f)
            quadToRelative(-0.35f, 0.35f, -0.82f, 0.33f)
            quadTo(18.85f, 16.02f, 18.5f, 15.68f)
            lineToRelative(-2f, -2f)
            quadTo(16.33f, 13.5f, 16.28f, 13.26f)
            reflectiveQuadTo(16.3f, 12.77f)
            quadToRelative(0.1f, -0.32f, 0.15f, -0.63f)
            reflectiveQuadTo(16.5f, 11.5f)
            quadToRelative(0f, -1.88f, -1.31f, -3.19f)
            reflectiveQuadTo(12f, 7f)
            quadTo(11.65f, 7f, 11.35f, 7.05f)
            reflectiveQuadTo(10.73f, 7.2f)
            quadToRelative(-0.25f, 0.07f, -0.5f, 0.02f)
            quadTo(9.98f, 7.18f, 9.8f, 7f)
            lineTo(8.98f, 6.18f)
            quadTo(8.5f, 5.7f, 8.66f, 5.07f)
            quadTo(8.83f, 4.45f, 9.45f, 4.27f)
            quadToRelative(0.63f, -0.13f, 1.26f, -0.2f)
            reflectiveQuadTo(12f, 4f)
            close()
            moveToRelative(1.98f, 5.65f)
            quadToRelative(0.27f, 0.33f, 0.46f, 0.71f)
            reflectiveQuadToRelative(0.24f, 0.81f)
            quadToRelative(0.03f, 0.2f, -0.15f, 0.28f)
            reflectiveQuadTo(14.2f, 11.38f)
            lineTo(12.15f, 9.32f)
            quadTo(12f, 9.17f, 12.09f, 9f)
            quadTo(12.18f, 8.82f, 12.38f, 8.82f)
            quadToRelative(0.48f, 0.05f, 0.88f, 0.26f)
            reflectiveQuadToRelative(0.73f, 0.56f)
            close()
          }
        }
        .build()
    return _VisibilityOff!!
  }

private var _VisibilityOff: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.MusicNote: ImageVector
  get() {
    if (_MusicNote != null) {
      return _MusicNote!!
    }
    _MusicNote =
      ImageVector.Builder(
          name = "MusicNote",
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
            moveTo(7.18f, 19.83f)
            quadTo(6f, 18.65f, 6f, 17f)
            reflectiveQuadTo(7.18f, 14.18f)
            reflectiveQuadTo(10f, 13f)
            quadToRelative(0.58f, 0f, 1.06f, 0.14f)
            reflectiveQuadTo(12f, 13.55f)
            verticalLineTo(4f)
            quadTo(12f, 3.57f, 12.29f, 3.29f)
            reflectiveQuadTo(13f, 3f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(18f, 4f)
            verticalLineTo(6f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(17f, 7f)
            horizontalLineTo(14f)
            verticalLineTo(17f)
            quadToRelative(0f, 1.65f, -1.17f, 2.82f)
            reflectiveQuadTo(10f, 21f)
            reflectiveQuadTo(7.18f, 19.83f)
            close()
          }
        }
        .build()
    return _MusicNote!!
  }

private var _MusicNote: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Category: ImageVector
  get() {
    if (_Category != null) {
      return _Category!!
    }
    _Category =
      ImageVector.Builder(
          name = "Category",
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
            moveTo(7.43f, 9.48f)
            lineTo(11.15f, 3.4f)
            quadTo(11.3f, 3.15f, 11.53f, 3.04f)
            reflectiveQuadTo(12f, 2.92f)
            reflectiveQuadToRelative(0.48f, 0.11f)
            reflectiveQuadTo(12.85f, 3.4f)
            lineToRelative(3.72f, 6.08f)
            quadTo(16.73f, 9.73f, 16.73f, 10f)
            quadToRelative(0f, 0.27f, -0.13f, 0.5f)
            reflectiveQuadToRelative(-0.35f, 0.36f)
            quadTo(16.03f, 11f, 15.73f, 11f)
            horizontalLineTo(8.28f)
            quadTo(7.98f, 11f, 7.75f, 10.86f)
            quadTo(7.53f, 10.73f, 7.4f, 10.5f)
            quadTo(7.28f, 10.27f, 7.28f, 10f)
            reflectiveQuadTo(7.43f, 9.48f)
            close()
            moveTo(17.5f, 22f)
            quadToRelative(-1.88f, 0f, -3.19f, -1.31f)
            reflectiveQuadTo(13f, 17.5f)
            reflectiveQuadToRelative(1.31f, -3.19f)
            reflectiveQuadTo(17.5f, 13f)
            reflectiveQuadToRelative(3.19f, 1.31f)
            reflectiveQuadTo(22f, 17.5f)
            reflectiveQuadToRelative(-1.31f, 3.19f)
            reflectiveQuadTo(17.5f, 22f)
            close()
            moveTo(3f, 20.5f)
            verticalLineToRelative(-6f)
            quadTo(3f, 14.08f, 3.29f, 13.79f)
            reflectiveQuadTo(4f, 13.5f)
            horizontalLineToRelative(6f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(11f, 14.5f)
            verticalLineToRelative(6f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(10f, 21.5f)
            horizontalLineTo(4f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(3f, 20.93f, 3f, 20.5f)
            close()
          }
        }
        .build()
    return _Category!!
  }

private var _Category: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.GraphicEq: ImageVector
  get() {
    if (_GraphicEq != null) {
      return _GraphicEq!!
    }
    _GraphicEq =
      ImageVector.Builder(
          name = "GraphicEq",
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
            moveTo(7f, 17f)
            verticalLineTo(7f)
            quadTo(7f, 6.57f, 7.29f, 6.29f)
            reflectiveQuadTo(8f, 6f)
            reflectiveQuadTo(8.71f, 6.29f)
            reflectiveQuadTo(9f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(8f, 18f)
            quadTo(7.58f, 18f, 7.29f, 17.71f)
            quadTo(7f, 17.43f, 7f, 17f)
            close()
            moveToRelative(4f, 4f)
            verticalLineTo(3f)
            quadTo(11f, 2.57f, 11.29f, 2.29f)
            reflectiveQuadTo(12f, 2f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 3f)
            verticalLineTo(21f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(12f, 22f)
            reflectiveQuadTo(11.29f, 21.71f)
            quadTo(11f, 21.43f, 11f, 21f)
            close()
            moveTo(3f, 13f)
            verticalLineTo(11f)
            quadTo(3f, 10.58f, 3.29f, 10.29f)
            reflectiveQuadTo(4f, 10f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(5f, 11f)
            verticalLineToRelative(2f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(4f, 14f)
            reflectiveQuadTo(3.29f, 13.71f)
            quadTo(3f, 13.43f, 3f, 13f)
            close()
            moveToRelative(12f, 4f)
            verticalLineTo(7f)
            quadTo(15f, 6.57f, 15.29f, 6.29f)
            reflectiveQuadTo(16f, 6f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(17f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(16f, 18f)
            reflectiveQuadTo(15.29f, 17.71f)
            quadTo(15f, 17.43f, 15f, 17f)
            close()
            moveToRelative(4f, -4f)
            verticalLineTo(11f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(20f, 10f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(21f, 11f)
            verticalLineToRelative(2f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(20f, 14f)
            reflectiveQuadTo(19.29f, 13.71f)
            quadTo(19f, 13.43f, 19f, 13f)
            close()
          }
        }
        .build()
    return _GraphicEq!!
  }

private var _GraphicEq: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Audiotrack: ImageVector
  get() {
    if (_Audiotrack != null) {
      return _Audiotrack!!
    }
    _Audiotrack =
      ImageVector.Builder(
          name = "Audiotrack",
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
            moveTo(7.18f, 19.83f)
            quadTo(6f, 18.65f, 6f, 17f)
            reflectiveQuadTo(7.18f, 14.18f)
            reflectiveQuadTo(10f, 13f)
            quadToRelative(0.58f, 0f, 1.06f, 0.14f)
            reflectiveQuadTo(12f, 13.55f)
            verticalLineTo(4f)
            quadTo(12f, 3.57f, 12.29f, 3.29f)
            reflectiveQuadTo(13f, 3f)
            horizontalLineToRelative(4f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(18f, 4f)
            verticalLineTo(6f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(17f, 7f)
            horizontalLineTo(14f)
            verticalLineTo(17f)
            quadToRelative(0f, 1.65f, -1.17f, 2.82f)
            reflectiveQuadTo(10f, 21f)
            reflectiveQuadTo(7.18f, 19.83f)
            close()
          }
        }
        .build()
    return _Audiotrack!!
  }

private var _Audiotrack: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.AlbumOutline: ImageVector
  get() {
    if (_AlbumOutline != null) {
      return _AlbumOutline!!
    }
    _AlbumOutline =
      ImageVector.Builder(
          name = "AlbumOutline",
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
            moveTo(12f, 16.5f)
            quadToRelative(1.88f, 0f, 3.19f, -1.31f)
            reflectiveQuadTo(16.5f, 12f)
            reflectiveQuadTo(15.19f, 8.81f)
            reflectiveQuadTo(12f, 7.5f)
            reflectiveQuadTo(8.81f, 8.81f)
            reflectiveQuadTo(7.5f, 12f)
            reflectiveQuadToRelative(1.31f, 3.19f)
            reflectiveQuadTo(12f, 16.5f)
            close()
            moveTo(11.29f, 12.71f)
            quadTo(11f, 12.43f, 11f, 12f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(12f, 11f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 12f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(12f, 13f)
            reflectiveQuadTo(11.29f, 12.71f)
            close()
            moveTo(12f, 22f)
            quadTo(9.93f, 22f, 8.1f, 21.21f)
            quadTo(6.28f, 20.43f, 4.93f, 19.08f)
            quadTo(3.58f, 17.73f, 2.79f, 15.9f)
            reflectiveQuadTo(2f, 12f)
            quadTo(2f, 9.92f, 2.79f, 8.1f)
            quadTo(3.58f, 6.27f, 4.93f, 4.93f)
            quadTo(6.28f, 3.57f, 8.1f, 2.79f)
            quadTo(9.93f, 2f, 12f, 2f)
            reflectiveQuadToRelative(3.9f, 0.79f)
            reflectiveQuadToRelative(3.17f, 2.14f)
            quadToRelative(1.35f, 1.35f, 2.14f, 3.17f)
            quadTo(22f, 9.92f, 22f, 12f)
            reflectiveQuadToRelative(-0.79f, 3.9f)
            reflectiveQuadToRelative(-2.14f, 3.17f)
            quadToRelative(-1.35f, 1.35f, -3.17f, 2.14f)
            reflectiveQuadTo(12f, 22f)
            close()
            moveToRelative(0f, -2f)
            quadToRelative(3.35f, 0f, 5.68f, -2.32f)
            reflectiveQuadTo(20f, 12f)
            reflectiveQuadTo(17.68f, 6.32f)
            reflectiveQuadTo(12f, 4f)
            reflectiveQuadTo(6.33f, 6.32f)
            reflectiveQuadTo(4f, 12f)
            reflectiveQuadToRelative(2.33f, 5.68f)
            reflectiveQuadTo(12f, 20f)
            close()
            moveToRelative(0f, -8f)
            close()
          }
        }
        .build()
    return _AlbumOutline!!
  }

private var _AlbumOutline: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Artist: ImageVector
  get() {
    if (_Artist != null) {
      return _Artist!!
    }
    _Artist =
      ImageVector.Builder(
          name = "Artist",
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
            moveTo(15.73f, 19.27f)
            quadTo(15f, 18.55f, 15f, 17.5f)
            reflectiveQuadToRelative(0.73f, -1.78f)
            reflectiveQuadTo(17.5f, 15f)
            quadToRelative(0.2f, 0f, 0.45f, 0.04f)
            reflectiveQuadTo(18.5f, 15.2f)
            verticalLineTo(11f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(19.5f, 10f)
            horizontalLineTo(21f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(22f, 11f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(21f, 12f)
            horizontalLineTo(20f)
            verticalLineToRelative(5.5f)
            quadToRelative(0f, 1.05f, -0.72f, 1.77f)
            reflectiveQuadTo(17.5f, 20f)
            reflectiveQuadTo(15.73f, 19.27f)
            close()
            moveTo(8.18f, 10.83f)
            quadTo(7f, 9.65f, 7f, 8f)
            reflectiveQuadTo(8.18f, 5.18f)
            reflectiveQuadTo(11f, 4f)
            reflectiveQuadToRelative(2.83f, 1.18f)
            reflectiveQuadTo(15f, 8f)
            reflectiveQuadToRelative(-1.17f, 2.82f)
            reflectiveQuadTo(11f, 12f)
            reflectiveQuadTo(8.18f, 10.83f)
            close()
            moveTo(4f, 20f)
            quadTo(3.58f, 20f, 3.29f, 19.71f)
            quadTo(3f, 19.43f, 3f, 19f)
            verticalLineTo(17.2f)
            quadTo(3f, 16.33f, 3.44f, 15.63f)
            reflectiveQuadTo(4.6f, 14.55f)
            quadTo(6.15f, 13.77f, 7.75f, 13.39f)
            reflectiveQuadTo(11f, 13f)
            quadToRelative(0.7f, 0f, 1.39f, 0.07f)
            reflectiveQuadToRelative(1.39f, 0.22f)
            quadToRelative(0.43f, 0.1f, 0.54f, 0.53f)
            reflectiveQuadTo(14.08f, 14.6f)
            quadToRelative(-0.53f, 0.63f, -0.79f, 1.36f)
            reflectiveQuadTo(13.03f, 17.5f)
            quadToRelative(0f, 0.32f, 0.04f, 0.64f)
            reflectiveQuadToRelative(0.14f, 0.64f)
            quadToRelative(0.13f, 0.45f, -0.11f, 0.84f)
            reflectiveQuadTo(12.43f, 20f)
            horizontalLineTo(4f)
            close()
          }
        }
        .build()
    return _Artist!!
  }

private var _Artist: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.ArtistOutline: ImageVector
  get() {
    if (_ArtistOutline != null) {
      return _ArtistOutline!!
    }
    _ArtistOutline =
      ImageVector.Builder(
          name = "ArtistOutline",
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
            moveTo(15.73f, 19.27f)
            quadTo(15f, 18.55f, 15f, 17.5f)
            reflectiveQuadToRelative(0.73f, -1.78f)
            reflectiveQuadTo(17.5f, 15f)
            quadToRelative(0.2f, 0f, 0.45f, 0.04f)
            reflectiveQuadTo(18.5f, 15.2f)
            verticalLineTo(11f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(19.5f, 10f)
            horizontalLineTo(21f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(22f, 11f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(21f, 12f)
            horizontalLineTo(20f)
            verticalLineToRelative(5.5f)
            quadToRelative(0f, 1.05f, -0.72f, 1.77f)
            reflectiveQuadTo(17.5f, 20f)
            reflectiveQuadTo(15.73f, 19.27f)
            close()
            moveTo(4f, 20f)
            quadTo(3.58f, 20f, 3.29f, 19.71f)
            quadTo(3f, 19.43f, 3f, 19f)
            verticalLineTo(17.2f)
            quadTo(3f, 16.33f, 3.44f, 15.63f)
            reflectiveQuadTo(4.6f, 14.55f)
            quadTo(6.15f, 13.77f, 7.75f, 13.39f)
            reflectiveQuadTo(11f, 13f)
            quadToRelative(0.58f, 0f, 1.18f, 0.04f)
            reflectiveQuadToRelative(1.18f, 0.16f)
            quadToRelative(0.52f, 0.1f, 0.72f, 0.45f)
            reflectiveQuadToRelative(0.15f, 0.73f)
            reflectiveQuadToRelative(-0.35f, 0.65f)
            reflectiveQuadTo(13.1f, 15.2f)
            quadTo(12.58f, 15.1f, 12.06f, 15.05f)
            reflectiveQuadTo(11f, 15f)
            quadTo(9.58f, 15f, 8.2f, 15.35f)
            reflectiveQuadToRelative(-2.7f, 1f)
            quadTo(5.28f, 16.48f, 5.14f, 16.7f)
            quadTo(5f, 16.93f, 5f, 17.2f)
            verticalLineTo(18f)
            horizontalLineToRelative(7.33f)
            quadToRelative(0.5f, 0f, 0.75f, 0.31f)
            reflectiveQuadTo(13.33f, 19f)
            reflectiveQuadToRelative(-0.25f, 0.69f)
            reflectiveQuadTo(12.33f, 20f)
            horizontalLineTo(4f)
            close()
            moveTo(8.18f, 10.83f)
            quadTo(7f, 9.65f, 7f, 8f)
            reflectiveQuadTo(8.18f, 5.18f)
            reflectiveQuadTo(11f, 4f)
            reflectiveQuadToRelative(2.83f, 1.18f)
            reflectiveQuadTo(15f, 8f)
            reflectiveQuadToRelative(-1.17f, 2.82f)
            reflectiveQuadTo(11f, 12f)
            reflectiveQuadTo(8.18f, 10.83f)
            close()
            moveTo(12.41f, 9.41f)
            quadTo(13f, 8.82f, 13f, 8f)
            reflectiveQuadTo(12.41f, 6.59f)
            reflectiveQuadTo(11f, 6f)
            quadTo(10.18f, 6f, 9.59f, 6.59f)
            quadTo(9f, 7.18f, 9f, 8f)
            reflectiveQuadTo(9.59f, 9.41f)
            reflectiveQuadTo(11f, 10f)
            reflectiveQuadTo(12.41f, 9.41f)
            close()
            moveTo(11f, 8f)
            close()
            moveToRelative(0f, 10f)
            close()
          }
        }
        .build()
    return _ArtistOutline!!
  }

private var _ArtistOutline: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Piano: ImageVector
  get() {
    if (_Piano != null) {
      return _Piano!!
    }
    _Piano =
      ImageVector.Builder(
          name = "Piano",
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
            moveTo(5f, 21f)
            quadTo(4.18f, 21f, 3.59f, 20.41f)
            reflectiveQuadTo(3f, 19f)
            verticalLineTo(5f)
            quadTo(3f, 4.17f, 3.59f, 3.59f)
            reflectiveQuadTo(5f, 3f)
            horizontalLineTo(19f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(21f, 5f)
            verticalLineTo(19f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 21f)
            horizontalLineTo(5f)
            close()
            moveTo(5f, 19f)
            horizontalLineTo(8.25f)
            verticalLineTo(14.5f)
            horizontalLineTo(8f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(7f, 13.93f, 7f, 13.5f)
            verticalLineTo(5f)
            horizontalLineTo(5f)
            verticalLineTo(19f)
            close()
            moveToRelative(10.75f, 0f)
            horizontalLineTo(19f)
            verticalLineTo(5f)
            horizontalLineTo(17f)
            verticalLineToRelative(8.5f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(16f, 14.5f)
            horizontalLineTo(15.75f)
            verticalLineTo(19f)
            close()
            moveToRelative(-6f, 0f)
            horizontalLineToRelative(4.5f)
            verticalLineTo(14.5f)
            horizontalLineTo(14f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(13f, 13.93f, 13f, 13.5f)
            verticalLineTo(5f)
            horizontalLineTo(11f)
            verticalLineToRelative(8.5f)
            quadToRelative(0f, 0.42f, -0.29f, 0.71f)
            reflectiveQuadTo(10f, 14.5f)
            horizontalLineTo(9.75f)
            verticalLineTo(19f)
            close()
          }
        }
        .build()
    return _Piano!!
  }

private var _Piano: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.Pause: ImageVector
  get() {
    if (_Pause != null) {
      return _Pause!!
    }
    _Pause =
      ImageVector.Builder(
          name = "Pause",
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
            moveTo(16f, 19f)
            quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
            reflectiveQuadTo(14f, 17f)
            verticalLineTo(7f)
            quadTo(14f, 6.18f, 14.59f, 5.59f)
            reflectiveQuadTo(16f, 5f)
            reflectiveQuadToRelative(1.41f, 0.59f)
            quadTo(18f, 6.18f, 18f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(16f, 19f)
            close()
            moveTo(8f, 19f)
            quadTo(7.18f, 19f, 6.59f, 18.41f)
            reflectiveQuadTo(6f, 17f)
            verticalLineTo(7f)
            quadTo(6f, 6.18f, 6.59f, 5.59f)
            reflectiveQuadTo(8f, 5f)
            quadTo(8.83f, 5f, 9.41f, 5.59f)
            quadTo(10f, 6.18f, 10f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            quadTo(8.83f, 19f, 8f, 19f)
            close()
          }
        }
        .build()
    return _Pause!!
  }

private var _Pause: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.SkipNext: ImageVector
  get() {
    if (_SkipNext != null) {
      return _SkipNext!!
    }
    _SkipNext =
      ImageVector.Builder(
          name = "SkipNext",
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
            moveTo(16.5f, 17f)
            verticalLineTo(7f)
            quadToRelative(0f, -0.43f, 0.29f, -0.71f)
            reflectiveQuadTo(17.5f, 6f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(18.5f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(17.5f, 18f)
            reflectiveQuadTo(16.79f, 17.71f)
            quadTo(16.5f, 17.43f, 16.5f, 17f)
            close()
            moveTo(5.5f, 16.13f)
            verticalLineTo(7.88f)
            quadTo(5.5f, 7.43f, 5.8f, 7.15f)
            quadTo(6.1f, 6.88f, 6.5f, 6.88f)
            quadToRelative(0.13f, 0f, 0.28f, 0.02f)
            quadTo(6.93f, 6.93f, 7.05f, 7.02f)
            lineToRelative(6.2f, 4.15f)
            quadToRelative(0.23f, 0.15f, 0.34f, 0.36f)
            reflectiveQuadTo(13.7f, 12f)
            reflectiveQuadToRelative(-0.11f, 0.46f)
            quadToRelative(-0.11f, 0.21f, -0.34f, 0.36f)
            lineToRelative(-6.2f, 4.15f)
            quadTo(6.93f, 17.08f, 6.78f, 17.1f)
            reflectiveQuadTo(6.5f, 17.13f)
            quadToRelative(-0.4f, 0f, -0.7f, -0.27f)
            reflectiveQuadTo(5.5f, 16.13f)
            close()
          }
        }
        .build()
    return _SkipNext!!
  }

private var _SkipNext: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.SkipPrevious: ImageVector
  get() {
    if (_SkipPrevious != null) {
      return _SkipPrevious!!
    }
    _SkipPrevious =
      ImageVector.Builder(
          name = "SkipPrevious",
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
            moveTo(5.5f, 17f)
            verticalLineTo(7f)
            quadTo(5.5f, 6.57f, 5.79f, 6.29f)
            reflectiveQuadTo(6.5f, 6f)
            reflectiveQuadTo(7.21f, 6.29f)
            reflectiveQuadTo(7.5f, 7f)
            verticalLineTo(17f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(6.5f, 18f)
            quadTo(6.08f, 18f, 5.79f, 17.71f)
            quadTo(5.5f, 17.43f, 5.5f, 17f)
            close()
            moveTo(16.95f, 16.98f)
            lineToRelative(-6.2f, -4.15f)
            quadTo(10.53f, 12.68f, 10.41f, 12.46f)
            reflectiveQuadTo(10.3f, 12f)
            reflectiveQuadToRelative(0.11f, -0.46f)
            reflectiveQuadToRelative(0.34f, -0.36f)
            lineToRelative(6.2f, -4.15f)
            quadTo(17.08f, 6.93f, 17.23f, 6.9f)
            quadTo(17.38f, 6.88f, 17.5f, 6.88f)
            quadToRelative(0.4f, 0f, 0.7f, 0.27f)
            quadToRelative(0.3f, 0.28f, 0.3f, 0.73f)
            verticalLineToRelative(8.25f)
            quadToRelative(0f, 0.45f, -0.3f, 0.73f)
            reflectiveQuadToRelative(-0.7f, 0.27f)
            quadToRelative(-0.13f, 0f, -0.27f, -0.02f)
            reflectiveQuadTo(16.95f, 16.98f)
            close()
          }
        }
        .build()
    return _SkipPrevious!!
  }

private var _SkipPrevious: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.CalendarMonth: ImageVector
  get() {
    if (_CalendarMonth != null) {
      return _CalendarMonth!!
    }
    _CalendarMonth =
      ImageVector.Builder(
          name = "CalendarMonth",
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
            moveTo(5f, 22f)
            quadTo(4.18f, 22f, 3.59f, 21.41f)
            reflectiveQuadTo(3f, 20f)
            verticalLineTo(6f)
            quadTo(3f, 5.18f, 3.59f, 4.59f)
            reflectiveQuadTo(5f, 4f)
            horizontalLineTo(6f)
            verticalLineTo(3f)
            quadTo(6f, 2.57f, 6.29f, 2.29f)
            reflectiveQuadTo(7f, 2f)
            reflectiveQuadTo(7.71f, 2.29f)
            reflectiveQuadTo(8f, 3f)
            verticalLineTo(4f)
            horizontalLineToRelative(8f)
            verticalLineTo(3f)
            quadTo(16f, 2.57f, 16.29f, 2.29f)
            reflectiveQuadTo(17f, 2f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(18f, 3f)
            verticalLineTo(4f)
            horizontalLineToRelative(1f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(21f, 5.18f, 21f, 6f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(19f, 22f)
            horizontalLineTo(5f)
            close()
            moveTo(5f, 20f)
            horizontalLineTo(19f)
            verticalLineTo(10f)
            horizontalLineTo(5f)
            verticalLineTo(20f)
            close()
            moveToRelative(7f, -6f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(11f, 13.43f, 11f, 13f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(12f, 12f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 13f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(12f, 14f)
            close()
            moveTo(7.29f, 13.71f)
            quadTo(7f, 13.43f, 7f, 13f)
            reflectiveQuadTo(7.29f, 12.29f)
            reflectiveQuadTo(8f, 12f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(9f, 13f)
            reflectiveQuadTo(8.71f, 13.71f)
            reflectiveQuadTo(8f, 14f)
            quadTo(7.58f, 14f, 7.29f, 13.71f)
            close()
            moveTo(16f, 14f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(15f, 13.43f, 15f, 13f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(16f, 12f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(17f, 13f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(16f, 14f)
            close()
            moveToRelative(-4f, 4f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(11f, 17.43f, 11f, 17f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(12f, 16f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 17f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(12f, 18f)
            close()
            moveTo(7.29f, 17.71f)
            quadTo(7f, 17.43f, 7f, 17f)
            reflectiveQuadTo(7.29f, 16.29f)
            reflectiveQuadTo(8f, 16f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(9f, 17f)
            reflectiveQuadTo(8.71f, 17.71f)
            reflectiveQuadTo(8f, 18f)
            quadTo(7.58f, 18f, 7.29f, 17.71f)
            close()
            moveTo(16f, 18f)
            quadToRelative(-0.42f, 0f, -0.71f, -0.29f)
            quadTo(15f, 17.43f, 15f, 17f)
            reflectiveQuadToRelative(0.29f, -0.71f)
            reflectiveQuadTo(16f, 16f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(17f, 17f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(16f, 18f)
            close()
          }
        }
        .build()
    return _CalendarMonth!!
  }

private var _CalendarMonth: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.HistoryEdu: ImageVector
  get() {
    if (_HistoryEdu != null) {
      return _HistoryEdu!!
    }
    _HistoryEdu =
      ImageVector.Builder(
          name = "HistoryEdu",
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
            moveTo(8f, 20f)
            quadTo(7.18f, 20f, 6.59f, 19.41f)
            reflectiveQuadTo(6f, 18f)
            verticalLineTo(16f)
            quadTo(6f, 15.58f, 6.29f, 15.29f)
            reflectiveQuadTo(7f, 15f)
            horizontalLineTo(9f)
            verticalLineTo(12.75f)
            quadTo(8.25f, 12.7f, 7.51f, 12.44f)
            reflectiveQuadTo(6.23f, 11.65f)
            quadTo(6.08f, 11.5f, 5.99f, 11.31f)
            reflectiveQuadTo(5.9f, 10.93f)
            verticalLineTo(10.25f)
            horizontalLineTo(5.18f)
            quadToRelative(-0.2f, 0f, -0.39f, -0.08f)
            reflectiveQuadTo(4.45f, 9.95f)
            lineTo(2.2f, 7.7f)
            quadTo(1.9f, 7.4f, 1.9f, 7f)
            reflectiveQuadTo(2.2f, 6.3f)
            quadTo(2.93f, 5.57f, 4.15f, 5.24f)
            reflectiveQuadTo(6.4f, 4.9f)
            quadTo(7.08f, 4.9f, 7.71f, 5f)
            reflectiveQuadTo(9f, 5.38f)
            quadTo(9f, 4.8f, 9.4f, 4.4f)
            reflectiveQuadTo(10.38f, 4f)
            horizontalLineTo(19f)
            quadToRelative(0.83f, 0f, 1.41f, 0.59f)
            quadTo(21f, 5.18f, 21f, 6f)
            verticalLineTo(17f)
            quadToRelative(0f, 1.25f, -0.88f, 2.13f)
            reflectiveQuadTo(18f, 20f)
            horizontalLineTo(8f)
            close()
            moveToRelative(3f, -5f)
            horizontalLineToRelative(5f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(17f, 16f)
            verticalLineToRelative(1f)
            quadToRelative(0f, 0.43f, 0.29f, 0.71f)
            reflectiveQuadTo(18f, 18f)
            reflectiveQuadToRelative(0.71f, -0.29f)
            quadTo(19f, 17.43f, 19f, 17f)
            verticalLineTo(6f)
            horizontalLineTo(11f)
            verticalLineTo(6.6f)
            lineToRelative(5.73f, 5.73f)
            quadToRelative(0.22f, 0.22f, 0.27f, 0.51f)
            quadToRelative(0.05f, 0.29f, -0.07f, 0.56f)
            quadToRelative(-0.13f, 0.28f, -0.35f, 0.44f)
            reflectiveQuadTo(16f, 14f)
            quadToRelative(-0.2f, 0f, -0.39f, -0.09f)
            reflectiveQuadTo(15.3f, 13.7f)
            lineTo(12.75f, 11.15f)
            lineToRelative(-0.2f, 0.2f)
            quadTo(12.2f, 11.7f, 11.81f, 11.98f)
            reflectiveQuadTo(11f, 12.4f)
            verticalLineTo(15f)
            close()
            moveTo(5.6f, 8.25f)
            horizontalLineTo(6.9f)
            quadToRelative(0.42f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(7.9f, 9.25f)
            verticalLineTo(10.4f)
            quadToRelative(0.3f, 0.2f, 0.63f, 0.28f)
            reflectiveQuadTo(9.2f, 10.75f)
            quadToRelative(0.57f, 0f, 1.04f, -0.18f)
            reflectiveQuadTo(11.15f, 9.95f)
            lineToRelative(0.2f, -0.2f)
            lineTo(9.95f, 8.35f)
            quadTo(9.23f, 7.63f, 8.33f, 7.26f)
            reflectiveQuadTo(6.4f, 6.9f)
            quadTo(5.9f, 6.9f, 5.45f, 6.97f)
            reflectiveQuadTo(4.55f, 7.2f)
            lineTo(5.6f, 8.25f)
            close()
          }
        }
        .build()
    return _HistoryEdu!!
  }

private var _HistoryEdu: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.History: ImageVector
  get() {
    if (_History != null) {
      return _History!!
    }
    _History =
      ImageVector.Builder(
          name = "History",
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
            moveTo(12f, 21f)
            quadTo(8.85f, 21f, 6.43f, 19.09f)
            quadTo(4f, 17.18f, 3.28f, 14.2f)
            quadTo(3.18f, 13.83f, 3.43f, 13.51f)
            reflectiveQuadTo(4.1f, 13.15f)
            quadTo(4.5f, 13.1f, 4.83f, 13.3f)
            reflectiveQuadToRelative(0.45f, 0.6f)
            quadToRelative(0.6f, 2.25f, 2.47f, 3.68f)
            reflectiveQuadTo(12f, 19f)
            quadToRelative(2.93f, 0f, 4.96f, -2.04f)
            quadTo(19f, 14.93f, 19f, 12f)
            quadTo(19f, 9.07f, 16.96f, 7.04f)
            reflectiveQuadTo(12f, 5f)
            quadTo(10.28f, 5f, 8.78f, 5.8f)
            reflectiveQuadTo(6.25f, 8f)
            horizontalLineTo(8f)
            quadTo(8.43f, 8f, 8.71f, 8.29f)
            reflectiveQuadTo(9f, 9f)
            quadTo(9f, 9.42f, 8.71f, 9.71f)
            reflectiveQuadTo(8f, 10f)
            horizontalLineTo(4f)
            quadTo(3.58f, 10f, 3.29f, 9.71f)
            reflectiveQuadTo(3f, 9f)
            verticalLineTo(5f)
            quadTo(3f, 4.57f, 3.29f, 4.29f)
            reflectiveQuadTo(4f, 4f)
            reflectiveQuadTo(4.71f, 4.29f)
            reflectiveQuadTo(5f, 5f)
            verticalLineTo(6.35f)
            quadTo(6.28f, 4.75f, 8.11f, 3.88f)
            reflectiveQuadTo(12f, 3f)
            quadToRelative(1.88f, 0f, 3.51f, 0.71f)
            reflectiveQuadToRelative(2.85f, 1.93f)
            reflectiveQuadToRelative(1.93f, 2.85f)
            reflectiveQuadTo(21f, 12f)
            reflectiveQuadToRelative(-0.71f, 3.51f)
            reflectiveQuadToRelative(-1.93f, 2.85f)
            reflectiveQuadToRelative(-2.85f, 1.93f)
            reflectiveQuadTo(12f, 21f)
            close()
            moveToRelative(1f, -9.4f)
            lineToRelative(2.5f, 2.5f)
            quadToRelative(0.28f, 0.28f, 0.28f, 0.7f)
            quadToRelative(0f, 0.43f, -0.28f, 0.7f)
            reflectiveQuadToRelative(-0.7f, 0.28f)
            reflectiveQuadTo(14.1f, 15.5f)
            lineTo(11.3f, 12.7f)
            quadTo(11.15f, 12.55f, 11.08f, 12.36f)
            reflectiveQuadTo(11f, 11.98f)
            verticalLineTo(8f)
            quadTo(11f, 7.57f, 11.29f, 7.29f)
            reflectiveQuadTo(12f, 7f)
            reflectiveQuadToRelative(0.71f, 0.29f)
            reflectiveQuadTo(13f, 8f)
            verticalLineToRelative(3.6f)
            close()
          }
        }
        .build()
    return _History!!
  }

private var _History: ImageVector? = null

@Suppress("CheckReturnValue")
internal val LocalIcons.ExpandMore: ImageVector
  get() {
    if (_ExpandMore != null) {
      return _ExpandMore!!
    }
    _ExpandMore =
      ImageVector.Builder(
          name = "ExpandMore",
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
            moveTo(11.63f, 14.89f)
            quadTo(11.45f, 14.83f, 11.3f, 14.68f)
            lineTo(6.7f, 10.07f)
            quadTo(6.43f, 9.8f, 6.43f, 9.38f)
            reflectiveQuadTo(6.7f, 8.67f)
            reflectiveQuadTo(7.4f, 8.4f)
            reflectiveQuadTo(8.1f, 8.67f)
            lineToRelative(3.9f, 3.9f)
            lineToRelative(3.9f, -3.9f)
            quadTo(16.18f, 8.4f, 16.6f, 8.4f)
            reflectiveQuadToRelative(0.7f, 0.28f)
            reflectiveQuadToRelative(0.27f, 0.7f)
            reflectiveQuadToRelative(-0.27f, 0.7f)
            lineToRelative(-4.6f, 4.6f)
            quadToRelative(-0.15f, 0.15f, -0.33f, 0.21f)
            reflectiveQuadTo(12f, 14.95f)
            reflectiveQuadTo(11.63f, 14.89f)
            close()
          }
        }
        .build()
    return _ExpandMore!!
  }

private var _ExpandMore: ImageVector? = null
