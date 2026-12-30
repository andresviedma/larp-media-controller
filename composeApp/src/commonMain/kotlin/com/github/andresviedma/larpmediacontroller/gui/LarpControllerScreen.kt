@file:OptIn(ExperimentalFoundationApi::class)

package com.github.andresviedma.larpmediacontroller.gui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.BottomAppBar
import androidx.compose.material.Button
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.FabPosition
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.andresviedma.larpmediacontroller.LarpController
import com.github.andresviedma.larpmediacontroller.LarpScene
import com.github.andresviedma.larpmediacontroller.asyncLauncher
import com.github.andresviedma.larpmediacontroller.globalLarpScenePosition
import com.mikepenz.markdown.m2.Markdown
import korlibs.io.async.launch

@Composable
fun LarpControllerScreen(larpController: LarpController) {
    var scenePosition by remember { mutableStateOf(larpController.getFirstScenePosition()) }
    var scene by remember { mutableStateOf(larpController.getSceneInfo(scenePosition)) }
    var actionsBarVisible by remember { mutableStateOf(true) }
    var sceneSelectorExpanded by remember { mutableStateOf(false) }
    var menuDialogShown by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { larpController.larp.numberOfScenes })

    if (menuDialogShown) {
        DevicesDialog(larpController, onDismiss = { menuDialogShown = false })
    }

    MaterialTheme {
        val scaffoldState = rememberScaffoldState()
        Scaffold(
            modifier = Modifier.padding().focusable().onPreviewKeyEvent { true },
            scaffoldState = scaffoldState,
            topBar = {
                TopAppBar(
                    title = {
                        Box {
                            Text(
                                "${scene.number}. ${scene.title}",
                                fontSize = 16.sp,
                                modifier = Modifier.clickable { sceneSelectorExpanded = true },
                            )
                            DropdownMenu(
                                expanded = sceneSelectorExpanded,
                                onDismissRequest = { sceneSelectorExpanded = false },
                            ) {
                                larpController.larp.scenes.forEachIndexed { index, s ->
                                    DropdownMenuItem(
                                        onClick = {
                                            sceneSelectorExpanded = false
                                            asyncLauncher.launch { pagerState.scrollToPage(index) }
                                        }
                                    ) {
                                        Text("${s.number}. ${s.title}")
                                    }
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            enabled = scenePosition.hasPrevious,
                            onClick = {
                                asyncLauncher.launch {
                                    pagerState.scrollToPage(scenePosition.previous().number - 1)
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Previous")
                        }
                        IconButton(
                            enabled = scenePosition.hasNext,
                            onClick = {
                                asyncLauncher.launch {
                                    pagerState.scrollToPage(scenePosition.next().number - 1)
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Default.ArrowForward, contentDescription = "Next")
                        }
                    },
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        asyncLauncher.launch { larpController.runSceneSettings(scenePosition) }
                    }
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play scene")
                }
            },
            floatingActionButtonPosition = FabPosition.End,
            isFloatingActionButtonDocked = true,
            bottomBar = {
                BottomAppBar(
                    modifier = Modifier.height(64.dp),
                    cutoutShape = CircleShape,
                ) {
                    IconButton(onClick = { menuDialogShown = true }) {
                        Icon(Icons.Default.HomeIotDevice, contentDescription = "Devices")
                    }
                    IconButton(
                        onClick = {
                            asyncLauncher.launch { larpController.runPresetSettings("cutwarning") }
                        }
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Scene end warning")
                    }
                    IconButton(
                        onClick = {
                            asyncLauncher.launch { larpController.endOfScene() }
                        }
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "End of scene")
                    }
                    IconButton(
                        onClick = {
                            asyncLauncher.launch { larpController.reset() }
                        }
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Reset")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    MusicPlayerView(larpController)
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                Row(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                        if (page != scenePosition.number - 1) {
                            scenePosition = scenePosition.withValidPosition(page + 1)
                            scene = larpController.getSceneInfo(scenePosition)
                            globalLarpScenePosition = scenePosition
                        }
                        SceneDetailView(scene)
                    }
                    AnimatedVisibility(visible = actionsBarVisible) {
                        Column(
                            modifier = Modifier
                                .width(120.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            for ((actionKey, action) in scene.actions) {
                                Button(
                                    onClick = {
                                        asyncLauncher.launch { larpController.runSceneAction(scenePosition, actionKey) }
                                    },
                                    modifier = Modifier
                                        .widthIn(max = 112.dp)
                                        .padding(vertical = 4.dp),
                                ) {
                                    Text(
                                        text = action.text,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
                FloatingActionButton(
                    onClick = { actionsBarVisible = !actionsBarVisible },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp),
                ) {
                    Icon(
                        if (actionsBarVisible) Icons.AutoMirrored.Default.ArrowForward
                        else Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = if (actionsBarVisible) "Hide actions" else "Show actions",
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------

@Composable
fun SceneDetailView(scene: LarpScene) {
    Markdown(
        content = scene.description,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
    )
}
