//package com.neo.neocall
//
//import android.app.Activity
//import android.content.ContentValues.TAG
//import android.content.pm.PackageManager
//import android.util.Log
//import android.view.SurfaceView
//import android.view.View
//import android.view.WindowManager
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.rounded.CallEnd
//import androidx.compose.material.icons.rounded.Mic
//import androidx.compose.material.icons.rounded.MicOff
//import androidx.compose.material.icons.rounded.Videocam
//import androidx.compose.material.icons.rounded.VideocamOff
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
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.core.content.ContextCompat
//import com.neo.neocall.util.SessionUtil
//import com.neo.videocall_service.VideoCallService
//
//private val CALL_PERMISSIONS = arrayOf(
//  android.Manifest.permission.RECORD_AUDIO,
//  android.Manifest.permission.CAMERA
//)
//
//@Composable
//fun VideoCallScreen(onBack: () -> Unit) {
//  val context = LocalContext.current.applicationContext
//  val activity = context as? Activity
//  val session = remember { SessionUtil(context) }
//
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
//          token = session.tokenCall.orEmpty()
//        )
//        onDispose {
//          videoService.leaveChannel()
//        }
//      }
//
//      CallScreen(videoService = videoService, onEndCall = onBack)
//    }
//  )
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
//        "Izin Kamera & Mikrofon Diperlukan untuk Panggilan Video.",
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
//private fun CallScreen(videoService: VideoCallService, onEndCall: () -> Unit) {
//  // State untuk Remote User ID (Harusnya di-handle dinamis oleh Service)
//  // Catatan: Untuk proyek nyata, Anda memerlukan StateFlow/LiveData di dalam VideoCallServiceImpl
//  val remoteUids by videoService.remoteUids.collectAsState()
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
//        verticalArrangement = Arrangement.Center
//      ) {
//        if (remoteUids.isEmpty()) {
//          Text(
//            "Menunggu partisipan...",
//            modifier = Modifier
//              .fillMaxWidth(),
//            textAlign = TextAlign.Center,
//          )
//        } else {
//          remoteUids.forEach {
//            RemoteVideoView(
//              videoService, it, modifier = Modifier
//                .weight(1f)
//                .fillMaxWidth()
//            )
//          }
//        }
//      }
//
//      // 2. Tampilan Video Lokal (kecil di sudut atau di bawah)
//      LocalVideoView(
//        videoService, modifier = Modifier
//          .height(150.dp)
//          .width(120.dp)
//      )
//
//      // 3. Kontrol
//      ControlButtons(videoService, onEndCall)
//    }
//  }
//}
//
//@Composable
//private fun LocalVideoView(videoService: VideoCallService, modifier: Modifier = Modifier) {
//  // ⭐ Menggunakan AndroidView untuk menyematkan SurfaceView/TextureView ⭐
//  AndroidView(
//    factory = { context ->
//      val surfaceView = SurfaceView(context)
//      videoService.createLocalVideoView(surfaceView = surfaceView) ?: View(context)
//    },
//    modifier = modifier
//  )
//}
//
//@Composable
//private fun RemoteVideoView(
//  videoService: VideoCallService,
//  remoteUid: Int,
//  modifier: Modifier = Modifier,
//) {
//  AndroidView(
//    factory = { context ->
//      SurfaceView(context).apply {
//        // Z-Order diatur di sini
////        setZOrderMediaOverlay(true)
//      }
//    },
//    modifier = modifier,
//    update = { view ->
//      videoService.setupRemoteVideo(remoteUid, view)
//    }
//  )
//}
//
//@Composable
//private fun ControlButtons(videoService: VideoCallService, onEndCall: () -> Unit) {
//  Row(
//    modifier = Modifier
//      .fillMaxWidth()
//      .padding(16.dp),
//    horizontalArrangement = Arrangement.SpaceEvenly,
//    verticalAlignment = Alignment.CenterVertically
//  ) {
//
//    // State Mute
//    val isMuted by videoService.isMuted.collectAsState()
//    // State Video On/Off
//    val isVideoOff by videoService.isVideoOff.collectAsState()
//
//
//    OutlinedButton(
//      onClick = { videoService.toggleMute(!isMuted) },
//      shape = CircleShape,
//      modifier = Modifier.size(50.dp),
//      contentPadding = PaddingValues(0.dp),
//      border = ButtonDefaults.outlinedButtonBorder(false),
//      colors = ButtonDefaults.outlinedButtonColors()
//        .copy(containerColor = if (isMuted) Color.Blue.copy(alpha = 0.8f) else Color.White.copy(0.8f)),
//    ) {
//      if (isMuted) {
//        Icon(Icons.Rounded.MicOff, contentDescription = "Tap to unmute mic", tint = Color.White)
//      } else {
//        Icon(Icons.Rounded.Mic, contentDescription = "Tap to mute mic", tint = Color.Blue)
//      }
//    }
//
//    // Tombol Akhiri Panggilan
//    OutlinedButton(
//      onClick = onEndCall,
//      colors = ButtonDefaults.outlinedButtonColors()
//        .copy(containerColor = Color.Red.copy(alpha = 0.8f)),
//      shape = CircleShape,
//      modifier = Modifier.size(70.dp),
//      contentPadding = PaddingValues(0.dp),
//      border = ButtonDefaults.outlinedButtonBorder(false),
//    ) {
//      Icon(Icons.Rounded.CallEnd, contentDescription = "Tap to disconnect Call", tint = Color.White)
//    }
//
//    OutlinedButton(
//      onClick = { videoService.toggleVideo(!isVideoOff) },
//      colors = ButtonDefaults.outlinedButtonColors()
//        .copy(
//          containerColor = if (isVideoOff) Color.Blue.copy(alpha = 0.8f) else Color.White.copy(
//            0.8f
//          )
//        ),
//      shape = CircleShape,
//      modifier = Modifier.size(50.dp),
//      contentPadding = PaddingValues(0.dp),
//      border = ButtonDefaults.outlinedButtonBorder(false),
//    ) {
//      if (isVideoOff) {
//        Icon(
//          Icons.Rounded.VideocamOff,
//          contentDescription = "Tap to enable Video",
//          tint = Color.White
//        )
//      } else {
//        Icon(Icons.Rounded.Videocam, contentDescription = "Tap to disable Video", tint = Color.Blue)
//      }
//    }
//  }
//}