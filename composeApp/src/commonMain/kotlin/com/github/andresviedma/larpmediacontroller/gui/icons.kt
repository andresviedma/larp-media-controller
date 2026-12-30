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

val Icons.Filled.HomeIotDevice: ImageVector
    get() {
        if (_homeIotDevice != null) return _homeIotDevice!!
        _homeIotDevice = materialIcon(name = "Filled.HomeIotDevice") {
            addPath(
                pathData = PathParser().parsePathString(
                    "M5.525 18q1.05 0 1.775-0.725t0.725-1.775q0-0.6-0.275-1.175t-0.825-0.925l-0.9-0.6v-6.3q0-0.225-0.1375-0.3625T5.525 6q-0.225 0-0.3625 0.1375T5.025 6.5v6.3l-0.9 0.6q-0.55 0.375-0.825 0.925t-0.275 1.175q0 1.05 0.725 1.775t1.775 0.725Zm0 2q-1.875 0-3.1875-1.3T1.025 15.5q0-1.2 0.55-2.15t1.45-1.55v-5.3q0-1.05 0.725-1.775t1.775-0.725q1.05 0 1.775 0.725t0.725 1.775v5.3q0.9 0.6 1.45 1.55t0.55 2.15q0 1.875-1.3125 3.1875T5.525 20Zm8.175-5q-1.2-0.825-1.95-2.125t-0.75-2.875q0-2.5 1.75-4.25t4.25-1.75q2.5 0 4.25 1.75t1.75 4.25q0 1.575-0.75 2.875t-1.95 2.125H13.7Zm0.7-2h5.3q0.675-0.6 0.9875-1.35t0.3125-1.65q0-1.65-1.175-2.825t-2.825-1.175q-1.65 0-2.825 1.175t-1.175 2.825q0 0.9 0.3625 1.65t1.0375 1.35Zm2.6 7q-0.6 0-1.05-0.45t-0.45-1.05h3q0 0.6-0.45 1.05t-1.05 0.45Zm-3-2v-2h6v2H14ZM5.525 15.5Zm11.475-6Z"
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        return _homeIotDevice!!
    }

private var _homeIotDevice: ImageVector? = null

val Icons.Filled.ModeOffOn: ImageVector
    get() {
        if (_modeOffOn != null) return _modeOffOn!!
        _modeOffOn = materialIcon(name = "Filled.ModeOffOn") {
            addPath(
                pathData = PathParser().parsePathString(
                    "M11.2875 11.7125Q11 11.425 11 11v-8q0-0.425 0.2875-0.7125T12 2q0.425 0 0.7125 0.2875T13 3v8q0 0.425-0.2875 0.7125T12 12q-0.425 0-0.7125-0.2875Zm-2.8 8.575q-1.6375-0.7125-2.85-1.925t-1.925-2.85Q3 13.875 3 12q0-1.525 0.5-2.9625T4.95 6.4q0.275-0.35 0.7-0.3375t0.75 0.3375q0.275 0.275 0.25 0.675t-0.275 0.75q-0.675 0.9-1.025 1.975t-0.35 2.2q0 2.925 2.0375 4.9625T12 19q2.925 0 4.9625-2.0375T19 12q0-1.15-0.3375-2.2375T17.6 7.775q-0.25-0.325-0.275-0.7125t0.25-0.6625q0.3-0.3 0.725-0.3125t0.7 0.3125q0.975 1.2 1.4875 2.625T21 12q0 1.875-0.7125 3.5125t-1.925 2.85q-1.2125 1.2125-2.85 1.925T12 21q-1.875 0-3.5125-0.7125Z"
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        return _modeOffOn!!
    }

private var _modeOffOn: ImageVector? = null

val Icons.Filled.ActionKey: ImageVector
    get() {
        if (_actionKey != null) return _actionKey!!
        _actionKey = materialIcon(name = "Filled.ActionKey") {
            addPath(
                pathData = PathParser().parsePathString(
                    "M21.6 23 18.525 19.95q-0.45 0.275-0.9625 0.4125T16.5 20.5q-1.65 0-2.825-1.175t-1.175-2.825q0-1.65 1.175-2.825t2.825-1.175q1.65 0 2.825 1.175t1.175 2.825q0 0.575-0.15 1.0875T19.925 18.55L23 21.6l-1.4 1.4ZM5.5 20.5q-1.65 0-2.825-1.175T1.5 16.5q0-1.65 1.175-2.825t2.825-1.175q1.65 0 2.825 1.175t1.175 2.825q0 1.65-1.175 2.825t-2.825 1.175Zm0-2q0.825 0 1.4125-0.5875T7.5 16.5q0-0.825-0.5875-1.4125T5.5 14.5q-0.825 0-1.4125 0.5875T3.5 16.5q0 0.825 0.5875 1.4125T5.5 18.5Zm11 0q0.825 0 1.4125-0.5875T18.5 16.5q0-0.825-0.5875-1.4125T16.5 14.5q-0.825 0-1.4125 0.5875T14.5 16.5q0 0.825 0.5875 1.4125T16.5 18.5ZM5.5 9.5q-1.65 0-2.825-1.175T1.5 5.5q0-1.65 1.175-2.825t2.825-1.175q1.65 0 2.825 1.175t1.175 2.825q0 1.65-1.175 2.825t-2.825 1.175Zm11 0q-1.65 0-2.825-1.175t-1.175-2.825q0-1.65 1.175-2.825t2.825-1.175q1.65 0 2.825 1.175t1.175 2.825q0 1.65-1.175 2.825t-2.825 1.175Zm-11-2q0.825 0 1.4125-0.5875T7.5 5.5q0-0.825-0.5875-1.4125T5.5 3.5q-0.825 0-1.4125 0.5875T3.5 5.5q0 0.825 0.5875 1.4125T5.5 7.5Zm11 0q0.825 0 1.4125-0.5875T18.5 5.5q0-0.825-0.5875-1.4125T16.5 3.5q-0.825 0-1.4125 0.5875T14.5 5.5q0 0.825 0.5875 1.4125T16.5 7.5ZM5.5 16.5Zm0-11Zm11 0Z"
                ).toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        return _actionKey!!
    }

private var _actionKey: ImageVector? = null
