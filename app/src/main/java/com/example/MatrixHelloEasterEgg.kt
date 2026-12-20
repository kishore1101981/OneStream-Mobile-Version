package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.random.Random
import kotlinx.coroutines.delay

private val MatrixFontFamily = FontFamily(Font(R.font.share_tech_mono, FontWeight.Normal))
private val AppleHelloFontFamily = FontFamily(Font(R.font.sacramento, FontWeight.Normal))

private val MatrixGlyphs =
  "01アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲンλΣΔΩ#*/:=+01"

private val MatrixSystemWords =
  listOf("ONESTREAM", "SYSTEM", "MATRIX", "SYNC", "READY", "ACCESS", "LINKED", "SECURE")

private class MatrixColumnState(
  var headRow: Float,
  var speedRowsPerSec: Float,
  var trailLength: Int,
  val glyphSeed: Int,
  val wordOverride: String?,
)

@Composable
internal fun MatrixHelloEasterEggDialog(
  installedVersion: String,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
        dismissOnBackPress = true,
        dismissOnClickOutside = false,
      ),
  ) {
    MatrixHelloEasterEggContent(
      installedVersion = installedVersion,
      onDismiss = onDismiss,
    )
  }
}

@Composable
private fun MatrixHelloEasterEggContent(
  installedVersion: String,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  var replayToken by remember { mutableIntStateOf(0) }
  var elapsedSec by remember(replayToken) { mutableFloatStateOf(0f) }
  var showHelloPhase by remember(replayToken) { mutableStateOf(false) }

  val rainAlpha = remember(replayToken) { Animatable(1f) }
  val helloWriteProgress = remember(replayToken) { Animatable(0f) }
  val helloMetaAlpha = remember(replayToken) { Animatable(0f) }

  LaunchedEffect(replayToken) {
    val startNanos = withFrameNanos { it }
    val rainDurationSec = 4.2f
    while (true) {
      val now = withFrameNanos { it }
      elapsedSec = (now - startNanos) / 1_000_000_000f
      if (elapsedSec >= rainDurationSec) break
    }
    showHelloPhase = true
    rainAlpha.animateTo(
      targetValue = 0f,
      animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
    )
    helloWriteProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
    )
    delay(180)
    helloMetaAlpha.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    )
  }

  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black)
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            if (showHelloPhase && helloMetaAlpha.value > 0.2f) {
              onDismiss()
            } else {
              onDismiss()
            }
          },
        )
        .testTag("matrix_hello_easter_egg"),
    contentAlignment = Alignment.Center,
  ) {
    // Phase 1: Pure white Matrix digital system text falling top-to-bottom
    if (rainAlpha.value > 0.01f) {
      MatrixWhiteRainCanvas(
        elapsedSec = elapsedSec,
        modifier = Modifier.fillMaxSize().alpha(rainAlpha.value),
      )

      // Subtle terminal status readout near the bottom during rain
      val statusText =
        if (elapsedSec < 2.2f) stringResource(R.string.easter_egg_status_init)
        else stringResource(R.string.easter_egg_status_link)
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(bottom = 36.dp)
            .alpha(rainAlpha.value)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.72f))
            .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape)
            .padding(horizontal = 18.dp, vertical = 8.dp),
      ) {
        Text(
          text = statusText,
          color = Color.White,
          fontFamily = MatrixFontFamily,
          fontSize = 13.sp,
          letterSpacing = 1.6.sp,
        )
      }
    }

    // Phase 2: Iconic Apple-style flowing cursive "hello" written left-to-right in pure white
    AnimatedVisibility(
      visible = showHelloPhase,
      enter = fadeIn(tween(420)),
      exit = fadeOut(tween(240)),
    ) {
      AppleStyleHelloGreeting(
        writeProgress = helloWriteProgress.value,
        metaAlpha = helloMetaAlpha.value,
        installedVersion = installedVersion,
        onReplay = { replayToken += 1 },
      )
    }
  }
}

@Composable
private fun MatrixWhiteRainCanvas(
  elapsedSec: Float,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val cellStyle =
    remember {
      TextStyle(
        fontFamily = MatrixFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = Color.White,
      )
    }

  val glyphLayouts =
    remember(textMeasurer, cellStyle) {
      val uniqueChars = buildSet {
        MatrixGlyphs.forEach { add(it) }
        MatrixSystemWords.forEach { word -> word.forEach { add(it) } }
      }
      uniqueChars.associateWith { ch ->
        textMeasurer.measure(
          text = ch.toString(),
          style = cellStyle,
          softWrap = false,
          maxLines = 1,
        )
      }
    }

  val columnSeeds =
    remember {
      val rng = Random(20261220)
      List(48) { idx ->
        MatrixColumnState(
          headRow = -rng.nextFloat() * 24f - 2f,
          speedRowsPerSec = 9f + rng.nextFloat() * 14f,
          trailLength = 10 + rng.nextInt(14),
          glyphSeed = rng.nextInt(10_000),
          wordOverride = if (idx % 5 == 0) MatrixSystemWords[idx % MatrixSystemWords.size] else null,
        )
      }
    }

  val flickerTick = (elapsedSec * 14f).toInt()

  Canvas(modifier = modifier.clipToBounds()) {
    val cellWidth = 22.dp.toPx()
    val cellHeight = 20.dp.toPx()
    val colCount = (size.width / cellWidth).toInt().coerceIn(8, columnSeeds.size)
    val maxRows = (size.height / cellHeight).toInt() + 2
    val horizontalOffset = (size.width - colCount * cellWidth) / 2f

    for (col in 0 until colCount) {
      val state = columnSeeds[col]
      val totalSpan = maxRows + state.trailLength + 6
      val headRow =
        ((state.headRow + elapsedSec * state.speedRowsPerSec) % totalSpan + totalSpan) % totalSpan -
          4f
      val headIdx = headRow.toInt()
      val x = horizontalOffset + col * cellWidth
      if (x < -cellWidth || x > size.width) continue

      for (tailOffset in 0 until state.trailLength) {
        val row = headIdx - tailOffset
        val y = row * cellHeight
        if (y < -cellHeight || y > size.height) continue

        val fade =
          if (tailOffset == 0) {
            1f
          } else {
            val t = 1f - (tailOffset.toFloat() / state.trailLength.toFloat())
            (t * t * 0.90f).coerceIn(0.05f, 0.90f)
          }

        val ch: Char =
          if (state.wordOverride != null && tailOffset < state.wordOverride.length) {
            val wordIdx = state.wordOverride.length - 1 - tailOffset
            state.wordOverride[wordIdx]
          } else {
            val hash =
              (state.glyphSeed * 31 + row * 17 + (if (tailOffset == 0) flickerTick * 13 else flickerTick / 2))
            val safeIdx = ((hash % MatrixGlyphs.length) + MatrixGlyphs.length) % MatrixGlyphs.length
            MatrixGlyphs[safeIdx]
          }

        // Extra luminous crisp white halo on the leading head character
        if (tailOffset == 0) {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(x + cellWidth * 0.42f, y + cellHeight * 0.48f),
                radius = cellWidth * 0.95f,
              ),
            center = Offset(x + cellWidth * 0.42f, y + cellHeight * 0.48f),
            radius = cellWidth * 0.95f,
          )
        }

        val layout = glyphLayouts[ch] ?: continue
        drawText(
          textLayoutResult = layout,
          color = Color.White.copy(alpha = fade),
          topLeft = Offset(x, y),
        )
      }
    }
  }
}

@Composable
private fun AppleStyleHelloGreeting(
  writeProgress: Float,
  metaAlpha: Float,
  installedVersion: String,
  onReplay: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "hello_breathe")
  val breatheAlpha by
    infinite.animateFloat(
      initialValue = 0.90f,
      targetValue = 1.0f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "hello_breathe_alpha",
    )

  val helloWord = stringResource(R.string.easter_egg_hello_word)

  Box(modifier = Modifier.fillMaxSize()) {
    // Centered cursive "hello" written left-to-right like an Apple new-iPhone setup greeting
    Box(
      modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Soft luminous glow underneath the revealed script
      Text(
        text = helloWord,
        color = Color.White.copy(alpha = 0.24f * breatheAlpha),
        fontFamily = AppleHelloFontFamily,
        fontSize = 118.sp,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        modifier =
          Modifier.drawWithContent {
            clipRect(right = size.width * writeProgress.coerceIn(0f, 1f)) {
              this@drawWithContent.drawContent()
            }
          },
      )

      // Crisp primary pure white "hello" handwriting reveal + moving soft pen-tip glint
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = helloWord,
          color = Color.White.copy(alpha = breatheAlpha),
          fontFamily = AppleHelloFontFamily,
          fontSize = 116.sp,
          fontWeight = FontWeight.Normal,
          maxLines = 1,
          modifier =
            Modifier.drawWithContent {
              val revealRight = size.width * writeProgress.coerceIn(0f, 1f)
              clipRect(right = revealRight) {
                this@drawWithContent.drawContent()
              }
              if (writeProgress in 0.02f..0.98f) {
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors = listOf(Color.White.copy(alpha = 0.75f), Color.Transparent),
                      center = Offset(revealRight, size.height * 0.56f),
                      radius = 28.dp.toPx(),
                    ),
                  center = Offset(revealRight, size.height * 0.56f),
                  radius = 28.dp.toPx(),
                )
              }
            },
        )
      }
    }

    // Subtle Apple-clean subtitle, replay trigger, and dismiss cue
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(bottom = 36.dp)
          .alpha(metaAlpha),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.easter_egg_subtitle, installedVersion),
        color = Color.White.copy(alpha = 0.72f),
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier =
            Modifier.heightIn(min = 48.dp)
              .clip(CircleShape)
              .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
              .clickable(onClick = onReplay)
              .padding(horizontal = 18.dp, vertical = 10.dp)
              .testTag("easter_egg_replay_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.easter_egg_replay),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
          )
        }
      }

      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.easter_egg_tap_close),
        color = Color.White.copy(alpha = 0.45f),
        fontSize = 12.sp,
      )
    }
  }
}
