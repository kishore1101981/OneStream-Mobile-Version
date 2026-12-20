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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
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

internal enum class PhotoRevealStyle(val label: String) {
  ELASTIC_ZOOM("Elastic Zoom"),
  FLIP_3D_Y("3D Card Flip"),
  SWIRL_SPIN("Swirl Bloom"),
  SLIDE_DROP_BOUNCE("Drop & Tilt"),
  CURTAIN_UNFOLD("Iris Unfold"),
  GLASS_RISE("Glass Rise"),
}

internal fun pickNextRandomStyle(previous: PhotoRevealStyle?): PhotoRevealStyle {
  val candidates = PhotoRevealStyle.entries.filter { it != previous }
  return candidates[Random.nextInt(candidates.size)]
}

@Composable
internal fun DeveloperPhotoRevealOverlay(
  initialStyle: PhotoRevealStyle,
  onPickAnotherStyle: (PhotoRevealStyle) -> PhotoRevealStyle,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  var replaySeed by remember { mutableIntStateOf(0) }
  var activeStyle by remember { mutableIntStateOf(initialStyle.ordinal) }
  val style = PhotoRevealStyle.entries[activeStyle]

  val progress = remember(replaySeed) { Animatable(0f) }
  val scrimAlpha = remember(replaySeed) { Animatable(0f) }

  LaunchedEffect(replaySeed, activeStyle) {
    scrimAlpha.animateTo(1f, animationSpec = tween(220))
    progress.snapTo(0f)
    when (style) {
      PhotoRevealStyle.ELASTIC_ZOOM ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMediumLow),
        )
      PhotoRevealStyle.FLIP_3D_Y ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing),
        )
      PhotoRevealStyle.SWIRL_SPIN ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow),
        )
      PhotoRevealStyle.SLIDE_DROP_BOUNCE ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
        )
      PhotoRevealStyle.CURTAIN_UNFOLD ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        )
      PhotoRevealStyle.GLASS_RISE ->
        progress.animateTo(
          targetValue = 1f,
          animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        )
    }
  }

  val p = progress.value
  val backdropInteraction = remember { MutableInteractionSource() }
  val cardInteraction = remember { MutableInteractionSource() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.90f * scrimAlpha.value))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .clickable(
          interactionSource = backdropInteraction,
          indication = null,
          onClick = onDismiss,
        )
        .testTag("developer_photo_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 20.dp)
          .clickable(
            interactionSource = cardInteraction,
            indication = null,
            onClick = {},
          ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Subtle style badge showing which random animation played
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 5.dp),
      ) {
        Text(
          text = style.label,
          color = Color.White.copy(alpha = 0.92f),
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 0.8.sp,
        )
      }

      // Animated high-resolution portrait card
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
            .border(2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_developer_kishore),
          contentDescription = stringResource(R.string.easter_egg_developer_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(4f / 5f),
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

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier =
            Modifier.heightIn(min = 48.dp)
              .clip(CircleShape)
              .border(1.dp, Color.White.copy(alpha = 0.34f), CircleShape)
              .clickable {
                val next = onPickAnotherStyle(style)
                activeStyle = next.ordinal
                replaySeed += 1
              }
              .padding(horizontal = 18.dp, vertical = 10.dp)
              .testTag("developer_photo_shuffle_button"),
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
            text = stringResource(R.string.easter_egg_photo_replay),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
          )
        }

        Row(
          modifier =
            Modifier.heightIn(min = 48.dp)
              .clip(CircleShape)
              .background(Color.White)
              .clickable(onClick = onDismiss)
              .padding(horizontal = 20.dp, vertical = 10.dp)
              .testTag("developer_photo_close_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.easter_egg_close),
            color = Color.Black,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}
