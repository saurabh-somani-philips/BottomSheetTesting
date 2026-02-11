package com.example.bottomsheettesting

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class BottomSheetValue {
    Hidden,
    PartiallyExpanded,
    Expanded
}

class CustomBottomSheetState(
    initialValue: BottomSheetValue = BottomSheetValue.Hidden,
    val skipPartiallyExpanded: Boolean = false
) {
    var currentValue by mutableStateOf(initialValue)
        private set
    
    var targetValue by mutableStateOf(initialValue)
        private set
    
    internal var offsetPx by mutableFloatStateOf(0f)
    
    internal var partiallyExpandedOffsetPx = 0f
    internal var expandedOffsetPx = 0f
    internal var hiddenOffsetPx = 0f
    
    suspend fun show() {
        animateTo(if (skipPartiallyExpanded) BottomSheetValue.Expanded else BottomSheetValue.PartiallyExpanded)
    }
    
    suspend fun hide() {
        animateTo(BottomSheetValue.Hidden)
    }
    
    suspend fun expand() {
        animateTo(BottomSheetValue.Expanded)
    }
    
    internal suspend fun animateTo(target: BottomSheetValue) {
        targetValue = target
        val targetOffset = when (target) {
            BottomSheetValue.Hidden -> hiddenOffsetPx
            BottomSheetValue.PartiallyExpanded -> partiallyExpandedOffsetPx
            BottomSheetValue.Expanded -> expandedOffsetPx
        }
        
        animate(
            initialValue = offsetPx,
            targetValue = targetOffset,
            animationSpec = SpringSpec()
        ) { value, _ ->
            offsetPx = value
        }
        
        currentValue = target
    }
    
    internal fun snapTo(offset: Float) {
        val closest = when {
            skipPartiallyExpanded -> {
                if (offset < (expandedOffsetPx + hiddenOffsetPx) / 2) {
                    BottomSheetValue.Expanded
                } else {
                    BottomSheetValue.Hidden
                }
            }
            offset < (expandedOffsetPx + partiallyExpandedOffsetPx) / 2 -> {
                BottomSheetValue.Expanded
            }
            offset < (partiallyExpandedOffsetPx + hiddenOffsetPx) / 2 -> {
                BottomSheetValue.PartiallyExpanded
            }
            else -> {
                BottomSheetValue.Hidden
            }
        }
        targetValue = closest
    }
}

@Composable
fun rememberCustomBottomSheetState(
    initialValue: BottomSheetValue = BottomSheetValue.Hidden,
    skipPartiallyExpanded: Boolean = false
): CustomBottomSheetState {
    return remember {
        CustomBottomSheetState(initialValue, skipPartiallyExpanded)
    }
}

@Composable
fun CustomBottomSheet(
    sheetState: CustomBottomSheetState,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetContent: @Composable BoxScope.() -> Unit,
    containerColor: Color = Color.White,
    scrimColor: Color = Color.Black.copy(alpha = 0.32f),
    partialExpandedHeight: Dp = 400.dp,
    respectStatusBar: Boolean = true,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    
    val screenHeightDp = configuration.screenHeightDp.dp
    val statusBarPadding = if (respectStatusBar) {
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    } else {
        0.dp
    }
    
    val screenHeightPx = with(density) { screenHeightDp.toPx() }
    val statusBarPx = with(density) { statusBarPadding.toPx() }
    val partialExpandedPx = with(density) { (screenHeightDp - partialExpandedHeight).toPx() }
    
    // Set anchors
    LaunchedEffect(screenHeightPx, statusBarPx, partialExpandedPx) {
        sheetState.hiddenOffsetPx = screenHeightPx
        sheetState.partiallyExpandedOffsetPx = partialExpandedPx
        sheetState.expandedOffsetPx = statusBarPx
        
        if (sheetState.currentValue != BottomSheetValue.Hidden) {
            sheetState.offsetPx = when (sheetState.currentValue) {
                BottomSheetValue.Hidden -> screenHeightPx
                BottomSheetValue.PartiallyExpanded -> partialExpandedPx
                BottomSheetValue.Expanded -> statusBarPx
            }
        } else {
            sheetState.offsetPx = screenHeightPx
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background content
        content()
        
        // Scrim
        if (sheetState.currentValue != BottomSheetValue.Hidden || sheetState.offsetPx < screenHeightPx) {
            val scrimAlpha = 1f - (sheetState.offsetPx / screenHeightPx)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = scrimAlpha * scrimColor.alpha))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    onDismissRequest()
                                    sheetState.hide()
                                }
                            }
                        ) { _, _ -> }
                    }
            )
        }
        
        // Bottom Sheet
        Box(
            modifier = modifier
                .fillMaxSize()
                .offset { IntOffset(0, sheetState.offsetPx.roundToInt()) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeightDp - statusBarPadding)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(containerColor)
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    scope.launch {
                                        sheetState.snapTo(sheetState.offsetPx)
                                        sheetState.animateTo(sheetState.targetValue)
                                        if (sheetState.targetValue == BottomSheetValue.Hidden) {
                                            onDismissRequest()
                                        }
                                    }
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    val newOffset = (sheetState.offsetPx + dragAmount).coerceIn(
                                        sheetState.expandedOffsetPx,
                                        sheetState.hiddenOffsetPx
                                    )
                                    sheetState.offsetPx = newOffset
                                }
                            )
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(4.dp)
                            .background(
                                color = Color.Black.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
                
                // Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    sheetContent()
                }
            }
        }
    }
}
