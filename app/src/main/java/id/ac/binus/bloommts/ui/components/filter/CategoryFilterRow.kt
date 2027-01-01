package id.ac.binus.bloommts.ui.components.filter

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.components.chip.CategoryFilterChip
import id.ac.binus.bloommts.ui.components.icon.displayName
import id.ac.binus.bloommts.ui.components.scroll.HorizontalScrollArrow
import id.ac.binus.bloommts.ui.components.scroll.HorizontalScrollbar
import id.ac.binus.bloommts.ui.modifier.horizontalEdgeBlur
import id.ac.binus.bloommts.ui.modifier.recordBlurContent
import kotlinx.coroutines.launch

private val EdgeWidth = 52.dp
private val EdgeSpacing = 4.dp

private const val ScrollFraction = 0.7f
private const val ScrollDuration = 220

@Composable
fun CategoryFilterRow(
    selectedCategory: LearnCategory?,
    onCategorySelected: (LearnCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember {
        listOf<LearnCategory?>(null) + LearnCategory.entries
    }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val categoryLayer = rememberGraphicsLayer()

    var viewportCoordinates by remember {
        mutableStateOf<LayoutCoordinates?>(null)
    }

    val isRtl = LocalLayoutDirection.current ==
            LayoutDirection.Rtl

    val edgePadding = with(LocalDensity.current) {
        (EdgeWidth + EdgeSpacing).toPx()
    }

    val isScrollable = scrollState.viewportSize > 0 &&
            scrollState.maxValue > 0

    val showPreviousArrow = isScrollable &&
            scrollState.canScrollBackward

    val showNextArrow = isScrollable &&
            scrollState.canScrollForward

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    viewportCoordinates = it
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .recordBlurContent(categoryLayer)
                    .horizontalScroll(scrollState)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    var categoryCoordinates by remember(category) {
                        mutableStateOf<LayoutCoordinates?>(null)
                    }

                    CategoryFilterChip(
                        label = category?.displayName ?: "All",
                        selected = selectedCategory == category,
                        onClick = {
                            onCategorySelected(category)

                            val distance = calculateCategoryScrollDistance(
                                viewport = viewportCoordinates,
                                item = categoryCoordinates,
                                startPadding = if (showPreviousArrow) {
                                    edgePadding
                                } else {
                                    0f
                                },
                                endPadding = if (showNextArrow) {
                                    edgePadding
                                } else {
                                    0f
                                },
                                isRtl = isRtl
                            )

                            if (distance != 0f) {
                                coroutineScope.launch {
                                    scrollState.animateScrollBy(
                                        value = distance,
                                        animationSpec = tween(
                                            durationMillis = ScrollDuration
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier.onGloballyPositioned {
                            categoryCoordinates = it
                        }
                    )
                }
            }

            if (isScrollable) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .horizontalEdgeBlur(
                            layer = categoryLayer,
                            blurStart = showPreviousArrow,
                            blurEnd = showNextArrow,
                            edgeWidth = EdgeWidth
                        )
                )
            }

            if (showPreviousArrow) {
                HorizontalScrollArrow(
                    isPrevious = true,
                    contentDescription = "Previous categories",
                    edgeWidth = EdgeWidth,
                    onClick = {
                        coroutineScope.launch {
                            scrollState.scrollCategories(
                                forward = false
                            )
                        }
                    },
                    modifier = Modifier.align(
                        Alignment.CenterStart
                    )
                )
            }

            if (showNextArrow) {
                HorizontalScrollArrow(
                    isPrevious = false,
                    contentDescription = "Next categories",
                    edgeWidth = EdgeWidth,
                    onClick = {
                        coroutineScope.launch {
                            scrollState.scrollCategories(
                                forward = true
                            )
                        }
                    },
                    modifier = Modifier.align(
                        Alignment.CenterEnd
                    )
                )
            }
        }

        if (isScrollable) {
            HorizontalScrollbar(
                scrollState = scrollState
            )
        }
    }
}

private suspend fun ScrollState.scrollCategories(
    forward: Boolean
) {
    val distance = viewportSize * ScrollFraction

    animateScrollBy(
        value = if (forward) {
            distance
        } else {
            -distance
        }
    )
}

private fun calculateCategoryScrollDistance(
    viewport: LayoutCoordinates?,
    item: LayoutCoordinates?,
    startPadding: Float,
    endPadding: Float,
    isRtl: Boolean
): Float {
    if (
        viewport == null ||
        item == null ||
        !viewport.isAttached ||
        !item.isAttached
    ) {
        return 0f
    }

    val itemLeft = viewport.localPositionOf(
        sourceCoordinates = item,
        relativeToSource = Offset.Zero
    ).x

    val itemRight = itemLeft + item.size.width

    val leftLimit = if (isRtl) {
        endPadding
    } else {
        startPadding
    }

    val rightLimit = viewport.size.width - if (isRtl) {
        startPadding
    } else {
        endPadding
    }

    val distance = when {
        itemLeft < leftLimit -> itemLeft - leftLimit
        itemRight > rightLimit -> itemRight - rightLimit
        else -> 0f
    }

    return if (isRtl) -distance else distance
}