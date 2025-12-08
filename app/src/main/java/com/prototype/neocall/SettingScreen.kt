package com.prototype.neocall

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prototype.neocall.util.SessionUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SettingScreen(onBack: () -> Unit) {
  val context = LocalContext.current
  val sharedPref = remember { SessionUtil(context) }

  var appId by rememberSaveable { mutableStateOf<String?>(null) }
  var userId by rememberSaveable { mutableStateOf<Int?>(null) }
  var tokenCall by rememberSaveable { mutableStateOf<String?>(null) }
  var channelName by rememberSaveable { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    appId = sharedPref.appId
    tokenCall = sharedPref.tokenCall
    channelName = sharedPref.channelName
    userId = sharedPref.userId
  }

  Scaffold { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(horizontal = 24.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.Center,
    ) {
      Text("appId: \n$appId")
      Text(
        "token call: \n$tokenCall",
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      Text("channel name: \n$channelName")
      Text("User ID: \n$userId")
      Spacer(modifier = Modifier.height(24.dp))

      SettingsTextField(
        value = appId.orEmpty(),
        onValueChange = {
          appId = it
          sharedPref.appId = appId
        },
        label = "App ID",
      )

      SettingsTextField(
        value = tokenCall.orEmpty(),
        onValueChange = {
          tokenCall = it
          sharedPref.tokenCall = tokenCall
        },
        label = "Token Call",
      )

      SettingsTextField(
        value = channelName.orEmpty(),
        onValueChange = {
          channelName = it
          sharedPref.channelName = channelName
        },
        label = "Channel Name",
      )

      SettingsTextField(
        value = (userId ?: 0).toString(),
        onValueChange = {
          userId = it.toIntOrNull()
          sharedPref.userId = userId
        },
        label = "User ID",
        keyboardType = KeyboardType.Number
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
      ) {
        Button(onClick = onBack) {
          Text("Kembali")
        }
        Button(onClick = {
          appId = null
          userId = null
          tokenCall = null
          channelName = null
          sharedPref.clear()
        }) {
          Text("Reset")
        }
      }
    }
  }
}

@Composable
private fun SettingsTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboardType),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp)
  )
}