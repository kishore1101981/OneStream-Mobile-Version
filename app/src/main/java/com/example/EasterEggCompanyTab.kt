package com.example

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class CompanyIdentity(
  val host: String,
  val domain: String,
  val displayName: String,
  val isBoyd: Boolean,
)

internal fun resolveCompanyIdentity(serverUrl: String): CompanyIdentity {
  val raw = serverUrl.trim().ifBlank { OneStreamDefaults.DEFAULT_SERVER_URL }
  val normalized =
    if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
      raw
    } else {
      "https://$raw"
    }
  val host = runCatching { Uri.parse(normalized).host?.lowercase(Locale.US) }.getOrNull().orEmpty()
    .ifBlank { "boydcorp.onestreamcloud.com" }

  if (host.contains("boydcorp") || host.endsWith("boyd.com") || host == "boyd.com") {
    return CompanyIdentity(
      host = host,
      domain = "boydcorp.com",
      displayName = "Boyd Corporation",
      isBoyd = true,
    )
  }

  val domain =
    when {
      host.endsWith(".onestreamcloud.com") -> {
        val tenant = host.removeSuffix(".onestreamcloud.com").substringAfterLast('.').ifBlank { "onestream" }
        "$tenant.com"
      }
      else -> {
        val parts = host.split('.').filter { it.isNotBlank() }
        if (parts.size >= 3 && parts.last().length == 2 && parts[parts.lastIndex - 1].length <= 3) {
          parts.takeLast(3).joinToString(".")
        } else if (parts.size >= 2) {
          parts.takeLast(2).joinToString(".")
        } else {
          host
        }
      }
    }

  val shortName =
    domain.substringBefore('.')
      .replace('-', ' ')
      .replace('_', ' ')
      .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
      .ifBlank { host }

  return CompanyIdentity(
    host = host,
    domain = domain,
    displayName = shortName,
    isBoyd = false,
  )
}

private suspend fun fetchCompanyLogoBitmap(domain: String): Bitmap? =
  withContext(Dispatchers.IO) {
    val encoded = Uri.encode(domain)
    val candidates =
      listOf(
        "https://www.google.com/s2/favicons?domain=$encoded&sz=256",
        "https://logo.clearbit.com/$encoded",
      )
    for (urlString in candidates) {
      var conn: HttpURLConnection? = null
      try {
        conn =
          (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6_000
            readTimeout = 6_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "OneStreamMobile-Android")
          }
        if (conn.responseCode in 200..299) {
          val bytes = conn.inputStream.use { it.readBytes() }
          if (bytes.isNotEmpty()) {
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bitmap != null && bitmap.width >= 32 && bitmap.height >= 32) {
              return@withContext bitmap
            }
          }
        }
      } catch (_: Exception) {
        // Try next candidate
      } finally {
        conn?.disconnect()
      }
    }
    null
  }

@Composable
internal fun CompanyVpnTabCard(
  isVpnActive: Boolean,
  serverUrl: String,
  vpnClientLabel: String,
) {
  val company = remember(serverUrl) { resolveCompanyIdentity(serverUrl) }
  var remoteLogo by remember(company.domain, isVpnActive) { mutableStateOf<Bitmap?>(null) }
  var isLoadingLogo by remember(company.domain, isVpnActive) {
    mutableStateOf(isVpnActive && !company.isBoyd)
  }

  LaunchedEffect(company.domain, company.isBoyd, isVpnActive) {
    if (isVpnActive && !company.isBoyd) {
      isLoadingLogo = true
      remoteLogo = fetchCompanyLogoBitmap(company.domain)
      isLoadingLogo = false
    } else {
      remoteLogo = null
      isLoadingLogo = false
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .widthIn(max = 380.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color.White.copy(alpha = 0.08f))
        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
        .padding(horizontal = 24.dp, vertical = 28.dp)
        .testTag("easter_egg_company_vpn_card"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (isVpnActive) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 300.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag("easter_egg_company_logo"),
        contentAlignment = Alignment.Center,
      ) {
        when {
          company.isBoyd -> {
            Image(
              painter = painterResource(id = R.drawable.img_boyd_logo_1797779753798),
              contentDescription = stringResource(R.string.easter_egg_boyd_desc),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            )
          }
          remoteLogo != null -> {
            Image(
              bitmap = remoteLogo!!.asImageBitmap(),
              contentDescription = company.displayName,
              contentScale = ContentScale.Fit,
              modifier = Modifier.size(116.dp),
            )
          }
          isLoadingLogo -> {
            Box(
              modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(
                color = Color.Black,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(32.dp),
              )
            }
          }
          else -> {
            Box(
              modifier =
                Modifier.size(92.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF111111)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = company.displayName.take(2).uppercase(Locale.US),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = company.displayName,
          color = Color.White,
          fontSize = 22.sp,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = company.host,
          color = Color.White.copy(alpha = 0.62f),
          fontSize = 12.sp,
          textAlign = TextAlign.Center,
        )
      }

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
      ) {
        Text(
          text = "${stringResource(R.string.vpn_chip_connected)}  •  $vpnClientLabel",
          color = Color.White,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      Box(
        modifier =
          Modifier.size(88.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(id = R.drawable.ic_vpn_key),
          contentDescription = stringResource(R.string.vpn_chip_disconnected),
          tint = Color.White,
          modifier = Modifier.size(38.dp),
        )
      }

      Text(
        text = stringResource(R.string.vpn_chip_disconnected),
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )

      Text(
        text = stringResource(R.string.easter_egg_vpn_disconnected_body),
        color = Color.White.copy(alpha = 0.68f),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
      )

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
      ) {
        Text(
          text = stringResource(R.string.easter_egg_vpn_selected_client, vpnClientLabel),
          color = Color.White.copy(alpha = 0.85f),
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
        )
      }
    }
  }
}
