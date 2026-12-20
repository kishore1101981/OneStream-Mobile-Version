package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.OneStreamTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FullScreenUpdatePage(
  installedVersion: String,
  update: ReleaseUpdateInfo,
  isDownloadingUpdate: Boolean,
  downloadedBytes: Long,
  totalUpdateBytes: Long,
  updateDownloadError: String?,
  onDownloadClick: () -> Unit,
  onBrowserClick: () -> Unit,
  onDismiss: () -> Unit,
) {
  val hostView = LocalView.current
  DisposableEffect(isDownloadingUpdate) {
    hostView.keepScreenOn = isDownloadingUpdate
    onDispose { hostView.keepScreenOn = false }
  }

  BackHandler(enabled = !isDownloadingUpdate) { onDismiss() }

  val mono = LocalMonoTokens.current
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  val hasError = !isDownloadingUpdate && updateDownloadError != null
  val hasTotal = totalUpdateBytes > 0L
  val rawFraction =
    if (hasTotal) (downloadedBytes.toFloat() / totalUpdateBytes.toFloat()).coerceIn(0f, 1f) else 0f
  val animatedFraction by
    animateFloatAsState(
      targetValue = rawFraction,
      animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
      label = "download_fraction",
    )
  val progressPercent = (animatedFraction * 100f).toInt().coerceIn(0, 100)

  val fallbackNote = stringResource(R.string.update_whats_new_fallback)
  val releaseBullets =
    remember(update.releaseNotes, fallbackNote) {
      parseReleaseNotes(update.releaseNotes).ifEmpty { listOf(fallbackNote) }
    }

  val activeStage = if (isDownloadingUpdate) 1 else 0
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)

  val stageTitle =
    when {
      isDownloadingUpdate -> stringResource(R.string.update_screen_title_downloading)
      hasError -> stringResource(R.string.update_screen_title_error)
      else -> stringResource(R.string.update_screen_title_available)
    }

  val stageSubtitle =
    when {
      isDownloadingUpdate -> stringResource(R.string.update_screen_subtitle_downloading)
      hasError -> stringResource(R.string.update_screen_subtitle_error)
      else -> stringResource(R.string.update_screen_subtitle_available)
    }

  AppAmbientBackdrop(
    modifier = Modifier.fillMaxSize().testTag("update_fullscreen_screen"),
  ) {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        OneStreamTopBar(
          installedVersion = installedVersion,
          subtitle = stringResource(R.string.update_screen_eyebrow),
          showVersionPill = false,
          onVersionClick = {},
        )
      },
      bottomBar = {
        Surface(
          color = mono.backdrop,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            HorizontalDivider(color = mono.borderSubtle)
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 520.dp)
                  .padding(horizontal = 24.dp, vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = onDownloadClick,
                enabled = !isDownloadingUpdate,
                shape = controlShape,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = primary,
                    contentColor = onPrimary,
                    disabledContainerColor = mono.disabledButtonBg,
                    disabledContentColor = mono.disabledButtonContent,
                  ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("update_download_button"),
              ) {
                if (isDownloadingUpdate) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = stringResource(R.string.update_cta_downloading),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                } else {
                  if (hasError) {
                    Icon(
                      imageVector = Icons.Filled.Refresh,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                  }
                  Text(
                    text =
                      stringResource(
                        if (hasError) R.string.update_cta_retry else R.string.update_cta_now
                      ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                TextButton(
                  onClick = onDismiss,
                  enabled = !isDownloadingUpdate,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("update_later_button"),
                ) {
                  Text(
                    text = stringResource(R.string.update_cta_not_now),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                  )
                }
                TextButton(
                  onClick = onBrowserClick,
                  enabled = !isDownloadingUpdate,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("update_browser_button"),
                ) {
                  Text(
                    text = stringResource(R.string.update_cta_browser),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                  )
                }
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 24.dp, vertical = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          // Eyebrow pill
          Row(
            modifier =
              Modifier.clip(controlShape)
                .background(mono.cardMutedSurface)
                .border(width = 1.dp, color = mono.border, shape = controlShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(primary))
            Text(
              text = stringResource(R.string.update_screen_eyebrow),
              style =
                MaterialTheme.typography.labelSmall.copy(
                  letterSpacing = 1.4.sp,
                  fontWeight = FontWeight.Bold,
                ),
              color = primary,
            )
          }

          // Hero monochrome animated ring around centered OneStream glass logo
          UpgradeHeroOrb(
            isDownloading = isDownloadingUpdate,
            hasError = hasError,
            determinate = hasTotal,
            progress = animatedFraction,
            progressPercent = progressPercent,
          )

          // Animated headline & subtitle
          AnimatedContent(
            targetState = stageTitle to stageSubtitle,
            transitionSpec = {
              (fadeIn(tween(260)) + slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 4 }) togetherWith
                fadeOut(tween(180))
            },
            label = "upgrade_header",
          ) { (title, subtitle) ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
              )
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
            }
          }

          // Version transition & metadata pills
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            MetadataPill(
              text = stringResource(R.string.update_current_to_new, installedVersion, update.tagName),
              emphasize = true,
            )
            if (update.apkSizeBytes > 0L) {
              val sizeMb = update.apkSizeBytes / (1024f * 1024f)
              MetadataPill(text = stringResource(R.string.update_size_mb, sizeMb))
            }
            if (update.publishedAt.isNotBlank()) {
              MetadataPill(text = stringResource(R.string.update_published_label, update.publishedAt))
            }
          }

          // 3-step upgrade tracker
          UpgradeStepTracker(activeStage = activeStage)

          // Live download card
          AnimatedVisibility(
            visible = isDownloadingUpdate,
            enter = fadeIn(tween(220)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(),
          ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text =
                      if (hasTotal) {
                        val dlMb = downloadedBytes / (1024f * 1024f)
                        val totalMb = totalUpdateBytes / (1024f * 1024f)
                        stringResource(R.string.update_downloaded_stats, dlMb, totalMb)
                      } else {
                        stringResource(R.string.update_dialog_downloading)
                      },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (hasTotal) {
                    Text(
                      text = stringResource(R.string.update_progress_percent, progressPercent),
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                      color = primary,
                    )
                  }
                }
                if (hasTotal) {
                  LinearProgressIndicator(
                    progress = { animatedFraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = primary,
                    trackColor = mono.borderSubtle,
                    strokeCap = StrokeCap.Round,
                  )
                } else {
                  LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = primary,
                    trackColor = mono.borderSubtle,
                    strokeCap = StrokeCap.Round,
                  )
                }
              }
            }
          }

          // Error card
          AnimatedVisibility(
            visible = hasError,
            enter = fadeIn(tween(220)) + expandVertically(),
            exit = fadeOut(tween(180)) + shrinkVertically(),
          ) {
            updateDownloadError?.let { errorMsg ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(controlShape)
                    .background(mono.cardMutedSurface)
                    .border(width = 1.5.dp, color = primary, shape = controlShape)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Warning,
                  contentDescription = null,
                  tint = primary,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = stringResource(R.string.update_download_failed, errorMsg),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }
            }
          }

          // What's new card
          GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = stringResource(R.string.update_whats_new_header),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              HorizontalDivider(color = mono.borderSubtle)
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                releaseBullets.forEach { bullet ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.padding(top = 7.dp)
                          .size(5.dp)
                          .clip(CircleShape)
                          .background(primary)
                    )
                    Text(
                      text = bullet,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun UpgradeHeroOrb(
  isDownloading: Boolean,
  hasError: Boolean,
  determinate: Boolean,
  progress: Float,
  progressPercent: Int,
) {
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  val muted = MaterialTheme.colorScheme.onSurfaceVariant
  val mono = LocalMonoTokens.current
  val ringColors = listOf(primary, muted.copy(alpha = 0.65f), mono.border, primary)

  val infinite = rememberInfiniteTransition(label = "upgrade_orb")
  val rotation by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(animation = tween(2400, easing = LinearEasing)),
      label = "ring_rotation",
    )
  val counterRotation by
    infinite.animateFloat(
      initialValue = 360f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(animation = tween(4200, easing = LinearEasing)),
      label = "outer_halo_rotation",
    )
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.07f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_glow",
    )

  Box(
    modifier = Modifier.size(164.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val baseGlowRadius = (size.minDimension / 2f) * pulseScale
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(primary.copy(alpha = if (isDownloading) 0.14f else 0.09f), Color.Transparent),
            center = center,
            radius = baseGlowRadius,
          ),
        center = center,
        radius = baseGlowRadius,
      )

      // Subtle counter-rotating segmented outer halo
      val haloInset = 8.dp.toPx()
      val haloSize = Size(size.width - haloInset * 2, size.height - haloInset * 2)
      if (!hasError) {
        rotate(degrees = counterRotation, pivot = center) {
          repeat(4) { idx ->
            drawArc(
              color = primary.copy(alpha = if (idx % 2 == 0) 0.36f else 0.16f),
              startAngle = idx * 90f + 10f,
              sweepAngle = 52f,
              useCenter = false,
              topLeft = Offset(haloInset, haloInset),
              size = haloSize,
              style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
          }
        }
      }

      // Main ring around glass logo
      val ringInset = 20.dp.toPx()
      val ringSize = Size(size.width - ringInset * 2, size.height - ringInset * 2)
      val strokePx = 5.5.dp.toPx()

      drawArc(
        color = mono.borderSubtle,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(ringInset, ringInset),
        size = ringSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      when {
        hasError -> {
          drawArc(
            color = primary,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(ringInset, ringInset),
            size = ringSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )
        }
        isDownloading && determinate -> {
          val sweepBrush = Brush.sweepGradient(colors = ringColors, center = center)
          rotate(degrees = -90f, pivot = center) {
            drawArc(
              brush = sweepBrush,
              startAngle = 0f,
              sweepAngle = (progress * 360f).coerceAtLeast(10f),
              useCenter = false,
              topLeft = Offset(ringInset, ringInset),
              size = ringSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
        else -> {
          val sweepBrush = Brush.sweepGradient(colors = ringColors, center = center)
          rotate(degrees = rotation, pivot = center) {
            drawArc(
              brush = sweepBrush,
              startAngle = 0f,
              sweepAngle = if (isDownloading) 270f else 310f,
              useCenter = false,
              topLeft = Offset(ringInset, ringInset),
              size = ringSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
      }
    }

    OneStreamGlassLogo(size = 74.dp, cornerRadius = 18.dp)

    if (isDownloading && determinate) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(bottom = 2.dp)
            .clip(CircleShape)
            .background(primary)
            .border(1.5.dp, onPrimary, CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
      ) {
        Text(
          text = stringResource(R.string.update_progress_percent, progressPercent),
          color = onPrimary,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun MetadataPill(
  text: String,
  emphasize: Boolean = false,
) {
  val mono = LocalMonoTokens.current
  val shape = RoundedCornerShape(mono.controlCornerRadius)
  val bg = if (emphasize) MaterialTheme.colorScheme.primary else mono.cardMutedSurface
  val border = if (emphasize) MaterialTheme.colorScheme.primary else mono.border
  val contentColor =
    if (emphasize) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    modifier =
      Modifier.clip(shape)
        .background(bg)
        .border(width = 1.dp, color = border, shape = shape)
        .padding(horizontal = 12.dp, vertical = 5.dp),
  ) {
    Text(
      text = text,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Medium
        ),
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun UpgradeStepTracker(activeStage: Int) {
  val mono = LocalMonoTokens.current
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  val labels =
    listOf(
      stringResource(R.string.update_step_ready),
      stringResource(R.string.update_step_download),
      stringResource(R.string.update_step_install),
    )

  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    labels.forEachIndexed { index, label ->
      val isCompleted = index < activeStage
      val isActive = index == activeStage
      val dotColor by
        animateColorAsState(
          targetValue = if (isCompleted || isActive) primary else mono.cardMutedSurface,
          label = "step_dot_$index",
        )
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(
          modifier =
            Modifier.size(24.dp)
              .clip(CircleShape)
              .background(dotColor)
              .border(1.dp, if (isCompleted || isActive) primary else mono.border, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (isCompleted) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = null,
              tint = onPrimary,
              modifier = Modifier.size(14.dp),
            )
          } else {
            Text(
              text = "${index + 1}",
              color = if (isActive) onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
        Text(
          text = label,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (isActive || isCompleted) FontWeight.SemiBold else FontWeight.Normal
            ),
          color =
            if (isActive || isCompleted) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }

      if (index < labels.lastIndex) {
        val lineActive = index < activeStage
        Box(
          modifier =
            Modifier.weight(1f)
              .padding(bottom = 16.dp, start = 6.dp, end = 6.dp)
              .height(2.dp)
              .clip(CircleShape)
              .background(if (lineActive) primary else mono.border)
        )
      }
    }
  }
}

private fun parseReleaseNotes(rawNotes: String): List<String> {
  if (rawNotes.isBlank()) return emptyList()
  return rawNotes
    .lineSequence()
    .map { line ->
      line.trim()
        .replace(Regex("^#+\\s*"), "")
        .replace(Regex("^[-*•]\\s+"), "")
        .replace("**", "")
        .replace("`", "")
        .trim()
    }
    .filter { it.isNotBlank() && !it.startsWith("---") }
    .take(12)
    .toList()
}

@Preview(showBackground = true)
@Composable
private fun FullScreenUpdatePagePreview() {
  OneStreamTheme {
    FullScreenUpdatePage(
      installedVersion = "1.0.55",
      update =
        ReleaseUpdateInfo(
          tagName = "v1.0.56",
          apkDownloadUrl = "https://example.com/app.apk",
          apkFileName = "OneStream.apk",
          apkSizeBytes = 14_800_000L,
          releaseNotes =
            "- Full black-and-white OneStream desktop-inspired concept\n- Removed multi-theme picker\n- Full-screen animated upgrade experience with live release notes",
          publishedAt = "2026-12-20",
        ),
      isDownloadingUpdate = false,
      downloadedBytes = 0L,
      totalUpdateBytes = 14_800_000L,
      updateDownloadError = null,
      onDownloadClick = {},
      onBrowserClick = {},
      onDismiss = {},
    )
  }
}
