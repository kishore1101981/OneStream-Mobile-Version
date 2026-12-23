package com.example

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalMonoTokens
import java.util.Locale

internal data class OneStreamCompanyPreset(
  val name: String,
  val subdomain: String,
  val officialDomain: String,
) {
  val serverUrl: String
    get() = "https://$subdomain.onestreamcloud.com"
}

internal object OneStreamCompanyDirectory {
  private const val CLOUD_SUFFIX = ".onestreamcloud.com"

  val presets: List<OneStreamCompanyPreset> =
    listOf(
      OneStreamCompanyPreset("Boyd Corporation", "boydcorp", "boydcorp.com"),
      OneStreamCompanyPreset("Capital One", "capitalone", "capitalone.com"),
      OneStreamCompanyPreset("Carlyle Group", "carlyle", "carlyle.com"),
      OneStreamCompanyPreset("Caterpillar", "caterpillar", "caterpillar.com"),
      OneStreamCompanyPreset("EY (Ernst & Young)", "ey", "ey.com"),
      OneStreamCompanyPreset("Flex", "flex", "flex.com"),
      OneStreamCompanyPreset("Fruit of the Loom", "fruitoftheloom", "fruitoftheloom.com"),
      OneStreamCompanyPreset("General Mills", "generalmills", "generalmills.com"),
      OneStreamCompanyPreset("Hershey", "hershey", "thehersheycompany.com"),
      OneStreamCompanyPreset("Huntsman", "huntsman", "huntsman.com"),
      OneStreamCompanyPreset("J.B. Hunt", "jbhunt", "jbhunt.com"),
      OneStreamCompanyPreset("Johnson Controls", "johnsoncontrols", "johnsoncontrols.com"),
      OneStreamCompanyPreset("Logitech", "logitech", "logitech.com"),
      OneStreamCompanyPreset("Nasdaq", "nasdaq", "nasdaq.com"),
      OneStreamCompanyPreset("Olam", "olam", "olamgroup.com"),
      OneStreamCompanyPreset("Post Holdings", "postholdings", "postholdings.com"),
      OneStreamCompanyPreset("Toyota", "toyota", "toyota.com"),
      OneStreamCompanyPreset("UPS", "ups", "ups.com"),
      OneStreamCompanyPreset("Westlake", "westlake", "westlake.com"),
    )

  fun findPresetBySubdomain(subdomain: String): OneStreamCompanyPreset? {
    val clean = subdomain.trim().lowercase(Locale.US)
    if (clean.isEmpty()) return null
    return presets.firstOrNull { it.subdomain.equals(clean, ignoreCase = true) }
  }

  fun sanitizeCompanySlug(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return ""

    // Match preset display name directly if typed (e.g. "EY (Ernst & Young)" -> "ey")
    presets.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.let { preset ->
      return preset.subdomain
    }

    var candidate = trimmed.lowercase(Locale.US)
    if (candidate.startsWith("https://") || candidate.startsWith("http://")) {
      candidate = runCatching { Uri.parse(candidate).host }.getOrNull().orEmpty()
    }
    if (candidate.endsWith(CLOUD_SUFFIX)) {
      candidate = candidate.removeSuffix(CLOUD_SUFFIX)
    }

    val sb = StringBuilder(candidate.length)
    for (ch in candidate) {
      if ((ch in 'a'..'z') || (ch in '0'..'9') || ch == '-') {
        sb.append(ch)
      }
    }
    return sb.toString().replace(Regex("-{2,}"), "-").trim('-')
  }

  fun buildServerUrl(rawCompany: String): String {
    val slug = sanitizeCompanySlug(rawCompany)
    return if (slug.isNotEmpty()) {
      "https://$slug$CLOUD_SUFFIX"
    } else {
      ""
    }
  }

  fun inferCompanyNameFromServerUrl(serverUrl: String): String {
    val trimmed = serverUrl.trim()
    if (trimmed.isEmpty()) return ""
    val normalized =
      if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        trimmed
      } else {
        "https://$trimmed"
      }
    val host = runCatching { Uri.parse(normalized).host?.lowercase(Locale.US) }.getOrNull().orEmpty()
    if (host.endsWith(CLOUD_SUFFIX)) {
      val slug = host.removeSuffix(CLOUD_SUFFIX).substringAfterLast('.')
      if (slug.isNotEmpty()) {
        return findPresetBySubdomain(slug)?.name ?: slug
      }
    }
    return ""
  }
}

@Composable
internal fun CompanyPickerDialog(
  currentServerUrl: String,
  currentCompanyInput: String,
  onSelectPreset: (OneStreamCompanyPreset) -> Unit,
  onApplyCustomCompany: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val mono = LocalMonoTokens.current
  val controlShape = RoundedCornerShape(mono.controlCornerRadius)
  var query by remember { mutableStateOf("") }

  val currentSlug =
    remember(currentServerUrl, currentCompanyInput) {
      val inferred = OneStreamCompanyDirectory.inferCompanyNameFromServerUrl(currentServerUrl)
      if (inferred.isNotBlank()) OneStreamCompanyDirectory.sanitizeCompanySlug(inferred)
      else OneStreamCompanyDirectory.sanitizeCompanySlug(currentCompanyInput)
    }

  val filteredPresets =
    remember(query) {
      val q = query.trim().lowercase(Locale.US)
      if (q.isEmpty()) {
        OneStreamCompanyDirectory.presets
      } else {
        OneStreamCompanyDirectory.presets.filter {
          it.name.lowercase(Locale.US).contains(q) || it.subdomain.lowercase(Locale.US).contains(q)
        }
      }
    }

  val customSlug = OneStreamCompanyDirectory.sanitizeCompanySlug(query)
  val exactPresetExists =
    customSlug.isNotEmpty() &&
      OneStreamCompanyDirectory.presets.any { it.subdomain.equals(customSlug, ignoreCase = true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.company_picker_title),
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.company_picker_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().testTag("company_picker_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          placeholder = {
            Text(
              text = stringResource(R.string.company_picker_search_hint),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.easter_egg_close),
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          },
          singleLine = true,
          shape = controlShape,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = mono.cardSurface,
              unfocusedContainerColor = mono.cardSurface,
              focusedBorderColor = MaterialTheme.colorScheme.onBackground,
              unfocusedBorderColor = mono.border,
            ),
          modifier = Modifier.fillMaxWidth().testTag("company_picker_search"),
        )

        if (customSlug.isNotEmpty() && !exactPresetExists) {
          val customUrl = OneStreamCompanyDirectory.buildServerUrl(query)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 54.dp)
                .clip(controlShape)
                .background(mono.cardMutedSurface)
                .border(1.2.dp, MaterialTheme.colorScheme.onBackground, controlShape)
                .clickable {
                  onApplyCustomCompany(query.trim())
                  onDismiss()
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("company_picker_use_custom"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.company_picker_use_typed, query.trim()),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = customUrl,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          items(filteredPresets, key = { it.subdomain }) { preset ->
            val isSelected = preset.subdomain.equals(currentSlug, ignoreCase = true)
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 54.dp)
                  .clip(controlShape)
                  .background(if (isSelected) mono.cardMutedSurface else mono.cardSurface)
                  .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else mono.borderSubtle,
                    shape = controlShape,
                  )
                  .clickable {
                    onSelectPreset(preset)
                    onDismiss()
                  }
                  .padding(horizontal = 12.dp, vertical = 9.dp)
                  .testTag("company_option_${preset.subdomain}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = preset.name,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = preset.serverUrl,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (isSelected) {
                Box(
                  modifier =
                    Modifier.size(24.dp)
                      .clip(RoundedCornerShape(6.dp))
                      .background(MaterialTheme.colorScheme.primary),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                }
              }
            }
          }
        }

        HorizontalDivider(color = mono.borderSubtle)
        Text(
          text = stringResource(R.string.company_picker_note),
          fontSize = 11.sp,
          lineHeight = 15.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {},
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("company_picker_close"),
      ) {
        Text(stringResource(R.string.whats_new_close_btn))
      }
    },
  )
}
