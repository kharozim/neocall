package com.neo.neocall

/*
 * Created by kharozim
 * 02/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.neo.neocall.util.SessionUtil

@Composable
fun HomeScreen(
  onNavigateToVideoCall: () -> Unit,
  onNavigateToVoiceCall: () -> Unit,
  onNavigateToSettingCall: () -> Unit,
) {

  val context = LocalContext.current
  val session = remember { SessionUtil(context) }
  var toastMessage by remember { mutableStateOf<String?>(null) }
  val activity = (context as? Activity)

  // Fungsi Toast Helper (seperti yang dijelaskan sebelumnya)
  val showToast: (String) -> Unit = { message ->
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
  }
  LaunchedEffect(toastMessage) {
    toastMessage?.let {
      showToast(it)
      toastMessage = null
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(
      text = "Pilih Jenis Panggilan",
      style = MaterialTheme.typography.headlineMedium,
      modifier = Modifier.padding(bottom = 48.dp)
    )

    // --- Tombol Video Call ---
    Button(
      onClick = {
        if (session.appId.isNullOrEmpty() || session.tokenCall.isNullOrEmpty() || session.channelName.isNullOrEmpty() || session.userId == null || session.userId == 0) {
          toastMessage = "Lengkapi Setting untuk melanjutkan"
          return@Button
        }
        val intent = MainActivity2.createIntent(
          context = context,
          userId = session.userId ?: 0,
          appId = session.appId.orEmpty(),
          tokenCall = session.tokenCall.orEmpty(),
          channelName = session.channelName.orEmpty(),
        )
        activity?.startActivity(intent)
//        onNavigateToVideoCall()
      },
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
    ) {
      Text("Video Call (A/V)")
    }

    // --- Tombol Request Call ---
    Button(
      onClick = {
        val intent = Intent(context, HitCallActivity::class.java)
        activity?.startActivity(intent)
      },
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
    ) {
      Text("Request Call")
    }

    // --- Tombol Voice Call ---
    Button(
      onClick = {
        if (session.appId.isNullOrEmpty() || session.tokenCall.isNullOrEmpty() || session.channelName.isNullOrEmpty() || session.userId == null || session.userId == 0) {
          toastMessage = "Lengkapi Setting untuk melanjutkan"
          return@Button
        }
        onNavigateToVoiceCall()
      },
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
    ) {
      Text("Voice Call (Audio Only)")
    }

    // --- Tombol Setting Call ---
    Button(
      onClick = onNavigateToSettingCall,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)
    ) {
      Text("Setting (server)")
    }
  }
}