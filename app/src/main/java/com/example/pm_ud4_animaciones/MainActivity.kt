package com.example.pm_ud4_animaciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.pm_ud4_animaciones.ui.theme.PM_UD4_AnimacionesTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PM_UD4_AnimacionesTheme {
              Scaffold() {
                  val modifier = Modifier.padding(it)
                  Animations(modifier)
              }
            }
        }
    }
}


enum class CardState { Small, Big }

@Preview(showBackground = true)
@Composable
fun Animations(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()


    Column (modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
    ) {
        // -----------    Animation_AnimatedVisibility   -------------------
        var visible by remember { mutableStateOf(true) }


        Column (horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
            Text("AnimatedVisibility...")
            Button(onClick = { visible = !visible }) {
                Text("Mostrar / Ocultar")
            }

            AnimatedVisibility(visible = visible) {
                Box(
                    Modifier
                        .size(60.dp)
                        .background(Color.Green)
                )
            }
        }


        // -----------    Animation_animateColorAsState   -------------------
        var active by remember { mutableStateOf(false) }

        val bgColor by animateColorAsState(
            if (active) Color.Green else Color.Cyan
        )

        HorizontalDivider(Modifier.padding(5.dp))
        Text("animateColorAsState...")

        Column(
            modifier = Modifier
                .size(60.dp)
                .background(bgColor)
                .clickable { active = !active }
        ) {
            Text(text = if (active) "Active" else "Inactive")
        }

        // -----------    Animation_animateContentSize   -------------------
        var expanded by remember { mutableStateOf(false) }

        HorizontalDivider(Modifier.padding(5.dp))
        Text("animateContentSize...")

        Box(
            modifier = Modifier
                .size(if (expanded) 60.dp else 30.dp)
                .animateContentSize()
                .background(Color.Cyan)
                .clickable { expanded = !expanded }
        ) {
            Text(text = if (expanded) "Expanded" else "Not Expanded")
        }

        // -----------    Animation_animateIntOffsetAsState   -------------------
        var moved by remember { mutableStateOf(false) }

        val offset by animateIntOffsetAsState(
            if (moved) IntOffset(200, 0) else IntOffset(0, 0)
        )

        HorizontalDivider(Modifier.padding(5.dp))
        Text("animateIntOffsetAsState...")

        Box(
            modifier = Modifier
                .offset { offset }
                .size(60.dp)
                .background(Color.Magenta)
                .clickable { moved = !moved }
        )

        // -----------    Animation_AnimatedContent   -------------------
        var showText by remember { mutableStateOf(true) }

        HorizontalDivider(Modifier.padding(5.dp))
        Text("AnimatedContent...")

        Button(onClick = { showText = !showText }) {
            Text("Mostrar / Ocultar")
        }

        AnimatedContent(targetState = showText) { state ->
            if (state)
                Text("Hola Compose")
            else
                Box(Modifier.size(60.dp).background(Color.Gray))
        }

// -----------    Animation_rememberInfiniteTransition   -------------------
        val infinite = rememberInfiniteTransition()

        HorizontalDivider(Modifier.padding(5.dp))
        Text("rememberInfiniteTransition...")

        val rotation by infinite.animateFloat(
            0f, 360f,
            animationSpec = infiniteRepeatable(
                tween(1000),
                RepeatMode.Restart
            )
        )

        Box(
            Modifier
                .size(60.dp)
                .graphicsLayer { rotationZ = rotation }
                .background(Color.Yellow)
        )

// -----------    Animation_Animatable   -------------------
        val alpha = remember { Animatable(0f) }

        HorizontalDivider(Modifier.padding(5.dp))
        Text("Animatable...")

        LaunchedEffect(Unit) {
            // Espera a que Compose dibuje el primer frame
            yield()
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 8000,
                    easing = FastOutSlowInEasing
                )
            )
        }

        Box(
            modifier = Modifier
                .size(60.dp)
                .graphicsLayer { this.alpha = alpha.value }
                .background(Color.Green)
        )

        // -----------    Animation_Multipes   -------------------

        var state by remember { mutableStateOf(CardState.Small) }

        val transition = updateTransition(
            targetState = state,
            label = "CardTransition"
        )

        HorizontalDivider(Modifier.padding(5.dp))
        Text("Animación múltiple...")

        // Animación del tamaño
        val size by transition.animateDp(label = "size") {
            if (it == CardState.Small) 30.dp else 60.dp
        }

        // Animación de la opacidad del texto
        val alphaMultiple by transition.animateFloat(label = "alpha") {
            if (it == CardState.Small) 0.3f else 1f
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {

            Box(
                modifier = Modifier
                    .size(size)
                    .background(Color.Magenta)
                    .clickable {
                        state = if (state == CardState.Small)
                            CardState.Big
                        else
                            CardState.Small
                    }
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Texto animado",
                modifier = Modifier.graphicsLayer { this.alpha = alphaMultiple }
            )
        }

    }
}
