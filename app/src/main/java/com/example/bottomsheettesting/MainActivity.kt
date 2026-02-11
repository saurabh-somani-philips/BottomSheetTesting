package com.example.bottomsheettesting

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.bottomsheettesting.ui.theme.BottomSheetTestingTheme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BottomSheetTestingTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    var showBottomSheet by remember { mutableStateOf(true) }

                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding(),
                        containerColor = Color.Red
                    ) { innerPadding ->
                        Greeting(
                            modifier = Modifier.padding(innerPadding),
                            navBarPadding = 0.dp
                        )
                    }

                    if (showBottomSheet) {
                        val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        
                        // Get full physical screen height using maximumWindowMetrics
                        val context = LocalContext.current
                        val density = LocalDensity.current

                        val screenHeight = fullScreenHeightDp()
                        val maxBottomSheetHeight = screenHeight - statusBarPadding
//                        val maxBottomSheetHeight = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
//                            val windowManager = context.getSystemService(android.view.WindowManager::class.java)
//                            val currentMetrics = windowManager.currentWindowMetrics
//                            val maxMetrics = windowManager.maximumWindowMetrics
//
//                            val currentHeight = with(density) { currentMetrics.bounds.height().toDp() }
//                            val maxHeight = with(density) { maxMetrics.bounds.height().toDp() }
//
//                            Log.d("@@", "currentWindowMetrics height = $currentHeight")
//                            Log.d("@@", "maximumWindowMetrics height = $maxHeight")
//
//                            // If current and max are the same, manufacturer includes system bars in metrics (Pixel)
//                            // Subtract status bar to stop just below it
//                            // If different, manufacturer excludes system bars (Huawei)
//                            // Add status bar to reach just below it
//                            if (currentHeight == maxHeight) {
//                                maxHeight - statusBarPadding  // Pixel: 952 - 52 = 900dp
//                            } else {
//                                maxHeight + statusBarPadding  // Huawei: 755 + 25 = 780dp
//                            }
//                        } else {
//                            @Suppress("DEPRECATION")
//                            val displayMetrics = context.resources.displayMetrics
//                            with(density) { displayMetrics.heightPixels.toDp() }
//                        }

                        Log.d("@@", "maxBottomSheetHeight = $maxBottomSheetHeight")
                        Log.d("@@", "navBarPadding = $navBarPadding, statusBarPadding = $statusBarPadding")
                        Log.d("@@", "Device: ${Build.MANUFACTURER} ${Build.MODEL}")

                        ModalBottomSheet(
                            sheetState = rememberModalBottomSheetState(
                                skipPartiallyExpanded = true,
                                confirmValueChange = { false }
                            ),
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding(),
//                                .padding(top = statusBarPadding),
                            onDismissRequest = { showBottomSheet = false },
//                            windowInsets = WindowInsets(0),
                            properties = ModalBottomSheetProperties(
                                shouldDismissOnBackPress = false
                            ),
                            contentWindowInsets = { WindowInsets(0.dp) }
                        ) {
                            Greeting(modifier = Modifier, navBarPadding = navBarPadding)
                        }
                    }

//                    val customSheetState = rememberCustomBottomSheetState(
//                        initialValue = if (showBottomSheet) BottomSheetValue.PartiallyExpanded else BottomSheetValue.Hidden,
//                        skipPartiallyExpanded = false
//                    )
//
//                    LaunchedEffect(showBottomSheet) {
//                        if (showBottomSheet) {
//                            customSheetState.show()
//                        } else {
//                            customSheetState.hide()
//                        }
//                    }
//
//                    CustomBottomSheet(
//                        sheetState = customSheetState,
//                        onDismissRequest = { showBottomSheet = false },
//                        containerColor = Color.Yellow,
//                        partialExpandedHeight = 400.dp,
//                        respectStatusBar = true,
//                        sheetContent = {
//                            Greeting(modifier = Modifier, navBarPadding = navBarPadding)
//                        }
//                    ) {
//                        // Background content (empty, already have Scaffold above)
//                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier, navBarPadding: Dp) {
    Log.d("@@", "Greeting: navBarPadding = $navBarPadding")
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = navBarPadding)
    ) {
        Text(
            text = getText(),
//            modifier = modifier
//                .verticalScroll(rememberScrollState())
//                .padding(bottom = navBarPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BottomSheetTestingTheme {
        Greeting(navBarPadding = 0.dp)
    }
}

private fun getText() = """
    The sky shifted colors as the morning sun rose. A gentle breeze crossed the empty field. Birds called out from distant trees. The air smelled faintly of warm soil. A small stream whispered over smooth stones. Leaves trembled with soft anticipation. Clouds drifted without urgency. A cat stretched on a sunlit porch. Dewdrops clung to tall grass. A wooden gate creaked slightly open. The horizon glowed with pale gold. A distant train sounded its horn. Shadows retreated from the hills. A fox watched quietly from a ridge. The world felt unhurried. The road remained still and empty. A forgotten sign leaned toward the ditch. Wildflowers dotted the roadside. The air shimmered faintly with heat. A branch cracked somewhere unseen. Time seemed to pause. A rabbit darted across the path. Dust lifted in a tiny swirl. A gentle hum filled the landscape. The trees swayed in agreement. A small insect buzzed by curiously. A faint echo rolled through the valley. Everything seemed quietly alive. A dog barked from a farmhouse. The wind shifted direction. A soft rustle whispered through shrubs. The mountains stood calm and ancient. A wooden barn door rattled lightly. Sunlight warmed the old stone walls. A crow flew overhead lazily. A forgotten tire leaned against a shed. The air carried distant laughter. A tractor rumbled far away. Clouds gathered near the hills. A single raindrop touched the earth. The scent of moisture spread quickly. Thunder murmured in the distance. The birds paused their songs. A cool wind swept over the field. The first drops of rain began to fall. The ground welcomed the water. A puddle formed near the fence. The storm gained confidence. Lightning flickered behind dark clouds. A sheet of rain crossed the valley. The sky rumbled with deep tones. The fields glistened under rainfall. A horse trotted toward shelter. The trees bent under the weight of wind. Water raced down the hillside. The old gate clattered again. A bucket rolled across the yard. The air vibrated with the storm’s power. A sudden chill spread through the field. The storm peaked in intensity. The world blurred under heavy rain. A loud crack of thunder shook the barn. The lights in the farmhouse flickered. The storm began to tire. Rain eased into a gentle patter. The wind softened gradually. The clouds started to drift apart. A soft glow returned to the horizon. Fresh scents filled the air. The birds cautiously resumed singing. Water dripped steadily from branches. The puddles reflected the sky. A rainbow emerged faintly. The sun peeked through broken clouds. The valley brightened again. The soil steamed with warmth. The animals ventured out slowly. The stream carried new ripples. A butterfly fluttered above wet leaves. The world felt renewed. A soft calm settled over everything. The breeze grew warmer. The remaining clouds drifted away. The hills shone with color. A sense of quiet triumph lingered. The path dried under sunlight. Shadows grew long once more. A cool evening approached. Crickets began their chorus. The stars waited behind the fading sky. A lantern flickered on a porch. Night wrapped gently around the valley. The world exhaled into darkness. A final breeze crossed the field. The day ended with peaceful stillness.
""".trimIndent()

@Composable
private fun getNavBarHeight(): Dp {
    // Use this function only if navigationBarsPadding() is not working.
    val view = LocalView.current
    val density = LocalDensity.current

    return with(density) {
        val insets = ViewCompat.getRootWindowInsets(view)
        val navBarInsets = insets?.getInsets(WindowInsetsCompat.Type.navigationBars())
        (navBarInsets?.bottom ?: 0).toDp()
    }
}

@Composable
private fun fullScreenHeightDp(): Dp {
    val context = LocalContext.current
    val activity = context.findActivity()
    val density = LocalDensity.current

    val heightPx = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = activity?.windowManager?.currentWindowMetrics
            metrics?.bounds?.height()
        } else {
            @Suppress("DEPRECATION")
            val dm = DisplayMetrics()
            activity?.windowManager?.defaultDisplay?.getRealMetrics(dm)
            dm.heightPixels
        }
    } ?: 0

    return with(density) { heightPx.toDp() }
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}