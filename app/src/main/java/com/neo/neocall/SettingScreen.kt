package com.neo.neocall

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neo.neocall.ui.theme.NeoCallTheme
import com.neo.neocall.util.SessionUtil

@Composable
fun SettingScreen(onBack: () -> Unit) {
  val context = androidx.compose.ui.platform.LocalContext.current
  val sharedPref = remember { SessionUtil(context) }

  var savedAppId by rememberSaveable { mutableStateOf("") }
  var savedUserId by rememberSaveable { mutableStateOf<Int?>(null) }
  var savedTokenCall by rememberSaveable { mutableStateOf("") }
  var savedChannelName by rememberSaveable { mutableStateOf("") }

  var appIdInput by rememberSaveable { mutableStateOf("") }
  var userIdInput by rememberSaveable { mutableStateOf("") }
  var tokenCallInput by rememberSaveable { mutableStateOf("") }
  var channelNameInput by rememberSaveable { mutableStateOf("") }
  var feedbackMessage by rememberSaveable { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    savedAppId = sharedPref.appId.orEmpty()
    savedTokenCall = sharedPref.tokenCall.orEmpty()
    savedChannelName = sharedPref.channelName.orEmpty()
    savedUserId = sharedPref.userId?.takeIf { it != 0 }

    appIdInput = savedAppId
    tokenCallInput = savedTokenCall
    channelNameInput = savedChannelName
    userIdInput = savedUserId?.toString().orEmpty()
  }

  val isConfigured = savedAppId.isNotBlank() &&
    savedTokenCall.isNotBlank() &&
    savedChannelName.isNotBlank() &&
    savedUserId != null

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF0F172A),
            Color(0xFF172554),
            Color(0xFF1E3A8A),
          )
        )
      )
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      SettingHeader(onBack = onBack)

      ConfigurationSummary(
        appId = savedAppId,
        tokenCall = savedTokenCall,
        channelName = savedChannelName,
        userId = savedUserId,
        isConfigured = isConfigured,
      )

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Detail koneksi",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
          )
          Text(
            text = "Masukkan kredensial panggilan yang diberikan oleh administrator.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
          )

          Spacer(Modifier.height(2.dp))

          SettingsTextField(
            value = appIdInput,
            onValueChange = {
              appIdInput = it.withoutLineBreaks()
              feedbackMessage = null
            },
            label = "App ID",
            singleLine = false,
            minLines = 2,
            maxLines = 4,
          )

          SettingsTextField(
            value = tokenCallInput,
            onValueChange = {
              tokenCallInput = it.withoutLineBreaks()
              feedbackMessage = null
            },
            label = "Token Call",
            singleLine = false,
            minLines = 3,
            maxLines = 6,
          )

          SettingsTextField(
            value = channelNameInput,
            onValueChange = {
              channelNameInput = it
              feedbackMessage = null
            },
            label = "Channel Name",
          )

          SettingsTextField(
            value = userIdInput,
            onValueChange = {
              userIdInput = it.filter(Char::isDigit)
              feedbackMessage = null
            },
            label = "User ID",
            keyboardType = KeyboardType.Number,
          )

          feedbackMessage?.let { message ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 2.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = message,
                color = Color(0xFF047857),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }

          Button(
            onClick = {
              savedAppId = appIdInput.trim()
              savedTokenCall = tokenCallInput.trim()
              savedChannelName = channelNameInput.trim()
              savedUserId = userIdInput.toIntOrNull()?.takeIf { it != 0 }

              sharedPref.appId = savedAppId.ifBlank { null }
              sharedPref.tokenCall = savedTokenCall.ifBlank { null }
              sharedPref.channelName = savedChannelName.ifBlank { null }
              sharedPref.userId = savedUserId

              appIdInput = savedAppId
              tokenCallInput = savedTokenCall
              channelNameInput = savedChannelName
              userIdInput = savedUserId?.toString().orEmpty()
              feedbackMessage = "Pengaturan berhasil disimpan"
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          ) {
            Icon(Icons.Rounded.Save, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Simpan Pengaturan", fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = {
              appIdInput = ""
              userIdInput = ""
              tokenCallInput = ""
              channelNameInput = ""
              feedbackMessage = "Form berhasil dikosongkan"
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
          ) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Kosongkan Form")
          }
        }
      }

      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun SettingHeader(onBack: () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      color = Color.White.copy(alpha = 0.12f),
      shape = MaterialTheme.shapes.large,
    ) {
      IconButton(onClick = onBack) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Kembali",
          tint = Color.White,
        )
      }
    }

    Column(modifier = Modifier.padding(start = 14.dp)) {
      Text(
        text = "Pengaturan Panggilan",
        color = Color.White,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Kelola koneksi NeoCall",
        color = Color.White.copy(alpha = 0.65f),
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  }
}

@Composable
private fun ConfigurationSummary(
  appId: String,
  tokenCall: String,
  channelName: String,
  userId: Int?,
  isConfigured: Boolean,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color(0xFF60A5FA).copy(alpha = 0.18f),
          shape = MaterialTheme.shapes.medium,
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = Color(0xFF93C5FD),
            modifier = Modifier
              .padding(10.dp)
              .size(24.dp),
          )
        }
        Text(
          text = "Konfigurasi aktif",
          color = Color.White,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 12.dp),
        )
        Surface(
          color = if (isConfigured) Color(0xFF10B981).copy(alpha = 0.2f)
          else Color(0xFFF59E0B).copy(alpha = 0.2f),
          shape = MaterialTheme.shapes.large,
        ) {
          Text(
            text = if (isConfigured) "Siap" else "Belum lengkap",
            color = if (isConfigured) Color(0xFF6EE7B7) else Color(0xFFFCD34D),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SummaryItem("App ID", appId)
          SummaryItem("Token Call", tokenCall)
          SummaryItem("Channel Name", channelName)
          SummaryItem("User ID", userId?.toString().orEmpty())
        }
      }
    }
  }
}

@Composable
private fun SummaryItem(label: String, value: String) {
  Column {
    Text(
      text = label,
      color = Color.White.copy(alpha = 0.55f),
      style = MaterialTheme.typography.labelMedium,
    )
    Text(
      text = value.ifBlank { "-" },
      color = Color.White,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.padding(top = 2.dp),
    )
  }
}

private fun String.withoutLineBreaks(): String = filterNot { it == '\n' || it == '\r' }

@Composable
private fun SettingsTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = singleLine,
    minLines = minLines,
    maxLines = maxLines,
    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboardType),
    colors = OutlinedTextFieldDefaults.colors(
      focusedTextColor = Color(0xFF0F172A),
      unfocusedTextColor = Color(0xFF0F172A),
      disabledTextColor = Color(0xFF64748B),
      cursorColor = Color(0xFF2563EB),
      focusedLabelColor = Color(0xFF2563EB),
      unfocusedLabelColor = Color(0xFF475569),
      focusedBorderColor = Color(0xFF2563EB),
      unfocusedBorderColor = Color(0xFF94A3B8),
      focusedContainerColor = Color.White,
      unfocusedContainerColor = Color.White,
    ),
    modifier = Modifier.fillMaxWidth(),
  )
}

@Preview(
  name = "Pengaturan Panggilan",
  showBackground = true,
  showSystemUi = true,
)
@Preview(
  name = "Pengaturan Panggilan - Dark",
  showBackground = true,
  showSystemUi = true,
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SettingScreenPreview() {
  NeoCallTheme(dynamicColor = false) {
    SettingScreen(onBack = {})
  }
}
