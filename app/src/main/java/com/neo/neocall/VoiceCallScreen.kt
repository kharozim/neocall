//package com.neo.neocall
//
//import android.Manifest
//import android.app.Activity
//import android.content.ContentValues.TAG
//import android.content.pm.PackageManager
//import android.util.Log
//import android.view.WindowManager
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.rounded.CallEnd
//import androidx.compose.material.icons.rounded.Close
//import androidx.compose.material.icons.rounded.Mic
//import androidx.compose.material.icons.rounded.MicOff
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Icon
//import androidx.compose.material3.OutlinedButton
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.core.content.ContextCompat
//import com.neo.neocall.util.SessionUtil
//import com.neo.videocall_service.VideoCallService
//
//private val CALL_PERMISSIONS = arrayOf(
//  Manifest.permission.RECORD_AUDIO,
//)
//
//@Composable
//fun VoiceCallScreen(onBack: () -> Unit) {
//  val context = LocalContext.current.applicationContext
//  val activity = context as? Activity
//  val session = remember { SessionUtil(context) }
//
//  DisposableEffect(key1 = Unit) {
//    activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
//    onDispose {
//      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
//    }
//  }
//
//  UIRequirePermissions(
//    permissions = CALL_PERMISSIONS,
//    onPermissionDenied = { requester ->
//      // Tampilkan layar permintaan/penolakan izin
//      AlertScreen(requester)
//    },
//    onPermissionGranted = {
//      val videoService: VideoCallService = remember { VideoCallService.build() }
//
//      DisposableEffect(key1 = videoService) {
//        videoService.initializeAndJoinChannel(
//          appContext = context,
//          appId = session.appId.orEmpty(),
//          channelName = session.channelName.orEmpty(),
//          uid = session.userId ?: System.currentTimeMillis().toInt(),
//          token = session.tokenCall.orEmpty(),
//          isAudioOnly = true,
//        )
//        onDispose {
//          videoService.leaveChannel()
//        }
//      }
//
//      CallScreen(videoService = videoService, onBack = onBack)
//    }
//  )
//}
//
///**
// * Helper Function for Permission Check
// */
//@Composable
//private fun UIRequirePermissions(
//  permissions: Array<String>,
//  onPermissionGranted: @Composable () -> Unit,
//  onPermissionDenied: @Composable (requester: () -> Unit) -> Unit,
//) {
//  Log.d(TAG, "UIRequirePermissions: ")
//  val context = LocalContext.current
//
//  var grantState by remember {
//    mutableStateOf(permissions.all {
//      ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
//    })
//  }
//
//  if (grantState) onPermissionGranted()
//  else {
//    val launcher = rememberLauncherForActivityResult(
//      contract = ActivityResultContracts.RequestMultiplePermissions(),
//      onResult = {
//        grantState = !it.containsValue(false)
//      }
//    )
//    onPermissionDenied {
//      Log.d(TAG, "launcher.launch")
//      launcher.launch(permissions)
//    }
//  }
//}
//
//
//@Composable
//private fun CallScreen(videoService: VideoCallService, onBack: () -> Unit) {
//  val remoteUids by videoService.remoteUids.collectAsState()
//  val isCallEnd by videoService.onCallEnd.collectAsState()
//
//  Scaffold { inner ->
//    Column(
//      modifier = Modifier
//        .fillMaxSize()
//        .padding(inner)
//    ) {
//      // 1. Tampilan Video Remote
//      Column(
//        modifier = Modifier
//          .weight(1f)
//          .fillMaxWidth(),
//        verticalArrangement = Arrangement.Center,
//      ) {
//        when {
//          remoteUids.isEmpty() && !isCallEnd -> {
//            Text(
//              "Calling...",
//              modifier = Modifier
//                .fillMaxWidth(),
//              textAlign = TextAlign.Center,
//              fontSize = 20.sp
//            )
//          }
//
//          isCallEnd -> {
//
//          }
//
//          else -> {
//            remoteUids.forEach {
//              Column(
//                modifier = Modifier
//                  .weight(1f)
//                  .fillMaxWidth(),
//                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
//              ) {
//                Text(
//                  "User $it", modifier = Modifier.fillMaxWidth(),
//                  textAlign = TextAlign.Center,
//                  fontSize = 24.sp
//                )
//                Image(
//                  painter = painterResource(R.drawable.round_account_circle),
//                  contentDescription = null,
//                  Modifier.size(140.dp)
//                )
//                Text(
//                  "Joined", modifier = Modifier.fillMaxWidth(),
//                  textAlign = TextAlign.Center,
//                  fontSize = 20.sp
//                )
//              }
//            }
//
//          }
//        }
//      }
//      // 3. Kontrol
//      ControlButtons(videoService, onBack)
//    }
//  }
//}
//
//
//@Composable
//private fun ControlButtons(videoService: VideoCallService, onBack: () -> Unit) {
//  // State Mute
//  val isMuted by videoService.isMuted.collectAsState()
//  val isCallEnd by videoService.onCallEnd.collectAsState()
//
//  Row(
//    modifier = Modifier
//      .fillMaxWidth()
//      .padding(16.dp),
//    horizontalArrangement = Arrangement.SpaceEvenly,
//    verticalAlignment = Alignment.CenterVertically
//  ) {
//
//    if (!isCallEnd) {
//      OutlinedButton(
//        onClick = { videoService.toggleMute(!isMuted) },
//        shape = CircleShape,
//        modifier = Modifier.size(50.dp),
//        contentPadding = PaddingValues(0.dp),
//        border = ButtonDefaults.outlinedButtonBorder(false),
//        colors = ButtonDefaults.outlinedButtonColors()
//          .copy(
//            containerColor =
//              if (isMuted) Color.Blue.copy(alpha = 0.8f)
//              else Color.White.copy(0.8f)
//          ),
//      ) {
//        if (isMuted) {
//          Icon(Icons.Rounded.MicOff, contentDescription = "Tap to unmute mic", tint = Color.White)
//        } else {
//          Icon(Icons.Rounded.Mic, contentDescription = "Tap to mute mic", tint = Color.Blue)
//        }
//      }
//    }
//
//    // Tombol Akhiri Panggilan
//    OutlinedButton(
//      onClick = onBack,
//      colors = ButtonDefaults.outlinedButtonColors()
//        .copy(containerColor = Color.Red.copy(alpha = 0.8f)),
//      shape = CircleShape,
//      modifier = Modifier.size(70.dp),
//      contentPadding = PaddingValues(0.dp),
//      border = ButtonDefaults.outlinedButtonBorder(false),
//    ) {
//      if (isCallEnd) {
//        Icon(
//          Icons.Rounded.Close,
//          contentDescription = "Tap to disconnect Call",
//          tint = Color.White
//        )
//      } else {
//        Icon(
//          Icons.Rounded.CallEnd,
//          contentDescription = "Tap to disconnect Call",
//          tint = Color.White
//        )
//      }
//    }
//
//    if (!isCallEnd) {
//      Spacer(Modifier.size(50.dp))
//    }
//  }
//}
//
//@Composable
//private fun AlertScreen(requester: () -> Unit) {
//  Box(
//    modifier = Modifier.fillMaxSize(),
//    contentAlignment = Alignment.Center
//  ) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//      Text(
//        "Izin Mikrofon Diperlukan untuk Panggilan.",
//        modifier = Modifier.padding(16.dp)
//      )
//      Button(onClick = {
//        // Coba luncurkan permintaan izin lagi
//        requester()
//      }) {
//        Text("Beri Izin")
//      }
//    }
//  }
//}
