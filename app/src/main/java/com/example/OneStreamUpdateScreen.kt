package com.example

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.OneStreamTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GoogleBlue = Color(0xFF4285F4)
private val GoogleRed = Color(0xFFEA4335)
private val GoogleYellow = Color(0xFFFBBC05)
private val GoogleGreen = Color(0xFF34A853)

private val GoogleSweepColors = listOf(GoogleBlue, GoogleRed, GoogleYellow, GoogleGreen, GoogleBlue)
private val GoogleLinearColors = listOf(GoogleBlue, GoogleGreen, GoogleYellow, GoogleRed)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FullScreenUpdatePage(
  installedVersion: String,
  update: ReleaseUpdateInfo,
  isDownloadingUpdate: Boolean,
  isDownloadComplete: Boolean,
  downloadedBytes: Long,
  totalUpdateBytes: Long,
  updateDownloadError: String?,
  onDownloadClick: () -> Unit,
  onInstallClick: () -> Unit,
  onBrowserClick: () -> Unit,
  onDismiss: () -> Unit,
  onBrandTripleTap: () -> Unit = {},
) {
  val hostView = LocalView.current
  DisposableEffect(isDownloadingUpdate) {
    hostView.keepScreenOn = isDownloadingUpdate
    onDispose { hostView.keepScreenOn = false }
  }

  BackHandler(enabled = !isDownloadingUpdate) { onDismiss() }

  val flashAnim = remember { Animatable(0f) }
  var hasPlayedFlash by remember(update.tagName) { mutableStateOf(false) }
  var hasAutoLaunchedInstaller by remember(update.tagName) { mutableStateOf(false) }

  LaunchedEffect(isDownloadComplete) {
    if (isDownloadComplete && !hasPlayedFlash) {
      hasPlayedFlash = true
      flashAnim.snapTo(0f)
      flashAnim.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
      )
      if (!hasAutoLaunchedInstaller) {
        hasAutoLaunchedInstaller = true
        onInstallClick()
      }
    } else if (!isDownloadComplete) {
      hasPlayedFlash = false
      hasAutoLaunchedInstaller = false
      flashAnim.snapTo(0f)
    }
  }

  val mono = LocalMonoTokens.current
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  val hasError = !isDownloadingUpdate && !isDownloadComplete && updateDownloadError != null
  val hasTotal = totalUpdateBytes > 0L
  val rawFraction =
    when {
      isDownloadComplete -> 1f
      hasTotal -> (downloadedBytes.toFloat() / totalUpdateBytes.toFloat()).coerceIn(0f, 1f)
      else -> 0f
    }
  val animatedFraction by
    animateFloatAsState(
      targetValue = rawFraction,
      animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
      label = "download_fraction",
    )
  val progressPercent = (animatedFraction * 100f).toInt().coerceIn(0, 100)

  val releaseBullets =
    remember(update.releaseNotes) {
      parseReleaseNotes(update.releaseNotes)
    }
  val curatedHighlights =
    remember {
      OneStreamVersionHistory.flatMap { entry ->
        entry.changes.map { change -> "${entry.version}: $change" }
      }
    }

  val activeStage =
    when {
      isDownloadComplete -> 2
      isDownloadingUpdate -> 1
      else -> 0
    }
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)

  val stageTitle =
    when {
      isDownloadComplete -> stringResource(R.string.update_screen_title_complete)
      isDownloadingUpdate -> stringResource(R.string.update_screen_title_downloading)
      hasError -> stringResource(R.string.update_screen_title_error)
      else -> stringResource(R.string.update_screen_title_available)
    }

  val stageSubtitle =
    when {
      isDownloadComplete -> stringResource(R.string.update_screen_subtitle_complete)
      isDownloadingUpdate -> stringResource(R.string.update_screen_subtitle_downloading)
      hasError -> stringResource(R.string.update_screen_subtitle_error)
      else -> stringResource(R.string.update_screen_subtitle_available)
    }

  Box(modifier = Modifier.fillMaxSize()) {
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
            showVersionPill = true,
            onVersionClick = {},
            onBrandTripleTap = onBrandTripleTap,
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
                  onClick = if (isDownloadComplete) onInstallClick else onDownloadClick,
                  enabled = !isDownloadingUpdate,
                  shape = controlShape,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = if (isDownloadComplete) GoogleBlue else primary,
                      contentColor = if (isDownloadComplete) Color.White else onPrimary,
                      disabledContainerColor = mono.disabledButtonBg,
                      disabledContentColor = mono.disabledButtonContent,
                    ),
                  elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 52.dp)
                      .testTag(
                        if (isDownloadComplete) "update_install_button"
                        else "update_download_button"
                      ),
                ) {
                  when {
                    isDownloadingUpdate -> {
                      CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = GoogleBlue,
                      )
                      Spacer(modifier = Modifier.width(10.dp))
                      Text(
                        text = stringResource(R.string.update_cta_downloading),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                      )
                    }
                    isDownloadComplete -> {
                      Icon(
                        painter = painterResource(id = R.drawable.ic_system_update),
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = stringResource(R.string.update_cta_install_now),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                      )
                    }
                    else -> {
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
            // Eyebrow pill with Google-tinted status dot
            Row(
              modifier =
                Modifier.clip(controlShape)
                  .background(mono.cardMutedSurface)
                  .border(width = 1.dp, color = mono.border, shape = controlShape)
                  .padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(7.dp)
                    .clip(CircleShape)
                    .background(
                      when {
                        isDownloadComplete -> GoogleGreen
                        hasError -> GoogleRed
                        isDownloadingUpdate -> GoogleBlue
                        else -> GoogleBlue
                      }
                    )
              )
              Text(
                text = stringResource(R.string.update_screen_eyebrow),
                style =
                  MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = MaterialTheme.colorScheme.onBackground,
              )
            }

            // Hero Google-gradient spiral bar ring around centered OneStream glass logo
            GoogleSpiralUpgradeOrb(
              isDownloading = isDownloadingUpdate,
              isComplete = isDownloadComplete,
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

            // Version transition & metadata pills (always shows Current + New clearly)
            val currentLabel = "v${installedVersion.trim().removePrefix("v").removePrefix("V")}"
            val targetLabel = "v${update.tagName.trim().removePrefix("v").removePrefix("V")}"
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().testTag("update_version_pills"),
            ) {
              MetadataPill(
                text = stringResource(R.string.update_current_version_label, currentLabel),
              )
              MetadataPill(
                text = stringResource(R.string.update_target_version_label, targetLabel),
                emphasize = true,
              )
              if (update.apkSizeBytes > 0L) {
                val sizeMb = update.apkSizeBytes / (1024f * 1024f)
                MetadataPill(text = stringResource(R.string.update_size_mb, sizeMb))
              }
              if (
                update.publishedAt.isNotBlank() &&
                  !update.publishedAt.trim().equals("null", ignoreCase = true)
              ) {
                MetadataPill(text = stringResource(R.string.update_published_label, update.publishedAt))
              }
            }

            // 3-step upgrade tracker
            UpgradeStepTracker(activeStage = activeStage)

            // Live Google-gradient spiral/progress bar card during download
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
                        color = GoogleBlue,
                      )
                    }
                  }
                  Text(
                    text =
                      stringResource(
                        R.string.update_current_to_new,
                        installedVersion.trim().removePrefix("v").removePrefix("V"),
                        "v${update.tagName.trim().removePrefix("v").removePrefix("V")}",
                      ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  GoogleGradientProgressBar(
                    fraction = if (hasTotal) animatedFraction else null,
                  )
                }
              }
            }

            // Ready-to-install card shown after download & flash celebration
            AnimatedVisibility(
              visible = isDownloadComplete,
              enter =
                fadeIn(tween(320)) +
                  scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.72f)) +
                  expandVertically(),
              exit = fadeOut(tween(180)) + shrinkVertically(),
            ) {
              GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(18.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(GoogleGreen.copy(alpha = 0.14f))
                        .border(1.5.dp, GoogleGreen, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = GoogleGreen,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = stringResource(R.string.update_ready_card_title),
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = stringResource(R.string.update_ready_card_body),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            // Error banner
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
                      .background(GoogleRed.copy(alpha = 0.08f))
                      .border(width = 1.dp, color = GoogleRed.copy(alpha = 0.45f), shape = controlShape)
                      .padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = GoogleRed,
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

            // What's new card (shows GitHub release notes + full curated version changes)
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
                if (releaseBullets.isNotEmpty()) {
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
                              .background(GoogleBlue)
                        )
                        Text(
                          text = bullet,
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }
                  }
                  HorizontalDivider(color = mono.borderSubtle)
                  Text(
                    text = stringResource(R.string.update_whats_new_build_header),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  curatedHighlights.forEach { bullet ->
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

    // Full-screen flash celebration overlay when download finishes
    val flashValue = flashAnim.value
    if (flashValue > 0f && flashValue < 1f) {
      FullScreenCompletionFlash(progress = flashValue)
    }
  }
}

@Composable
private fun FullScreenCompletionFlash(progress: Float) {
  // Sharp bright peak near progress = 0.18, smooth radial fade-out to 1.0
  val flashAlpha =
    if (progress < 0.18f) {
      (progress / 0.18f) * 0.88f
    } else {
      ((1f - progress) / 0.82f) * 0.88f
    }.coerceIn(0f, 1f)

  val rippleAlpha = ((1f - progress) * 0.85f).coerceIn(0f, 1f)

  Canvas(modifier = Modifier.fillMaxSize()) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxR = size.maxDimension * 0.95f

    // Full-screen bright flash wash
    drawRect(color = Color.White.copy(alpha = flashAlpha * 0.72f))

    // Radial Google-colored shimmer glow
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              GoogleGreen.copy(alpha = flashAlpha * 0.42f),
              GoogleBlue.copy(alpha = flashAlpha * 0.32f),
              GoogleYellow.copy(alpha = flashAlpha * 0.18f),
              Color.Transparent,
            ),
          center = center,
          radius = maxR * (0.35f + progress * 0.95f),
        ),
      center = center,
      radius = maxR * (0.35f + progress * 0.95f),
    )

    // Expanding Google-gradient shockwave ring 1
    val r1 = maxR * (0.08f + progress * 0.88f)
    drawCircle(
      brush = Brush.sweepGradient(colors = GoogleSweepColors, center = center),
      radius = r1,
      center = center,
      alpha = rippleAlpha,
      style = Stroke(width = (10.dp.toPx() * (1f - progress)).coerceAtLeast(2f)),
    )

    // Secondary delayed ripple ring 2
    val p2 = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
    if (p2 > 0f) {
      val r2 = maxR * (0.06f + p2 * 0.72f)
      drawCircle(
        brush = Brush.sweepGradient(colors = GoogleSweepColors.reversed(), center = center),
        radius = r2,
        center = center,
        alpha = ((1f - p2) * 0.65f).coerceIn(0f, 1f),
        style = Stroke(width = (6.dp.toPx() * (1f - p2)).coerceAtLeast(1.5f)),
      )
    }
  }
}

@Composable
private fun GoogleSpiralUpgradeOrb(
  isDownloading: Boolean,
  isComplete: Boolean,
  hasError: Boolean,
  determinate: Boolean,
  progress: Float,
  progressPercent: Int,
) {
  val mono = LocalMonoTokens.current
  val infinite = rememberInfiniteTransition(label = "google_spiral_orb")
  val rotation by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(animation = tween(if (isDownloading) 1800 else 2800, easing = LinearEasing)),
      label = "ring_rotation",
    )
  val spiralRotation by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(animation = tween(if (isDownloading) 2200 else 3600, easing = LinearEasing)),
      label = "spiral_rotation",
    )
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1500, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_glow",
    )

  Box(
    modifier = Modifier.size(188.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val maxHalf = size.minDimension / 2f

      // Ambient pulsing Google-colored radial halo
      val glowAlpha =
        when {
          isComplete -> 0.28f
          hasError -> 0.16f
          isDownloading -> 0.24f
          else -> 0.16f
        }
      val glowCenterColor =
        when {
          isComplete -> GoogleGreen
          hasError -> GoogleRed
          else -> GoogleBlue
        }
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glowCenterColor.copy(alpha = glowAlpha), Color.Transparent),
            center = center,
            radius = maxHalf * pulseScale,
          ),
        center = center,
        radius = maxHalf * pulseScale,
      )

      // Outer spinning Google-gradient spiral bar ribbon (polar spiral path)
      if (!hasError) {
        val spiralBrush = Brush.sweepGradient(colors = GoogleSweepColors, center = center)
        rotate(degrees = spiralRotation, pivot = center) {
          val arms = 2
          repeat(arms) { armIndex ->
            val phaseOffset = armIndex * PI
            val path = Path()
            val steps = 64
            val startR = maxHalf - 22.dp.toPx()
            val endR = maxHalf - 6.dp.toPx()
            for (i in 0..steps) {
              val t = i.toFloat() / steps.toFloat()
              val angle = phaseOffset + t * (PI * 1.45)
              val r = startR + (endR - startR) * t
              val x = center.x + (r * cos(angle)).toFloat()
              val y = center.y + (r * sin(angle)).toFloat()
              if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
              path = path,
              brush = spiralBrush,
              alpha = if (isComplete) 0.90f else 0.72f,
              style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
            )
          }
        }
      }

      // Inner main ring track & Google gradient progress arc
      val ringInset = 28.dp.toPx()
      val ringSize = Size(size.width - ringInset * 2, size.height - ringInset * 2)
      val strokePx = 6.5.dp.toPx()

      drawArc(
        color = mono.borderSubtle,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(ringInset, ringInset),
        size = ringSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )

      val sweepBrush = Brush.sweepGradient(colors = GoogleSweepColors, center = center)
      when {
        isComplete -> {
          rotate(degrees = -90f, pivot = center) {
            drawArc(
              brush = sweepBrush,
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              topLeft = Offset(ringInset, ringInset),
              size = ringSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
        hasError -> {
          drawArc(
            color = GoogleRed,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(ringInset, ringInset),
            size = ringSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )
        }
        isDownloading && determinate -> {
          rotate(degrees = -90f, pivot = center) {
            drawArc(
              brush = sweepBrush,
              startAngle = 0f,
              sweepAngle = (progress * 360f).coerceAtLeast(12f),
              useCenter = false,
              topLeft = Offset(ringInset, ringInset),
              size = ringSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
        else -> {
          rotate(degrees = rotation, pivot = center) {
            drawArc(
              brush = sweepBrush,
              startAngle = 0f,
              sweepAngle = if (isDownloading) 275f else 315f,
              useCenter = false,
              topLeft = Offset(ringInset, ringInset),
              size = ringSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }
        }
      }
    }

    OneStreamGlassLogo(size = 76.dp, cornerRadius = 19.dp)

    // Floating badge at bottom of orb (% during download, green check when complete)
    if (isComplete) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(bottom = 14.dp)
            .size(30.dp)
            .clip(CircleShape)
            .background(GoogleGreen)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = stringResource(R.string.update_screen_title_complete),
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
      }
    } else if (isDownloading && determinate) {
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .padding(bottom = 14.dp)
            .clip(CircleShape)
            .background(GoogleBlue)
            .border(1.5.dp, Color.White, CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
      ) {
        Text(
          text = stringResource(R.string.update_progress_percent, progressPercent),
          color = Color.White,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}

@Composable
private fun GoogleGradientProgressBar(fraction: Float?) {
  val mono = LocalMonoTokens.current
  val infinite = rememberInfiniteTransition(label = "google_bar")
  val slideOffset by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing)),
      label = "indeterminate_slide",
    )

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(8.dp)
        .clip(CircleShape)
        .background(mono.borderSubtle),
  ) {
    if (fraction != null) {
      Box(
        modifier =
          Modifier.fillMaxWidth(fraction.coerceIn(0.03f, 1f))
            .fillMaxHeight()
            .clip(CircleShape)
            .background(Brush.horizontalGradient(GoogleLinearColors)),
      )
    } else {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val barWidth = size.width * 0.42f
        val left = (size.width + barWidth) * slideOffset - barWidth
        drawRoundRect(
          brush =
            Brush.horizontalGradient(
              colors = GoogleLinearColors,
              startX = left,
              endX = left + barWidth,
            ),
          topLeft = Offset(left, 0f),
          size = Size(barWidth, size.height),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f),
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
          targetValue =
            when {
              isCompleted -> GoogleGreen
              isActive -> GoogleBlue
              else -> mono.cardMutedSurface
            },
          label = "step_dot_$index",
        )
      val dotBorder =
        when {
          isCompleted -> GoogleGreen
          isActive -> GoogleBlue
          else -> mono.border
        }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(
          modifier =
            Modifier.size(24.dp)
              .clip(CircleShape)
              .background(dotColor)
              .border(1.dp, dotBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (isCompleted) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
          } else {
            Text(
              text = "${index + 1}",
              color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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
              .height(2.5.dp)
              .clip(CircleShape)
              .background(if (lineActive) GoogleGreen else mono.border)
        )
      }
    }
  }
}

private fun parseReleaseNotes(rawNotes: String): List<String> {
  if (rawNotes.isBlank()) return emptyList()
  val nullLikePattern = Regex("^(null|nil|none|n/a|undefined)\\.?$", RegexOption.IGNORE_CASE)
  return rawNotes
    .lineSequence()
    .map { line ->
      line
        .replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
        .trim()
        .replace(Regex("^#+\\s*"), "")
        .replace(Regex("^[-*•]\\s+"), "")
        .replace("**", "")
        .replace("`", "")
        .trim()
    }
    .filter { line ->
      val stripped = line.trim('"', '\'', '(', ')', '[', ']').trim()
      stripped.isNotBlank() &&
        !stripped.startsWith("---") &&
        !nullLikePattern.matches(stripped)
    }
    .take(12)
    .toList()
}

@Preview(showBackground = true)
@Composable
private fun FullScreenUpdatePagePreview() {
  OneStreamTheme {
    FullScreenUpdatePage(
      installedVersion = "1.0.56",
      update =
        ReleaseUpdateInfo(
          tagName = "v1.0.57",
          apkDownloadUrl = "https://example.com/app.apk",
          apkFileName = "OneStream.apk",
          apkSizeBytes = 14_800_000L,
          releaseNotes =
            "- Google-colored spiral ring and gradient progress bar\n- Full-screen flash animation when download finishes\n- Choose Android Package Installer dialog after download",
          publishedAt = "2026-12-20",
        ),
      isDownloadingUpdate = true,
      isDownloadComplete = false,
      downloadedBytes = 9_500_000L,
      totalUpdateBytes = 14_800_000L,
      updateDownloadError = null,
      onDownloadClick = {},
      onInstallClick = {},
      onBrowserClick = {},
      onDismiss = {},
    )
  }
}
