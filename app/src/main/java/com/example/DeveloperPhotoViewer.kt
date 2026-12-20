package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

internal enum class PhotoRevealStyle {
  ELASTIC_ZOOM,
  FLIP_3D_Y,
  SWIRL_SPIN,
  SLIDE_DROP_BOUNCE,
  CURTAIN_UNFOLD,
  GLASS_RISE,
}

internal val DeveloperScenePhotos: List<Int> =
  listOf(
    R.drawable.dev_scene_skyline_1797783465999,
    R.drawable.dev_scene_mountain_shades_1797783877581,
    R.drawable.dev_scene_tokyo_shades_1797783876728,
    R.drawable.dev_scene_paris_shades_1797783877359,
    R.drawable.dev_scene_coast_shades_1797783878133,
    R.drawable.dev_scene_library_1797783498773,
    R.drawable.dev_scene_rooftop_shades_1797783909388,
    R.drawable.dev_scene_studio_shades_1797783910395,
    R.drawable.dev_scene_cafe_1797783528406,
    R.drawable.dev_scene_garden_shades_1797783909902,
    R.drawable.dev_scene_jet_shades_1797783911328,
    R.drawable.dev_scene_monochrome_1797783530887,
  )

internal fun pickNextRandomStyle(previous: PhotoRevealStyle?): PhotoRevealStyle {
  val candidates = PhotoRevealStyle.entries.filter { it != previous }
  return candidates[Random.nextInt(candidates.size)]
}

internal fun pickNextRandomSceneIndex(previous: Int?): Int {
  val indices = DeveloperScenePhotos.indices.filter { it != previous }
  return indices[Random.nextInt(indices.size)]
}

@Composable
internal fun DeveloperPhotoRevealOverlay(
  initialStyle: PhotoRevealStyle,
  onPickAnotherStyle: (PhotoRevealStyle) -> PhotoRevealStyle,
  onDismiss: () -> Unit,
  onCloseAll: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  var replaySeed by remember { mutableIntStateOf(0) }
  var activeStyle by remember { mutableIntStateOf(initialStyle.ordinal) }
  var activeSceneIndex by remember { mutableIntStateOf(pickNextRandomSceneIndex(null)) }
  val style = PhotoRevealStyle.entries[activeStyle]
  val sceneRes = DeveloperScenePhotos[activeSceneIndex]

  val progress = remember(replaySeed) { Animatable(0f) }
  val scrimAlpha = remember(replaySeed) { Animatable(0f) }

  val showAnotherRandomScene: () -> Unit = {
    val nextStyle = onPickAnotherStyle(style)
    activeStyle = nextStyle.ordinal
    activeSceneIndex = pickNextRandomSceneIndex(activeSceneIndex)
    replaySeed += 1
  }

  LaunchedEffect(replaySeed, activeStyle) {
    scrimAlpha.animateTo(1f, animationSpec = tween(380))
    progress.snapTo(0f)
    when (style) {
      PhotoRevealStyle.ELASTIC_ZOOM ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessVeryLow),
        )
      PhotoRevealStyle.FLIP_3D_Y ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
        )
      PhotoRevealStyle.SWIRL_SPIN ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
        )
      PhotoRevealStyle.SLIDE_DROP_BOUNCE ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessVeryLow),
        )
      PhotoRevealStyle.CURTAIN_UNFOLD ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        )
      PhotoRevealStyle.GLASS_RISE ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        )
    }
  }

  val p = progress.value
  val backdropInteraction = remember { MutableInteractionSource() }
  val cardInteraction = remember { MutableInteractionSource() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.92f * scrimAlpha.value))
        .clickable(
          interactionSource = backdropInteraction,
          indication = null,
          onClick = onDismiss,
        )
        .testTag("developer_photo_overlay"),
  ) {
    // Centered AI portrait scene card (tap photo to reveal another random AI scene)
    Column(
      modifier =
        Modifier.align(Alignment.Center)
          .fillMaxWidth()
          .padding(horizontal = 28.dp, vertical = 24.dp)
          .clickable(
            interactionSource = cardInteraction,
            indication = null,
            onClick = {},
          ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 330.dp)
            .graphicsLayer {
              cameraDistance = 14f * density
              when (style) {
                PhotoRevealStyle.ELASTIC_ZOOM -> {
                  val s = 0.20f + 0.80f * p
                  scaleX = s
                  scaleY = s
                  alpha = p.coerceIn(0f, 1f)
                }
                PhotoRevealStyle.FLIP_3D_Y -> {
                  rotationY = 180f * (1f - p)
                  val s = 0.72f + 0.28f * p
                  scaleX = s
                  scaleY = s
                  alpha = (p * 1.4f).coerceIn(0f, 1f)
                }
                PhotoRevealStyle.SWIRL_SPIN -> {
                  rotationZ = -360f * (1f - p)
                  val s = 0.24f + 0.76f * p
                  scaleX = s
                  scaleY = s
                  alpha = (p * 1.3f).coerceIn(0f, 1f)
                }
                PhotoRevealStyle.SLIDE_DROP_BOUNCE -> {
                  translationY = -720f * (1f - p)
                  rotationZ = -14f * (1f - p)
                  alpha = (p * 1.5f).coerceIn(0f, 1f)
                }
                PhotoRevealStyle.CURTAIN_UNFOLD -> {
                  scaleX = (0.04f + 0.96f * p).coerceAtLeast(0.04f)
                  scaleY = 0.88f + 0.12f * p
                  alpha = (p * 1.25f).coerceIn(0f, 1f)
                }
                PhotoRevealStyle.GLASS_RISE -> {
                  translationY = 640f * (1f - p)
                  rotationX = 36f * (1f - p)
                  val s = 0.86f + 0.14f * p
                  scaleX = s
                  scaleY = s
                  alpha = (p * 1.35f).coerceIn(0f, 1f)
                }
              }
            }
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0E1B2A))
            .border(2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
            .clickable(onClick = showAnotherRandomScene),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = sceneRes),
          contentDescription = stringResource(R.string.easter_egg_developer_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f),
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = stringResource(R.string.easter_egg_developer_name),
          color = Color.White,
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = stringResource(R.string.easter_egg_linkedin_display),
          color = Color.White.copy(alpha = 0.65f),
          fontSize = 12.sp,
        )
      }
    }

    // Top-right vertical icon controls: Close (exits straight to main window) & Next random AI scene
    Column(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .statusBarsPadding()
          .padding(top = 16.dp, end = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      IconButton(
        onClick = onCloseAll,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .testTag("developer_photo_close_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.easter_egg_close),
          tint = Color.Black,
          modifier = Modifier.size(22.dp),
        )
      }

      IconButton(
        onClick = showAnotherRandomScene,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
            .testTag("developer_photo_shuffle_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = stringResource(R.string.easter_egg_photo_replay),
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
