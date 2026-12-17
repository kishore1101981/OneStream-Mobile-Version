package com.example

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.TopBarContent

@Composable
internal fun AppAmbientBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalGlassTokens.current
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          brush =
            Brush.verticalGradient(
              colors = listOf(glass.backdropStart, glass.backdropMid, glass.backdropEnd),
            )
        )
        .drawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(glass.backdropGlowPrimary, Color.Transparent),
                center = Offset(size.width * 0.18f, size.height * 0.18f),
                radius = size.maxDimension * 0.58f,
              ),
            center = Offset(size.width * 0.18f, size.height * 0.18f),
            radius = size.maxDimension * 0.58f,
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(glass.backdropGlowSecondary, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.80f),
                radius = size.maxDimension * 0.55f,
              ),
            center = Offset(size.width * 0.85f, size.height * 0.80f),
            radius = size.maxDimension * 0.55f,
          )
        },
    content = content,
  )
}

@Composable
internal fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = LocalGlassTokens.current.cardCornerRadius,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalGlassTokens.current
  val shape = RoundedCornerShape(cornerRadius)
  Column(
    modifier =
      modifier
        .clip(shape)
        .background(
          brush =
            Brush.verticalGradient(
              colors = listOf(glass.glassSurfaceTop, glass.glassSurfaceBottom),
            )
        )
        .border(
          width = 1.dp,
          brush =
            Brush.verticalGradient(
              colors = listOf(glass.glassBorderTop, glass.glassBorderBottom),
            ),
          shape = shape,
        ),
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
  val shape = RoundedCornerShape(12.dp)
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
        Modifier
          .size(36.dp)
          .clip(shape)
          .background(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.08f),
                  ),
              )
          )
          .border(
            width = 0.9.dp,
            brush =
              Brush.linearGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.52f),
                    Color.White.copy(alpha = 0.14f),
                  ),
              ),
            shape = shape,
          ),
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
  val shape = RoundedCornerShape(14.dp)
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(shape)
        .background(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.22f),
                  Color.White.copy(alpha = 0.08f),
                ),
            )
        )
        .border(
          width = 0.9.dp,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.45f),
                  Color.White.copy(alpha = 0.12f),
                ),
            ),
          shape = shape,
        )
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
        .background(Color(0xFF010101))
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.52f),
                  Color.White.copy(alpha = 0.14f),
                  Color.White.copy(alpha = 0.30f),
                ),
            ),
          shape = shape,
        ),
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
  extraActions: @Composable () -> Unit = {},
) {
  val glass = LocalGlassTokens.current
  Column {
    TopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = glass.topBarGlass,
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
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OneStreamGlassLogo(size = 34.dp, cornerRadius = 10.dp)
          Column(verticalArrangement = Arrangement.Center) {
            Text(
              text = stringResource(R.string.app_bar_title),
              fontWeight = FontWeight.SemiBold,
              fontSize = 18.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
              Text(
                text = subtitle,
                color = TopBarContent.copy(alpha = 0.72f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      },
      actions = {
        if (showVersionPill) {
          GlassPill(
            text = "v$installedVersion",
            onClick = onVersionClick,
            modifier = Modifier.padding(end = 2.dp).testTag("version_pill"),
          )
        }
        extraActions()
      },
    )
    HorizontalDivider(
      thickness = 0.75.dp,
      color = Color.White.copy(alpha = 0.16f),
    )
  }
}
