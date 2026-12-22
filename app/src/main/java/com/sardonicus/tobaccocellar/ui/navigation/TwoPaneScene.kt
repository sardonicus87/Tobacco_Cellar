package com.sardonicus.tobaccocellar.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.sardonicus.tobaccocellar.R
import com.sardonicus.tobaccocellar.data.LocalCellarApplication
import com.sardonicus.tobaccocellar.ui.composables.GlowBox
import com.sardonicus.tobaccocellar.ui.composables.GlowColor
import com.sardonicus.tobaccocellar.ui.composables.GlowSize
import com.sardonicus.tobaccocellar.ui.theme.LocalCustomColors
import com.sardonicus.tobaccocellar.ui.utilities.DeviceCorners
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlin.time.Duration.Companion.milliseconds

data class TwoPaneScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val interceptBack: Boolean,
    val mainEntry: NavEntry<T>,
    val secondEntry: NavEntry<T>,
    val fullBackStack: List<NavEntry<T>>,
    val onBack: () -> Unit,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(mainEntry, secondEntry)
    override val metadata: Map<String, Any> = emptyMap()

    override val content: @Composable (() -> Unit) = {
        val window = LocalWindowInfo.current
        val filterViewModel = LocalCellarApplication.current.filterViewModel

        val expandedWidth = remember(window.containerDpSize) { window.containerDpSize.width / 2 }
        var initialComposition = remember { mutableStateOf(true) }
        val secondExpanded by filterViewModel.savedExpanded.collectAsState()
        var showButton = remember { mutableStateOf(!secondExpanded) }
        var longDelay = remember { mutableStateOf(true) }
        val focusManager = LocalFocusManager.current
        var mainFocus = remember { mutableStateOf(false) }
        var secondFocus = remember { mutableStateOf(false) }

        BackHandler(enabled = interceptBack, onBack = onBack)
        BackHandler(!secondExpanded) { longDelay.value = false; filterViewModel.saveExpandedState(true) }
        BackHandler(mainFocus.value || secondFocus.value) { focusManager.clearFocus() }

        val paneWidth = animateDpAsState(if (secondExpanded) expandedWidth else 32.dp, tween(300))

        val atEdge = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding() <= 0.dp
        val rightPadding = remember(atEdge) { derivedStateOf { if (atEdge) maxOf(12.dp, DeviceCorners.topRight) else 12.dp } }
        val buttonOffsetTop = animateDpAsState(if (secondExpanded) 12.dp else 0.dp, tween(300))
        val buttonOffsetEnd = animateDpAsState(if (secondExpanded) rightPadding.value else 0.dp, tween(300))

        LaunchedEffect(showButton.value, secondExpanded) {
            if (showButton.value && secondExpanded) {
                snapshotFlow { paneWidth.value }.first { it >= expandedWidth }
                if (longDelay.value) { delay(3000.milliseconds) }
                showButton.value = false
                longDelay.value = true
            }
            if (!showButton.value && !secondExpanded) { showButton.value = true }
        }

        LaunchedEffect(secondEntry.contentKey) {
            if (!secondExpanded && !initialComposition.value) {
                longDelay.value = false; filterViewModel.saveExpandedState(true)
            }
        }

        val mainPaneState = remember { SeekableTransitionState(mainEntry) }
        val secondPaneState = remember { SeekableTransitionState(secondEntry) }
        val mainTransition = rememberTransition(mainPaneState)
        val secondTransition = rememberTransition(secondPaneState)

        LaunchedEffect(mainEntry.contentKey, secondEntry.contentKey) {
            yield()
            if (initialComposition.value) {
                mainPaneState.snapTo(mainEntry)
                secondPaneState.snapTo(secondEntry)
                delay(50.milliseconds)
                initialComposition.value = false
            } else {
                launch {
                    if (mainPaneState.currentState.contentKey != mainEntry.contentKey) mainPaneState.animateTo(mainEntry)
                    else mainPaneState.snapTo(mainEntry)
                }
                launch {
                    if (secondPaneState.currentState.contentKey != secondEntry.contentKey) secondPaneState.animateTo(secondEntry)
                    else secondPaneState.snapTo(secondEntry)
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                PaneContainer(
                    transition = mainTransition,
                    fullBackStack = fullBackStack,
                    isMain = true,
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { mainFocus.value = it.hasFocus }
                        .pointerInput(secondFocus.value) {
                            if (secondFocus.value) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                                    focusManager.clearFocus(); down.consume()
                                }
                            }
                        }
                )

                PaneContainer(
                    transition = secondTransition,
                    fullBackStack = fullBackStack,
                    isMain = false,
                    modifier = Modifier
                        .width(paneWidth.value)
                        .graphicsLayer { clip = true }
                        .onFocusChanged { secondFocus.value = it.hasFocus }
                        .pointerInput(mainFocus.value, secondExpanded) {
                            awaitEachGesture {
                                val down = awaitFirstDown(pass = PointerEventPass.Initial)

                                if (mainFocus.value) { focusManager.clearFocus(); down.consume() }

                                if (secondExpanded && !down.isConsumed) {
                                    awaitFirstDown(pass = PointerEventPass.Final)
                                    val up =
                                        withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                                            waitForUpOrCancellation(pass = PointerEventPass.Final) }
                                    if (up != null && !up.isConsumed) {
                                        showButton.value = true; up.consume()
                                    }
                                }
                            }
                        },
                    expandedWidth = expandedWidth
                )
            }

            AnimatedVisibility(
                visible = showButton.value,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(BiasAlignment(1f, -1f))
                    .offset { IntOffset(-buttonOffsetEnd.value.roundToPx(), buttonOffsetTop.value.roundToPx()) }
            ) {
                TwoPaneButton(
                    secondExpanded = secondExpanded,
                    toggleSecondPane = {
                        if (!secondExpanded)  longDelay.value = false
                        filterViewModel.saveExpandedState(!secondExpanded)
                    }
                )
            }
        }
    }

    companion object { const val PANE_TYPE = "PaneType" }
}


@Composable
fun <T : Any> rememberTwoPaneStrategy(enabled: Boolean, interceptBack: Boolean): TwoPaneStrategy<T> {
    return remember(enabled, interceptBack) { TwoPaneStrategy(enabled, interceptBack) }
}


class TwoPaneStrategy<T : Any>(
    private val enabled: Boolean,
    private val interceptBack: Boolean
) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (!enabled) return null

        val mainEntry = entries.findLast { it.metadata[TwoPaneScene.PANE_TYPE] == PaneType.MAIN } ?: return null
        val secondEntry = entries.findLast { it.metadata[TwoPaneScene.PANE_TYPE] == PaneType.SECOND } ?: return null
        if (mainEntry.contentKey == secondEntry.contentKey) return null

        val previousEntries = entries.filter { it.contentKey != mainEntry.contentKey && it.contentKey != secondEntry.contentKey }

        return TwoPaneScene(
            key = 0,
            previousEntries = previousEntries,
            interceptBack = interceptBack,
            mainEntry = mainEntry,
            secondEntry = secondEntry,
            fullBackStack = entries,
            onBack = this.onBack,
        )
    }
}


@Composable
private fun <T : Any> PaneContainer(
    transition: Transition<NavEntry<T>>,
    fullBackStack: List<NavEntry<T>>,
    isMain: Boolean,
    modifier: Modifier = Modifier,
    expandedWidth: Dp = 0.dp,
) {
    val contentTransform =
        (transition.targetState.metadata["transitionSpec"] as? ContentTransform) ?:
        (transition.currentState.metadata["popTransitionSpec"] as? ContentTransform) ?:
        (fadeIn(tween(500)) togetherWith fadeOut(tween(500)))

    val isDeparture = fullBackStack.none { it.contentKey.toString().substringBefore('(') == transition.currentState.contentKey.toString().substringBefore('(') }
    var previousStack by remember { mutableStateOf(fullBackStack) }
    val isBack = remember(fullBackStack) {
        val back = isBack(previousStack, fullBackStack)
        previousStack = fullBackStack
        back
    }

    val targetZIndex = if (isBack || isDeparture) -1f else 1f

    val contentModifier = if (isMain) modifier else {
        modifier.layout { measurable, constraints ->
            val widthPx = expandedWidth.roundToPx()
            val placeable = measurable.measure(constraints.copy(maxWidth = widthPx, minWidth = widthPx))
            layout(constraints.maxWidth, constraints.maxHeight) { placeable.placeRelative(0, 0) }
        }
    }

    Column(contentModifier) {
        if (!isMain) {
            GlowBox(
                color = GlowColor(Color.Black.copy(alpha = .15f)),
                size = GlowSize(start = 4.dp)
            ) { PaneContent(transition, contentTransform, targetZIndex) }
        }
        else { PaneContent(transition, contentTransform, targetZIndex) }
    }
}

@Composable
private fun <T : Any> PaneContent(
    transition: Transition<NavEntry<T>>,
    transform: ContentTransform,
    zIndex: Float
) {
    transition.AnimatedContent(
        contentKey = { it.contentKey },
        transitionSpec = {
            ContentTransform(
                targetContentEnter = transform.targetContentEnter,
                initialContentExit = transform.initialContentExit,
                targetContentZIndex = zIndex
            )
        }
    ) { it.Content() }
}


@Composable
private fun TwoPaneButton(
    secondExpanded: Boolean,
    toggleSecondPane: () -> Unit,
    modifier: Modifier = Modifier
) {
    val screenHeight = LocalWindowInfo.current.containerDpSize.height

    val buttonHeight = animateDpAsState(if (secondExpanded) 32.dp else screenHeight, tween(300))
    val buttonAlpha = animateFloatAsState(if (secondExpanded) .6f else 1f, tween(300))
    val buttonCorner = animateDpAsState(if (secondExpanded) 8.dp else 0.dp, tween(300))
    val borderAlpha = animateFloatAsState(if (secondExpanded) .3f else 0f, tween(300))
    val buttonColor = animateColorAsState(if (secondExpanded) LocalCustomColors.current.whiteBlack else MaterialTheme.colorScheme.background)

    Box(
        modifier = modifier
            .width(32.dp)
            .height(buttonHeight.value)
            .background(buttonColor.value.copy(alpha = buttonAlpha.value), RoundedCornerShape(buttonCorner.value))
            .border(
                1.dp,
                LocalCustomColors.current.whiteBlackInverted.copy(alpha = borderAlpha.value),
                RoundedCornerShape(buttonCorner.value)
            )
            .clickable(indication = null, interactionSource = null) { toggleSecondPane() },
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = !secondExpanded,
            enter = fadeIn(tween(300)) + expandVertically(tween(300), Alignment.CenterVertically),
            exit = fadeOut(tween(300)) + shrinkVertically(tween(300), Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.CenterStart)
        ) {
            GlowBox(
                color = GlowColor(end = LocalCustomColors.current.whiteBlackInverted.copy(alpha = .15f)),
                size = GlowSize(end = 4.dp),
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.fillMaxSize(),
            ) { Spacer(Modifier.width(32.dp)) }
        }
        AnimatedContent(
            targetState = if (secondExpanded) R.drawable.arrow_right else R.drawable.arrow_left,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
        ) {
            Icon(
                painter = painterResource(id = it),
                contentDescription = null,
                tint = LocalCustomColors.current.whiteBlackInverted.copy(alpha = buttonAlpha.value)
            )
        }
    }
}


private fun <T : Any> isBack(
    oldBackStack: List<T>,
    newBackStack: List<T>
): Boolean {
    // crash prevention in case something goes wrong
    if (oldBackStack.isEmpty() || newBackStack.isEmpty()) return false

    // entire stack replaced
    if (oldBackStack.first() != newBackStack.first()) return false
    // navigated
    if (newBackStack.size > oldBackStack.size) return false

    val divergingIndex = newBackStack.indices.firstOrNull { index -> newBackStack[index] != oldBackStack[index] }
    // if newBackStack never diverged from oldBackStack, then it is a clean subset of the oldStack
    // and is a pop
    return divergingIndex == null && newBackStack.size != oldBackStack.size
}