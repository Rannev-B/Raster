package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.GeminiModelTier
import com.example.model.GeminiUiState
import com.example.ui.components.SwissTag
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LocalSwissTokens
import com.example.ui.theme.SpaceGroteskFamily
import com.example.viewmodel.LauncherUiState

@Composable
fun GeminiConsoleOverlay(
  state: LauncherUiState,
  onClose: () -> Unit,
  onSendPrompt: (String) -> Unit,
  onClearChat: () -> Unit,
  onAttachImage: (String?) -> Unit,
  onSelectModelTier: (GeminiModelTier) -> Unit,
  onSaveToMemo: (String) -> Unit,
) {
  BackHandler(onBack = onClose)

  val tokens = LocalSwissTokens.current
  val palette = tokens.colors
  val strings = LocalStrings.current
  var inputText by remember { mutableStateOf("") }
  var savedMessageId by remember { mutableStateOf<String?>(null) }
  val listState = rememberLazyListState()

  val photoPicker =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
      onAttachImage(uri?.toString())
    }

  LaunchedEffect(state.geminiMessages.size, state.geminiUiState) {
    if (state.geminiMessages.isNotEmpty()) {
      listState.animateScrollToItem(state.geminiMessages.lastIndex)
    }
  }

  val btnShape = RoundedCornerShape(tokens.cornerRadius.coerceAtMost(6.dp))

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(palette.canvas)
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
    ) {
      Spacer(Modifier.height(8.dp))

      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = strings.geminiTitle,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = palette.onCanvas,
          )
          Text(
            text = strings.geminiSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onCanvas.copy(alpha = 0.65f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (state.geminiMessages.isNotEmpty()) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(42.dp)
                  .clip(btnShape)
                  .background(palette.surface)
                  .border(1.dp, palette.border, btnShape)
                  .clickable(onClick = onClearChat),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = strings.geminiClearChat,
                tint = palette.onSurface,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(42.dp)
                .clip(btnShape)
                .background(palette.inverseSurface)
                .border(1.dp, palette.border, btnShape)
                .clickable(onClick = onClose)
                .testTag("close_gemini_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.closeBtn,
              tint = palette.onInverse,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      // Model Tier Switcher
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GeminiModelTier.entries.forEach { tier ->
          val active = state.config.geminiModelTier == tier
          Box(
            modifier =
              Modifier.clip(btnShape)
                .background(if (active) palette.inverseSurface else palette.surface)
                .border(1.dp, palette.border, btnShape)
                .clickable { onSelectModelTier(tier) }
                .padding(horizontal = 12.dp, vertical = 7.dp),
          ) {
            Text(
              text = tier.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (active) palette.onInverse else palette.onSurface,
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      // Conversation Stream
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
      ) {
        if (state.geminiMessages.isEmpty() && state.geminiUiState is GeminiUiState.Idle) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(btnShape)
                  .background(palette.surface)
                  .border(1.dp, palette.border, btnShape)
                  .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = strings.geminiEmptyHint,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurface,
              )
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                strings.geminiQuickPrompts.forEach { (chipLabel, promptText) ->
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(btnShape)
                        .background(palette.surfaceAlt)
                        .border(1.dp, palette.border, btnShape)
                        .clickable { onSendPrompt(promptText) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = chipLabel,
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.onSurface,
                    )
                    Text(
                      text = "↗",
                      style = MaterialTheme.typography.labelMedium,
                      color = palette.onSurfaceMuted,
                    )
                  }
                }
              }
            }
          }
        }

        items(state.geminiMessages, key = { it.id }) { msg ->
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .clip(btnShape)
                .background(if (msg.isUser) palette.inverseSurface else palette.surface)
                .border(1.dp, palette.border, btnShape)
                .padding(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              SwissTag(
                text = if (msg.isUser) "USER" else "GEMINI",
                backgroundColor =
                  if (msg.isUser) palette.accent else palette.surfaceAlt,
                contentColor =
                  if (msg.isUser) palette.onAccent else palette.onSurface,
              )
              if (!msg.isUser) {
                Row(
                  modifier =
                    Modifier.clip(btnShape)
                      .border(1.dp, palette.border, btnShape)
                      .clickable {
                        val line = msg.text.lineSequence().firstOrNull { it.isNotBlank() } ?: msg.text
                        onSaveToMemo(line.take(80))
                        savedMessageId = msg.id
                      }
                      .padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.BookmarkAdd,
                    contentDescription = strings.geminiSaveMemo,
                    tint = palette.onSurface,
                    modifier = Modifier.size(13.dp),
                  )
                  Text(
                    text =
                      if (savedMessageId == msg.id) strings.geminiSavedToMemo
                      else strings.geminiSaveMemo,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onSurface,
                  )
                }
              }
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = msg.text,
              style = MaterialTheme.typography.bodyLarge,
              color = if (msg.isUser) palette.onInverse else palette.onSurface,
            )
          }
        }

        when (val ui = state.geminiUiState) {
          is GeminiUiState.Loading -> {
            item {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(btnShape)
                    .background(palette.surface)
                    .border(1.dp, palette.border, btnShape)
                    .padding(12.dp),
              ) {
                Text("GEMINI // ...", style = MaterialTheme.typography.labelSmall, color = palette.onSurfaceMuted)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth(),
                  color = palette.accent,
                  trackColor = palette.surfaceAlt,
                )
              }
            }
          }
          is GeminiUiState.Streaming -> {
            item {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(btnShape)
                    .background(palette.surface)
                    .border(1.5.dp, palette.accent, btnShape)
                    .padding(12.dp),
              ) {
                SwissTag(
                  text = "GEMINI // STREAM",
                  backgroundColor = palette.accent,
                  contentColor = palette.onAccent,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                  text = ui.text,
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.onSurface,
                )
              }
            }
          }
          is GeminiUiState.Error -> {
            item {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(btnShape)
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, btnShape)
                    .padding(12.dp),
              ) {
                SwissTag(
                  text = "ERROR",
                  backgroundColor = palette.inverseSurface,
                  contentColor = palette.onInverse,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  text = ui.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.onSurface,
                )
              }
            }
          }
          else -> Unit
        }
      }

      // Attached Image Preview
      if (!state.geminiAttachedImageUri.isNullOrBlank()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(bottom = 8.dp)
              .clip(btnShape)
              .background(palette.surface)
              .border(1.dp, palette.border, btnShape)
              .padding(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AsyncImage(
              model = state.geminiAttachedImageUri,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(40.dp).clip(btnShape),
            )
            Text(
              text = strings.geminiAttachImage,
              style = MaterialTheme.typography.labelMedium,
              color = palette.onSurface,
            )
          }
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = strings.clearBtn,
            tint = palette.onSurface,
            modifier = Modifier.size(20.dp).clickable { onAttachImage(null) },
          )
        }
      }

      // Prompt Input Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(btnShape)
              .background(palette.surface)
              .border(1.dp, palette.border, btnShape)
              .clickable {
                photoPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Image,
            contentDescription = strings.geminiAttachImage,
            tint = palette.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .clip(btnShape)
              .background(palette.surface)
              .border(1.dp, palette.border, btnShape)
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          BasicTextField(
            value = inputText,
            onValueChange = { inputText = it },
            singleLine = true,
            cursorBrush = SolidColor(palette.accent),
            textStyle =
              TextStyle(
                fontFamily = InterFamily,
                fontSize = 14.sp,
                color = palette.onSurface,
              ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions =
              KeyboardActions(
                onSend = {
                  if (inputText.isNotBlank()) {
                    onSendPrompt(inputText)
                    inputText = ""
                  }
                }
              ),
            decorationBox = { inner ->
              if (inputText.isEmpty()) {
                Text(
                  text = strings.geminiInputHint,
                  style = MaterialTheme.typography.bodyMedium,
                  color = palette.onSurfaceMuted,
                  maxLines = 1,
                )
              }
              inner()
            },
            modifier = Modifier.fillMaxWidth().testTag("gemini_prompt_input"),
          )
        }

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(48.dp)
              .clip(btnShape)
              .background(palette.inverseSurface)
              .border(1.dp, palette.border, btnShape)
              .clickable {
                if (inputText.isNotBlank()) {
                  onSendPrompt(inputText)
                  inputText = ""
                }
              }
              .padding(horizontal = 14.dp)
              .testTag("gemini_send_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = strings.geminiAskCta,
            tint = palette.onInverse,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
