package com.example

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

private val AppleHelloFontFamily = FontFamily(Font(R.font.sacramento, FontWeight.Normal))

@Composable
internal fun OneStreamEasterEggDialog(
  installedVersion: String,
  isVpnActive: Boolean,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val effectiveVpnActive = remember(isVpnActive) { isVpnActive || VpnHelper.isVpnConnected(context) }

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
    OneStreamEasterEggContent(
      installedVersion = installedVersion,
      showBoydLogo = effectiveVpnActive,
      onOpenLinkedIn = { url ->
        runCatching {
          context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          )
        }
      },
      onDismiss = onDismiss,
    )
  }
}

@Composable
private fun OneStreamEasterEggContent(
  installedVersion: String,
  showBoydLogo: Boolean,
  onOpenLinkedIn: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  // Page 0: CEO / Boyd Greeting + cursive hello  |  Page 1: App Developer Info
  var currentPage by remember { mutableIntStateOf(0) }
  var replayToken by remember { mutableIntStateOf(0) }
  var showHero by remember(replayToken) { mutableStateOf(false) }
  var showHello by remember(replayToken) { mutableStateOf(false) }
  var activePhotoStyle by remember { mutableStateOf<PhotoRevealStyle?>(null) }

  val helloWriteProgress = remember(replayToken) { Animatable(0f) }

  BackHandler {
    if (activePhotoStyle != null) {
      activePhotoStyle = null
    } else if (currentPage == 1) {
      currentPage = 0
    } else {
      onDismiss()
    }
  }

  LaunchedEffect(replayToken) {
    delay(80)
    showHero = true
    delay(450)
    showHello = true
    helloWriteProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
    )
  }

  val infinite = rememberInfiniteTransition(label = "easter_egg_glow")
  val breatheAlpha by
    infinite.animateFloat(
      initialValue = 0.88f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "breathe_alpha",
    )

  val linkedInUrl = stringResource(R.string.easter_egg_linkedin_url)
  val helloWord = stringResource(R.string.easter_egg_hello_word)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF050505), Color(0xFF000000), Color(0xFF0B0B0B))
          )
        )
        .testTag("onestream_easter_egg"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
    ) {
      // Top-left eyebrow & page indicator dots (leaves room for vertical top-right icons)
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(start = 24.dp, top = 22.dp, end = 80.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text =
            if (currentPage == 0) {
              if (showBoydLogo) stringResource(R.string.easter_egg_page_boyd)
              else stringResource(R.string.easter_egg_page_ceo)
            } else {
              stringResource(R.string.easter_egg_developer_eyebrow)
            },
          color = Color.White.copy(alpha = 0.62f),
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.4.sp,
        )

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(2) { idx ->
            val selected = currentPage == idx
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clickable { currentPage = idx }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.size(width = if (selected) 24.dp else 8.dp, height = 7.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White else Color.White.copy(alpha = 0.30f))
              )
            }
          }
        }
      }

      // Centered scrollable content area (nothing pinned to the bottom edge)
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        AnimatedContent(
          targetState = currentPage,
          transitionSpec = {
            if (targetState > initialState) {
              (slideInHorizontally(tween(340)) { it / 3 } + fadeIn(tween(300))) togetherWith
                (slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(240)))
            } else {
              (slideInHorizontally(tween(340)) { -it / 3 } + fadeIn(tween(300))) togetherWith
                (slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(240)))
            }
          },
          label = "easter_egg_page_transition",
          modifier = Modifier.fillMaxSize(),
        ) { page ->
          if (page == 0) {
            // Page 1: CEO Portrait (or Boyd Logo when VPN is connected) + Apple-style cursive hello
            Column(
              modifier =
                Modifier.fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 24.dp, vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              AnimatedVisibility(
                visible = showHero,
                enter =
                  fadeIn(tween(520)) +
                    scaleIn(
                      initialScale = 0.86f,
                      animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    ),
              ) {
                if (showBoydLogo) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("easter_egg_boyd_logo"),
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxWidth()
                          .widthIn(max = 310.dp)
                          .clip(RoundedCornerShape(18.dp))
                          .background(Color.White)
                          .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                          .padding(horizontal = 18.dp, vertical = 14.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Image(
                        painter = painterResource(id = R.drawable.img_boyd_logo_1797779753798),
                        contentDescription = stringResource(R.string.easter_egg_boyd_desc),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                      )
                    }
                    Box(
                      modifier =
                        Modifier.clip(CircleShape)
                          .background(Color.White.copy(alpha = 0.12f))
                          .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                          .padding(horizontal = 14.dp, vertical = 5.dp),
                    ) {
                      Text(
                        text = stringResource(R.string.vpn_chip_connected),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                      )
                    }
                  }
                } else {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.testTag("easter_egg_ceo_photo"),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(210.dp)
                          .clip(CircleShape)
                          .border(
                            width = 2.dp,
                            brush =
                              Brush.linearGradient(
                                listOf(
                                  Color.White.copy(alpha = 0.85f),
                                  Color.White.copy(alpha = 0.28f),
                                  Color.White.copy(alpha = 0.65f),
                                )
                              ),
                            shape = CircleShape,
                          )
                          .padding(4.dp)
                          .clip(CircleShape),
                      contentAlignment = Alignment.Center,
                    ) {
                      Image(
                        painter = painterResource(id = R.drawable.img_onestream_ceo_1797779752821),
                        contentDescription = stringResource(R.string.easter_egg_ceo_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                      )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text(
                        text = stringResource(R.string.easter_egg_ceo_name),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                      )
                      Text(
                        text = stringResource(R.string.easter_egg_ceo_role),
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Apple-style cursive "hello" written left-to-right in pure white
              Box(
                modifier = Modifier.height(120.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center,
              ) {
                if (showHello) {
                  val progress = helloWriteProgress.value.coerceIn(0f, 1f)
                  Text(
                    text = helloWord,
                    color = Color.White.copy(alpha = 0.22f * breatheAlpha),
                    fontFamily = AppleHelloFontFamily,
                    fontSize = 100.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    modifier =
                      Modifier.drawWithContent {
                        clipRect(right = size.width * progress) {
                          this@drawWithContent.drawContent()
                        }
                      },
                  )
                  Text(
                    text = helloWord,
                    color = Color.White.copy(alpha = breatheAlpha),
                    fontFamily = AppleHelloFontFamily,
                    fontSize = 98.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    modifier =
                      Modifier.drawWithContent {
                        val revealRight = size.width * progress
                        clipRect(right = revealRight) {
                          this@drawWithContent.drawContent()
                        }
                        if (progress in 0.02f..0.98f) {
                          drawCircle(
                            brush =
                              Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.72f), Color.Transparent),
                                center = Offset(revealRight, size.height * 0.56f),
                                radius = 24.dp.toPx(),
                              ),
                            center = Offset(revealRight, size.height * 0.56f),
                            radius = 24.dp.toPx(),
                          )
                        }
                      },
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              PageSwitchPill(
                label = stringResource(R.string.easter_egg_view_developer),
                isBack = false,
                onClick = { currentPage = 1 },
              )
            }
          } else {
            // Page 2: Dedicated App Developer Page
            Column(
              modifier =
                Modifier.fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 24.dp, vertical = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = stringResource(R.string.easter_egg_developer_eyebrow),
                  color = Color.White.copy(alpha = 0.62f),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.6.sp,
                )

                // Clickable developer photo avatar icon (opens with slower random reveal animation)
                Box(
                  modifier =
                    Modifier.size(116.dp)
                      .clip(CircleShape)
                      .border(
                        width = 2.dp,
                        brush =
                          Brush.linearGradient(
                            listOf(
                              Color.White.copy(alpha = 0.90f),
                              Color.White.copy(alpha = 0.30f),
                              Color.White.copy(alpha = 0.70f),
                            )
                          ),
                        shape = CircleShape,
                      )
                      .padding(4.dp)
                      .clip(CircleShape)
                      .clickable {
                        activePhotoStyle = pickNextRandomStyle(activePhotoStyle)
                      }
                      .testTag("easter_egg_developer_avatar"),
                  contentAlignment = Alignment.Center,
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.img_developer_kishore),
                    contentDescription = stringResource(R.string.easter_egg_developer_photo_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                  )
                }

                Text(
                  text = stringResource(R.string.easter_egg_tap_photo_hint),
                  color = Color.White.copy(alpha = 0.56f),
                  fontSize = 12.sp,
                )

                Text(
                  text = stringResource(R.string.easter_egg_developer_name),
                  color = Color.White,
                  fontSize = 22.sp,
                  fontWeight = FontWeight.SemiBold,
                  textAlign = TextAlign.Center,
                )

                Text(
                  text = stringResource(R.string.easter_egg_subtitle, installedVersion),
                  color = Color.White.copy(alpha = 0.62f),
                  fontSize = 13.sp,
                )

                Row(
                  modifier =
                    Modifier.padding(top = 6.dp)
                      .fillMaxWidth()
                      .heightIn(min = 50.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color.White.copy(alpha = 0.14f))
                      .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(12.dp))
                      .clickable { onOpenLinkedIn(linkedInUrl) }
                      .padding(horizontal = 14.dp, vertical = 10.dp)
                      .testTag("easter_egg_linkedin_button"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Box(
                    modifier =
                      Modifier.size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "in",
                      color = Color.Black,
                      fontSize = 15.sp,
                      fontWeight = FontWeight.ExtraBold,
                    )
                  }
                  Spacer(modifier = Modifier.size(10.dp))
                  Text(
                    text = stringResource(R.string.easter_egg_linkedin_display),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Spacer(modifier = Modifier.height(22.dp))

              PageSwitchPill(
                label = stringResource(R.string.easter_egg_back_to_greeting),
                isBack = true,
                onClick = { currentPage = 0 },
              )
            }
          }
        }
      }
    }

    // Top-right vertical icon controls: Close & Replay (never collides with bottom edge)
    Column(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .statusBarsPadding()
          .padding(top = 16.dp, end = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      IconButton(
        onClick = onDismiss,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .testTag("easter_egg_close_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.easter_egg_close),
          tint = Color.Black,
          modifier = Modifier.size(22.dp),
        )
      }

      IconButton(
        onClick = {
          currentPage = 0
          replayToken += 1
        },
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
            .testTag("easter_egg_replay_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = stringResource(R.string.easter_egg_replay),
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    activePhotoStyle?.let { currentStyle ->
      DeveloperPhotoRevealOverlay(
        initialStyle = currentStyle,
        onPickAnotherStyle = { prev -> pickNextRandomStyle(prev) },
        onDismiss = { activePhotoStyle = null },
        onCloseAll = {
          activePhotoStyle = null
          onDismiss()
        },
      )
    }
  }
}

@Composable
private fun PageSwitchPill(
  label: String,
  isBack: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.heightIn(min = 48.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.12f))
        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
        .clickable(onClick = onClick)
        .padding(horizontal = 22.dp, vertical = 12.dp)
        .testTag("easter_egg_page_switch_button"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (isBack) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.size(8.dp))
    }
    Text(
      text = label,
      color = Color.White,
      fontSize = 14.sp,
      fontWeight = FontWeight.SemiBold,
    )
    if (!isBack) {
      Spacer(modifier = Modifier.size(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
