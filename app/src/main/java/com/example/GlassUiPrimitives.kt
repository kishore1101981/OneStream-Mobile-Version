package com.example

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import com.example.ui.theme.TopBarContent

@Composable
internal fun AppAmbientBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val mono = LocalMonoTokens.current
  Box(
    modifier = modifier.fillMaxSize().background(mono.backdrop),
    content = content,
  )
}

@Composable
internal fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = LocalMonoTokens.current.cardCornerRadius,
  content: @Composable ColumnScope.() -> Unit,
) {
  val mono = LocalMonoTokens.current
  val shape = RoundedCornerShape(cornerRadius)
  Column(
    modifier =
      modifier
        .clip(shape)
        .background(mono.cardSurface)
        .border(width = 1.dp, color = mono.border, shape = shape),
    content = content,
  )
}

@Composable
internal fun GlassIconButton(
  onClick: () -> Unit,
  contentDescription: String,
  modifier: Modifier = Modifier,
  iconContent: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .clip(CircleShape)
        .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(Color.White.copy(alpha = 0.08f))
          .border(width = 0.75.dp, color = Color.White.copy(alpha = 0.24f), shape = RoundedCornerShape(4.dp)),
      contentAlignment = Alignment.Center,
    ) {
      iconContent()
    }
  }
}

@Composable
internal fun GlassEllipsesButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  GlassIconButton(
    onClick = onClick,
    contentDescription = stringResource(R.string.action_more_options_desc),
    modifier = modifier,
  ) {
    Icon(
      imageVector = Icons.Filled.MoreVert,
      contentDescription = stringResource(R.string.action_more_options_desc),
      tint = TopBarContent,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
internal fun GlassPill(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(4.dp)
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(shape)
        .background(Color.White.copy(alpha = 0.12f))
        .border(width = 0.75.dp, color = Color.White.copy(alpha = 0.35f), shape = shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      color = TopBarContent,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
    )
  }
}

@Composable
internal fun OneStreamGlassLogo(
  size: Dp,
  cornerRadius: Dp,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .size(size)
        .clip(shape)
        .background(Color(0xFF0A0A0A))
        .border(width = 1.dp, color = Color.White.copy(alpha = 0.38f), shape = shape),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.ic_onestream_glass_logo),
      contentDescription = stringResource(R.string.app_icon_desc),
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OneStreamTopBar(
  installedVersion: String,
  subtitle: String? = null,
  showVersionPill: Boolean = true,
  onVersionClick: () -> Unit,
  onBackClick: (() -> Unit)? = null,
  onBrandTripleTap: () -> Unit = {},
  extraActions: @Composable () -> Unit = {},
) {
  val mono = LocalMonoTokens.current
  var brandTapCount by remember { mutableIntStateOf(0) }
  var lastBrandTapMs by remember { mutableLongStateOf(0L) }
  val brandInteraction = remember { MutableInteractionSource() }
  Column {
    CenterAlignedTopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = mono.topBar,
          titleContentColor = TopBarContent,
          navigationIconContentColor = TopBarContent,
          actionIconContentColor = TopBarContent,
        ),
      navigationIcon = {
        if (onBackClick != null) {
          GlassIconButton(
            onClick = onBackClick,
            contentDescription = stringResource(R.string.popup_close_tab_desc),
            modifier = Modifier.padding(start = 4.dp).testTag("workspace_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.popup_close_tab_desc),
              tint = TopBarContent,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      },
      title = {
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clickable(
                interactionSource = brandInteraction,
                indication = null,
              ) {
                val now = System.currentTimeMillis()
                if (now - lastBrandTapMs > 1_200L) {
                  brandTapCount = 1
                } else {
                  brandTapCount += 1
                }
                lastBrandTapMs = now
                if (brandTapCount >= 3) {
                  brandTapCount = 0
                  onBrandTripleTap()
                }
              }
              .testTag("topbar_brand_trigger"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OneStreamGlassLogo(size = 32.dp, cornerRadius = 8.dp)
          Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = stringResource(R.string.app_bar_title),
              fontWeight = FontWeight.Medium,
              fontSize = 18.sp,
              letterSpacing = 0.2.sp,
              lineHeight = 20.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val metaText =
              when {
                showVersionPill && !subtitle.isNullOrBlank() -> "v$installedVersion • $subtitle"
                showVersionPill -> "v$installedVersion"
                !subtitle.isNullOrBlank() -> subtitle
                else -> null
              }
            if (metaText != null) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (showVersionPill) {
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(
                          width = 0.5.dp,
                          color = Color.White.copy(alpha = 0.34f),
                          shape = RoundedCornerShape(3.dp),
                        )
                        .clickable(onClick = onVersionClick)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                        .testTag("version_pill"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "v$installedVersion",
                      color = TopBarContent,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      lineHeight = 12.sp,
                      maxLines = 1,
                    )
                  }
                }
                if (!subtitle.isNullOrBlank()) {
                  Text(
                    text = subtitle,
                    color = TopBarContent.copy(alpha = 0.72f),
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      },
      actions = {
        extraActions()
      },
    )
    HorizontalDivider(
      thickness = 1.dp,
      color = Color.Black.copy(alpha = 0.45f),
    )
  }
}
