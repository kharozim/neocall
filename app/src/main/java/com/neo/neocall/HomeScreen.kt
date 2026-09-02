package com.neo.neocall

/*
 * Created by kharozim
 * 02/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.neo.neocall.ui.theme.NeoCallTheme
import com.neo.neocall.util.SessionUtil

@Composable
fun HomeScreen(
  onNavigateToVoiceCall: () -> Unit,
  onNavigateToSettingCall: () -> Unit,
) {

  val context = LocalContext.current
  val session = remember { SessionUtil(context) }
  var toastMessage by remember { mutableStateOf<String?>(null) }
  val activity = (context as? Activity)

  val showToast: (String) -> Unit = { message ->
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
  }
  LaunchedEffect(toastMessage) {
    toastMessage?.let {
      showToast(it)
      toastMessage = null
    }
  }

  val openCallIfSettingComplete: (() -> Unit) -> Unit = { openCall ->
    if (
      session.appId.isNullOrEmpty() ||
      session.tokenCall.isNullOrEmpty() ||
      session.channelName.isNullOrEmpty() ||
      session.userId == null ||
      session.userId == 0
    ) {
      toastMessage = "Lengkapi Setting untuk melanjutkan"
    } else {
      openCall()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF0F172A),
            Color(0xFF172554),
            Color(0xFF1E3A8A),
          )
        )
      )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 40.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = MaterialTheme.shapes.extraLarge,
      ) {
        Icon(
          imageVector = Icons.Rounded.Call,
          contentDescription = null,
          tint = Color(0xFF93C5FD),
          modifier = Modifier
            .padding(18.dp)
            .size(36.dp),
        )
      }

      Spacer(Modifier.height(20.dp))

      Text(
        text = "NeoCall App to App",
        color = Color.White,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Terhubung lebih dekat, di mana saja",
        color = Color.White.copy(alpha = 0.72f),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 6.dp),
      )

      Spacer(Modifier.height(42.dp))

      Text(
        text = "Pilih jenis panggilan",
        color = Color.White,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        text = "Mulai percakapan dengan video atau suara",
        color = Color.White.copy(alpha = 0.65f),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp, bottom = 18.dp),
      )

      CallTypeCard(
        title = "Video Call",
        description = "Panggilan dengan kamera dan suara",
        icon = Icons.Rounded.Videocam,
        accentColor = Color(0xFF60A5FA),
        onClick = {
          openCallIfSettingComplete {
            val intent = MainActivity2.createIntent(
              context = context,
              userId = session.userId ?: 0,
              appId = session.appId.orEmpty(),
              tokenCall = session.tokenCall.orEmpty(),
              channelName = session.channelName.orEmpty(),
            )
            activity?.startActivity(intent)
          }
        },
      )

      Spacer(Modifier.height(14.dp))

      CallTypeCard(
        title = "Voice Call",
        description = "Panggilan suara hemat data",
        icon = Icons.Rounded.Call,
        accentColor = Color(0xFF34D399),
        onClick = {
          openCallIfSettingComplete(onNavigateToVoiceCall)
        },
      )

      Spacer(Modifier.height(28.dp))

      OutlinedButton(
        onClick = onNavigateToSettingCall,
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = Color.White,
          containerColor = Color.White.copy(alpha = 0.08f),
        ),
      ) {
        Icon(Icons.Rounded.Settings, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text("Pengaturan Panggilan")
      }
    }
  }
}

@Composable
private fun CallTypeCard(
  title: String,
  description: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .height(112.dp),
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.cardColors(
      containerColor = Color.White.copy(alpha = 0.12f),
    ),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = accentColor.copy(alpha = 0.18f),
        shape = MaterialTheme.shapes.large,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier
            .padding(14.dp)
            .size(30.dp),
        )
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = title,
          color = Color.White,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = description,
          color = Color.White.copy(alpha = 0.65f),
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = "Buka $title",
        tint = Color.White.copy(alpha = 0.8f),
      )
    }
  }
}

@Preview(
  name = "Dashboard",
  showBackground = true,
  showSystemUi = true,
)
@Composable
private fun HomeScreenPreview() {
  NeoCallTheme(dynamicColor = false) {
    HomeScreen(
      onNavigateToVoiceCall = {},
      onNavigateToSettingCall = {},
    )
  }
}
