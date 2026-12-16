package com.example

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSession.PromptDelegate.AlertPrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.AuthPrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.BeforeUnloadPrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.ButtonPrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.ChoicePrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.PopupPrompt
import org.mozilla.geckoview.GeckoSession.PromptDelegate.PromptResponse
import org.mozilla.geckoview.GeckoSession.PromptDelegate.TextPrompt
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebResponse
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder

object GeckoRuntimeHolder {
  @Volatile
  private var runtime: GeckoRuntime? = null

  fun getOrCreate(context: Context): GeckoRuntime {
    runtime?.let { return it }
    synchronized(this) {
      runtime?.let { return it }
      val appCtx = context.applicationContext
      val created =
        try {
          val contentBlocking =
            ContentBlocking.Settings.Builder()
              .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_ALL)
              .enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.NONE)
              .antiTracking(ContentBlocking.AntiTracking.NONE)
              .build()

          val settings =
            GeckoRuntimeSettings.Builder()
              .contentBlocking(contentBlocking)
              .javaScriptEnabled(true)
              .webFontsEnabled(true)
              .enterpriseRootsEnabled(true)
              .doubleTapZoomingEnabled(true)
              .inputAutoZoomEnabled(true)
              .forceUserScalableEnabled(true)
              .build()

          GeckoRuntime.create(appCtx, settings)
        } catch (_: IllegalStateException) {
          GeckoRuntime.getDefault(appCtx)
        }
      runtime = created
      return created
    }
  }
}

fun buildOneStreamSessionSettings(isDesktopMode: Boolean): GeckoSessionSettings {
  return GeckoSessionSettings.Builder()
    .useTrackingProtection(false)
    .allowJavascript(true)
    .userAgentMode(
      if (isDesktopMode) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
      else GeckoSessionSettings.USER_AGENT_MODE_MOBILE
    )
    .viewportMode(
      if (isDesktopMode) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
      else GeckoSessionSettings.VIEWPORT_MODE_MOBILE
    )
    .build()
}

sealed class ActiveGeckoPrompt {
  data class Alert(
    val prompt: AlertPrompt,
    val result: GeckoResult<PromptResponse>,
  ) : ActiveGeckoPrompt()

  data class Confirm(
    val prompt: ButtonPrompt,
    val result: GeckoResult<PromptResponse>,
  ) : ActiveGeckoPrompt()

  data class TextInput(
    val prompt: TextPrompt,
    val result: GeckoResult<PromptResponse>,
  ) : ActiveGeckoPrompt()

  data class Choice(
    val prompt: ChoicePrompt,
    val result: GeckoResult<PromptResponse>,
  ) : ActiveGeckoPrompt()

  data class Auth(
    val prompt: AuthPrompt,
    val result: GeckoResult<PromptResponse>,
  ) : ActiveGeckoPrompt()
}

class OneStreamPromptDelegate(
  private val onPromptRequested: (ActiveGeckoPrompt) -> Unit,
) : GeckoSession.PromptDelegate {

  override fun onPopupPrompt(
    session: GeckoSession,
    prompt: PopupPrompt,
  ): GeckoResult<PromptResponse> {
    return GeckoResult.fromValue(prompt.confirm(AllowOrDeny.ALLOW))
  }

  override fun onBeforeUnloadPrompt(
    session: GeckoSession,
    prompt: BeforeUnloadPrompt,
  ): GeckoResult<PromptResponse> {
    return GeckoResult.fromValue(prompt.confirm(AllowOrDeny.ALLOW))
  }

  override fun onAlertPrompt(
    session: GeckoSession,
    prompt: AlertPrompt,
  ): GeckoResult<PromptResponse> {
    val result = GeckoResult<PromptResponse>()
    onPromptRequested(ActiveGeckoPrompt.Alert(prompt, result))
    return result
  }

  override fun onButtonPrompt(
    session: GeckoSession,
    prompt: ButtonPrompt,
  ): GeckoResult<PromptResponse> {
    val result = GeckoResult<PromptResponse>()
    onPromptRequested(ActiveGeckoPrompt.Confirm(prompt, result))
    return result
  }

  override fun onTextPrompt(
    session: GeckoSession,
    prompt: TextPrompt,
  ): GeckoResult<PromptResponse> {
    val result = GeckoResult<PromptResponse>()
    onPromptRequested(ActiveGeckoPrompt.TextInput(prompt, result))
    return result
  }

  override fun onChoicePrompt(
    session: GeckoSession,
    prompt: ChoicePrompt,
  ): GeckoResult<PromptResponse> {
    val result = GeckoResult<PromptResponse>()
    onPromptRequested(ActiveGeckoPrompt.Choice(prompt, result))
    return result
  }

  override fun onAuthPrompt(
    session: GeckoSession,
    prompt: AuthPrompt,
  ): GeckoResult<PromptResponse> {
    val result = GeckoResult<PromptResponse>()
    onPromptRequested(ActiveGeckoPrompt.Auth(prompt, result))
    return result
  }
}

@Composable
fun GeckoPromptDialogHost(
  activePrompt: ActiveGeckoPrompt?,
  onDismissed: () -> Unit,
) {
  if (activePrompt == null) return

  when (activePrompt) {
    is ActiveGeckoPrompt.Alert -> {
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.complete(activePrompt.prompt.dismiss())
          onDismissed()
        },
        title = {
          Text(activePrompt.prompt.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.app_name))
        },
        text = { Text(activePrompt.prompt.message ?: "") },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.dismiss())
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
      )
    }

    is ActiveGeckoPrompt.Confirm -> {
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.complete(activePrompt.prompt.confirm(ButtonPrompt.Type.NEGATIVE))
          onDismissed()
        },
        title = {
          Text(activePrompt.prompt.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.app_name))
        },
        text = { Text(activePrompt.prompt.message ?: "") },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.confirm(ButtonPrompt.Type.POSITIVE))
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.confirm(ButtonPrompt.Type.NEGATIVE))
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }

    is ActiveGeckoPrompt.TextInput -> {
      var inputText by remember(activePrompt) {
        mutableStateOf(activePrompt.prompt.defaultValue ?: "")
      }
      AlertDialog(
        onDismissRequest = {
          activePrompt.result.complete(activePrompt.prompt.dismiss())
          onDismissed()
        },
        title = {
          Text(activePrompt.prompt.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.app_name))
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!activePrompt.prompt.message.isNullOrBlank()) {
              Text(activePrompt.prompt.message ?: "")
            }
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.confirm(inputText))
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.dismiss())
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }

    is ActiveGeckoPrompt.Choice -> {
      val flatChoices = remember(activePrompt) {
        flattenChoices(activePrompt.prompt.choices)
      }
      val isMultiple = activePrompt.prompt.type == ChoicePrompt.Type.MULTIPLE
      val selectedIds = remember(activePrompt) {
        mutableStateListOf<String>().apply {
          flatChoices.filter { it.selected && it.id != null }.forEach { add(it.id) }
        }
      }

      AlertDialog(
        onDismissRequest = {
          activePrompt.result.complete(activePrompt.prompt.dismiss())
          onDismissed()
        },
        title = {
          Text(
            activePrompt.prompt.title?.takeIf { it.isNotBlank() }
              ?: activePrompt.prompt.message?.takeIf { it.isNotBlank() }
              ?: stringResource(R.string.prompt_select_option)
          )
        },
        text = {
          LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
            items(flatChoices) { choice ->
              if (choice.separator) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
              } else {
                val choiceId = choice.id ?: choice.label ?: ""
                val isChecked = selectedIds.contains(choiceId)
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .clickable(enabled = !choice.disabled) {
                        if (isMultiple) {
                          if (isChecked) selectedIds.remove(choiceId) else selectedIds.add(choiceId)
                        } else {
                          activePrompt.result.complete(activePrompt.prompt.confirm(choice))
                          onDismissed()
                        }
                      }
                      .padding(horizontal = 4.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (isMultiple) {
                    Checkbox(
                      checked = isChecked,
                      onCheckedChange = null,
                      enabled = !choice.disabled,
                    )
                  } else {
                    RadioButton(
                      selected = isChecked,
                      onClick = null,
                      enabled = !choice.disabled,
                    )
                  }
                  Text(
                    text = choice.label ?: choiceId,
                    color =
                      if (choice.disabled) MaterialTheme.colorScheme.onSurfaceVariant
                      else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                  )
                }
              }
            }
          }
        },
        confirmButton = {
          if (isMultiple) {
            TextButton(
              onClick = {
                activePrompt.result.complete(activePrompt.prompt.confirm(selectedIds.toTypedArray()))
                onDismissed()
              }
            ) {
              Text(stringResource(R.string.prompt_ok))
            }
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.dismiss())
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }

    is ActiveGeckoPrompt.Auth -> {
      var username by remember(activePrompt) {
        mutableStateOf(activePrompt.prompt.authOptions.username ?: "")
      }
      var password by remember(activePrompt) {
        mutableStateOf(activePrompt.prompt.authOptions.password ?: "")
      }
      val passwordOnly =
        (activePrompt.prompt.authOptions.flags and AuthPrompt.AuthOptions.Flags.ONLY_PASSWORD) != 0

      AlertDialog(
        onDismissRequest = {
          activePrompt.result.complete(activePrompt.prompt.dismiss())
          onDismissed()
        },
        title = {
          Text(
            activePrompt.prompt.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.authentication_header),
            fontWeight = FontWeight.SemiBold,
          )
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!activePrompt.prompt.message.isNullOrBlank()) {
              Text(activePrompt.prompt.message ?: "", style = MaterialTheme.typography.bodySmall)
            }
            if (!passwordOnly) {
              OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text(stringResource(R.string.prompt_username)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
            OutlinedTextField(
              value = password,
              onValueChange = { password = it },
              label = { Text(stringResource(R.string.prompt_password)) },
              singleLine = true,
              visualTransformation = PasswordVisualTransformation(),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        },
        confirmButton = {
          TextButton(
            onClick = {
              val response =
                if (passwordOnly) activePrompt.prompt.confirm(password)
                else activePrompt.prompt.confirm(username, password)
              activePrompt.result.complete(response)
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.prompt_ok))
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              activePrompt.result.complete(activePrompt.prompt.dismiss())
              onDismissed()
            }
          ) {
            Text(stringResource(R.string.vpn_dialog_cancel))
          }
        },
      )
    }
  }
}

private fun flattenChoices(
  choices: Array<ChoicePrompt.Choice>?,
): List<ChoicePrompt.Choice> {
  if (choices == null) return emptyList()
  val out = mutableListOf<ChoicePrompt.Choice>()
  for (choice in choices) {
    out.add(choice)
    val children = choice.items
    if (!children.isNullOrEmpty()) {
      out.addAll(flattenChoices(children))
    }
  }
  return out
}

suspend fun saveAndOpenExternalResponse(
  context: Context,
  response: WebResponse,
): Result<String> =
  withContext(Dispatchers.IO) {
    val bodyStream = response.body
      ?: return@withContext Result.failure(IllegalStateException("Empty download stream"))

    try {
      val contentDisposition =
        response.headers.entries
          .firstOrNull { it.key.equals("Content-Disposition", ignoreCase = true) }
          ?.value
      val rawContentType =
        response.headers.entries
          .firstOrNull { it.key.equals("Content-Type", ignoreCase = true) }
          ?.value
          ?.substringBefore(';')
          ?.trim()

      val fileName = extractFileName(contentDisposition, response.uri, rawContentType)
      val downloadsDir = File(context.cacheDir, "downloads").apply { mkdirs() }
      val targetFile = File(downloadsDir, fileName)

      bodyStream.use { input ->
        FileOutputStream(targetFile).use { output ->
          input.copyTo(output)
        }
      }

      val mimeType =
        rawContentType?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
          ?: MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(targetFile.extension.lowercase())
          ?: "*/*"

      val contentUri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.provider",
          targetFile,
        )

      val viewIntent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(contentUri, mimeType)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

      withContext(Dispatchers.Main) {
        try {
          context.startActivity(viewIntent)
        } catch (_: Exception) {
          val chooser =
            Intent.createChooser(viewIntent, fileName)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(chooser)
        }
      }

      Result.success(fileName)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

private fun extractFileName(
  contentDisposition: String?,
  uri: String?,
  mimeType: String?,
): String {
  if (!contentDisposition.isNullOrBlank()) {
    val utf8Match = Regex("""filename\*=UTF-8''([^;\s]+)""", RegexOption.IGNORE_CASE).find(contentDisposition)
    if (utf8Match != null) {
      val decoded = runCatching { URLDecoder.decode(utf8Match.groupValues[1], "UTF-8") }.getOrNull()
      if (!decoded.isNullOrBlank()) {
        return decoded.replace(Regex("[^A-Za-z0-9._ -]"), "_")
      }
    }
    val plainMatch = Regex("""filename="?([^";]+)"?""", RegexOption.IGNORE_CASE).find(contentDisposition)
    if (plainMatch != null && plainMatch.groupValues[1].isNotBlank()) {
      return plainMatch.groupValues[1].trim().replace(Regex("[^A-Za-z0-9._ -]"), "_")
    }
  }

  val pathSegment = uri?.substringBefore('?')?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
  if (!pathSegment.isNullOrBlank() && pathSegment.contains('.')) {
    return pathSegment.replace(Regex("[^A-Za-z0-9._ -]"), "_")
  }

  val ext =
    mimeType?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }?.takeIf { it.isNotBlank() }
      ?: "bin"
  return "OneStream_Document_${System.currentTimeMillis()}.$ext"
}
