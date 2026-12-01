package com.example.animationdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.animationdemo.ui.ExpandableCard
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                AnimationDemoScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationDemoScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Module 13: Compose Animations", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExpandableCard(
                title = "1. Spring Physics (animateFloatAsState)",
                description = "The dropdown arrow uses spring(DampingRatioMediumBouncy), simulating real-world physical momentum and natural bounce when rotating between 0° and 180°."
            )

            ExpandableCard(
                title = "2. Layout Size Recalculation (animateContentSize)",
                description = "Unlike legacy Android View animations that only stretch pixels visually, animateContentSize() recalculates actual layout bounds every frame, smoothly pushing sibling cards below it."
            )

            ExpandableCard(
                title = "3. Combined Transitions (AnimatedVisibility)",
                description = "AnimatedVisibility pairs fadeIn() + expandVertically() on entry and fadeOut() + shrinkVertically() on exit, unmounting the composable from the UI tree once collapsed."
            )
            VisibilityDemo()

            CounterDemo()

            ShrinkGrowBox()

            TransitionDemo(state = ScreenState.Idle)

            SpinningSquare()

            DragReleaseDemo()
        }
    }
}

@Composable
fun VisibilityDemo() {
    var isVisible by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = { isVisible = !isVisible }) {
            Text("Toggle Box")
        }
        Spacer(modifier = Modifier.height(16.dp))
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(durationMillis = 500)
            ) + fadeIn(animationSpec = tween(durationMillis = 300)),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth }
            ) + fadeOut()
            ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.Magenta)
            )
        }
    }
}

@Composable
fun CounterDemo() {
    var count by remember { mutableStateOf(0) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(onClick = { count-- }) { Text("-") }
        AnimatedContent(
            targetState = count,
            label = "CounterAnimation"
        ) { targetCount ->
            Text(
                text = "$targetCount",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Button(onClick = { count++ }) { Text("+") }
    }
}

@Composable
fun ShrinkGrowBox() {
    var isExpanded by remember { mutableStateOf(false) }

    val color by animateColorAsState(
        targetValue = if (isExpanded) Color.Green else Color.Blue,
        animationSpec = tween(durationMillis = 500),
        label = "BoxColor"
    )
    val size by animateDpAsState(
        targetValue = if (isExpanded) 200.dp else 100.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "BoxSize"
    )

    Box(
        modifier = Modifier
            .size(size)
            .background(color)
            .clickable { isExpanded = !isExpanded }
    )
}

enum class ScreenState { Idle, Active }

@Composable
fun TransitionDemo(state: ScreenState) {
    val transition = updateTransition(targetState = state, label =
        "StateTransition")

    val width by transition.animateDp(label = "Width") { s ->
        if (s == ScreenState.Idle) 150.dp else 300.dp
    }
    val alpha by transition.animateFloat(label = "Alpha") { s ->
        if (s == ScreenState.Idle) 0.5f else 1.0f
    }

    Box(modifier = Modifier.size(width, 100.dp).graphicsLayer { this.alpha = alpha }
        .background(Color.Yellow))
}

@Composable
fun SpinningSquare() {
    val infiniteTransition = rememberInfiniteTransition(label = "Spinner")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    Box(
        modifier = Modifier
            .size(80.dp)
            .graphicsLayer { rotationZ = rotation }
            .background(Color.Red)
    )
}

@Composable
fun DragReleaseDemo() {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { _, dragAmount ->
                        scope.launch { offsetX.snapTo(offsetX.value +
                                dragAmount.x) }
                    },
                    onDragEnd = {
                        scope.launch {
                            offsetX.animateTo(0f, spring(stiffness =
                                Spring.StiffnessMedium))
                        }
                    }
                )
            }
            .size(80.dp).background(Color.Green, CircleShape)
    )
}

//@Composable
//fun FlippableCreditCard() {
//    var isBackVisible by remember { mutableStateOf(false) }
//    val rotation by animateFloatAsState(
//        targetValue = if (isBackVisible) 180f else 0f,
//        animationSpec = tween(durationMillis = 600, easing =
//            FastOutSlowInEasing),
//        label = "CardRotation"
//    )
//
//    Card(
//        modifier = Modifier
//            .size(width = 300.dp, height = 180.dp)
//            .clickable { isBackVisible = !isBackVisible }
//            .graphicsLayer {
//                rotationY = rotation
//                cameraDistance = 12 * density // Fixes 3D perspective
//                stretching
//            },
//        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
//    ) {
//        if (rotation <= 90f) {
//            CardFrontContent()
//        } else {
//            // Counter-rotate back content so text isn't mirrored
//            Box(Modifier.graphicsLayer { rotationY = 180f }) {
//                CardBackContent()
//            }
//        }
//    }
//}