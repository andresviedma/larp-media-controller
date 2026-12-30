package com.github.andresviedma.larpmediacontroller.gui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser

val Icons.Filled.Pause: ImageVector
    get() {
        if (_pause != null) {
            return _pause!!
        }
        _pause = materialIcon(name = "Filled.Pause") {
            materialPath {
                listOf(6.0f, 14.0f).forEach { x ->
                    moveTo(x, 5.0f)
                    verticalLineToRelative(14.0f)
                    horizontalLineToRelative(3.0f)
                    verticalLineToRelative(-14.0f)
                    horizontalLineToRelative(-3.0f)
                    close()
                }
            }
        }
        return _pause!!
    }

private var _pause: ImageVector? = null

val Icons.Filled.Stop: ImageVector
    get() {
        if (_stop != null) {
            return _stop!!
        }
        _stop = materialIcon(name = "Filled.Stop") {
            materialPath {
                moveTo(6.0f, 5.0f)
                verticalLineToRelative(14.0f)
                horizontalLineToRelative(11.0f)
                verticalLineToRelative(-14.0f)
                horizontalLineToRelative(-11.0f)
                close()
            }
        }
        return _stop!!
    }

private var _stop: ImageVector? = null

val Icons.Filled.MusicNote: ImageVector
    get() {
        if (_musicNote != null) return _musicNote!!
        _musicNote = materialIcon(name = "Filled.MusicNote") {
            materialPath {
                moveTo(12.0f, 3.0f)
                verticalLineToRelative(10.55f)
                curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2.0f, -0.55f)
                curveToRelative(-2.21f, 0.0f, -4.0f, 1.79f, -4.0f, 4.0f)
                reflectiveCurveToRelative(1.79f, 4.0f, 4.0f, 4.0f)
                reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
                verticalLineTo(7.0f)
                horizontalLineToRelative(4.0f)
                verticalLineTo(3.0f)
                horizontalLineToRelative(-6.0f)
                close()
            }
        }
        return _musicNote!!
    }

private var _musicNote: ImageVector? = null

val Icons.Filled.Tv: ImageVector
    get() {
        if (_tv != null) return _tv!!
        _tv = materialIcon(name = "Filled.Tv") {
            materialPath {
                moveTo(21.0f, 3.0f)
                horizontalLineTo(3.0f)
                curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                verticalLineToRelative(12.0f)
                curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                horizontalLineToRelative(5.0f)
                verticalLineToRelative(2.0f)
                horizontalLineToRelative(8.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineToRelative(5.0f)
                curveToRelative(1.1f, 0.0f, 1.99f, -0.9f, 1.99f, -2.0f)
                lineToRelative(0.01f, -12.0f)
                curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                close()
                moveTo(21.0f, 17.0f)
                horizontalLineTo(3.0f)
                verticalLineTo(5.0f)
                horizontalLineToRelative(18.0f)
                verticalLineToRelative(12.0f)
                close()
            }
        }
        return _tv!!
    }

private var _tv: ImageVector? = null

val Icons.Filled.VideoLibrary: ImageVector
    get() {
        if (_videoLibrary != null) return _videoLibrary!!
        _videoLibrary = materialIcon(name = "Filled.VideoLibrary") {
            materialPath {
                moveTo(4.0f, 6.0f)
                horizontalLineTo(2.0f)
                verticalLineToRelative(14.0f)
                curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                horizontalLineToRelative(14.0f)
                verticalLineToRelative(-2.0f)
                horizontalLineTo(4.0f)
                verticalLineTo(6.0f)
                close()
                moveTo(20.0f, 2.0f)
                horizontalLineTo(8.0f)
                curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                verticalLineToRelative(12.0f)
                curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                horizontalLineToRelative(12.0f)
                curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                verticalLineTo(4.0f)
                curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                close()
                moveTo(12.0f, 12.5f)
                verticalLineTo(5.5f)
                lineToRelative(5.0f, 3.5f)
                lineToRelative(-5.0f, 3.5f)
                close()
            }
        }
        return _videoLibrary!!
    }

private var _videoLibrary: ImageVector? = null

val Icons.Filled.Scene: ImageVector
    get() {
        if (_scene != null) return _scene!!
        _scene = materialIcon(name = "Filled.Scene") {
            addPath(
                pathData = PathParser().parsePathString(
                    "M20 22v-15q0-0.825-0.588-1.413T18 5h-1v1.3q0 0.3-0.2 0.5t-0.5 0.2H10.7q-0.35 0-0.562-0.375t-0.037-0.725l1.9-4.1q0.175-0.375 0.512-0.588T13.3 1h2.3q0.6 0 1 0.45t0.4 1.05v0.5h1q1.65 0 2.825 1.175t1.175 2.825v15h-2ZM12.7 5h2.3v-2h-1.4l-0.9 2ZM5 22q-1.275 0-2.138-0.863T2 19v-2.5q0-0.825 0.55-1.538t1.45-0.863v-2.1q0-0.825 0.588-1.413T6 10h8q0.825 0 1.413 0.588T16 12v2.1q0.9 0.15 1.45 0.825t0.55 1.575v2.5q0 1.275-0.863 2.138T15 22H5Zm1-10v2.5q0.45 0.375 0.725 0.887t0.275 1.113v0.5h6v-0.5q0-0.6 0.275-1.113t0.725-0.887v-2.5H6Zm-1 8h10q0.45 0 0.725-0.312t0.275-0.688v-2.5q0-0.225-0.138-0.362T15.5 16q-0.225 0-0.362 0.138T15 16.5v2.5H5v-2.5q0-0.225-0.138-0.362T4.5 16q-0.225 0-0.362 0.138T4 16.5v2.5q0 0.375 0.275 0.688t0.725 0.312Zm8-3H7h6ZM6 12h8-8Zm-1 8h10-10Z"
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        return _scene!!
    }

private var _scene: ImageVector? = null
