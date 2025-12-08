package com.prototype.neocall

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.SurfaceView
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.prototype.neocall.databinding.ActivityMainBinding
import com.prototype.videocall_service.VideoCallService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val CALL_PERMISSIONS = arrayOf(
  Manifest.permission.RECORD_AUDIO,
  Manifest.permission.CAMERA
)

class MainActivity2 : AppCompatActivity() {

  companion object {
    private const val KEY_USER_ID = "KEY_USER_ID"
    private const val KEY_APP_ID = "KEY_APP_ID"
    private const val KEY_TOKEN_CALL = "KEY_TOKEN_CALL"
    private const val KEY_CHANNEL_NAME = "KEY_CHANNEL_NAME"

    fun createIntent(
      context: Context,
      userId: Int,
      appId: String,
      tokenCall: String,
      channelName: String,
    ): Intent {
      val bundle = Bundle().apply {
        putInt(KEY_USER_ID, userId)
        putString(KEY_APP_ID, appId)
        putString(KEY_TOKEN_CALL, tokenCall)
        putString(KEY_CHANNEL_NAME, channelName)
      }
      val intent = Intent(context, MainActivity2::class.java).apply {
        putExtras(bundle)
      }
      return intent
    }
  }

  private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
  private val videoService: VideoCallService by lazy { VideoCallService.build() }

  private val permissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    val allGranted = permissions.all { it.value }

    if (allGranted) {
      getData()
      setObserver()
      setView()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContentView(binding.root)
    ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
      val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
      insets
    }
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    val allGranted = CALL_PERMISSIONS.all {
      checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }
    if (!allGranted) {
      permissionLauncher.launch(CALL_PERMISSIONS)
      return
    }
    getData()
    setObserver()
    setView()
  }


  private fun setObserver() {
    remoteUidObserver()
    toggleMuteObserver()
    toggleCameraObserver()
    onCallEnd()
  }

  private fun onCallEnd() {
    lifecycleScope.launch {
      videoService.onCallEnd.collectLatest { isEnd ->
        if (isEnd) {
          binding.lLocalVideo.isVisible = false
          binding.lRemoteVideo.isVisible = false
          binding.tvStatus.isVisible = true
          binding.tvStatus.text = getString(R.string.call_end)
          binding.btnMuteAudio.isVisible = false
          binding.btnMuteVideo.isVisible = false
          binding.btnCallEnd.setImageResource(R.drawable.ic_call_out)
          videoService.leaveChannel()
        }
      }
    }
  }


  private fun toggleMuteObserver() {
    lifecycleScope.launch {
      videoService.isMuted.collectLatest { muted ->
        val icon = if (muted) R.drawable.ic_mute else R.drawable.ic_unmute
        binding.btnMuteAudio.setImageResource(icon)
      }
    }
  }

  private fun toggleCameraObserver() {
    lifecycleScope.launch {
      videoService.isVideoOff.collectLatest { videoOff ->
        val icon = if (videoOff) R.drawable.ic_video_off else R.drawable.ic_video_on
        binding.btnMuteVideo.setImageResource(icon)
      }
    }
  }

  private fun remoteUidObserver() {
    lifecycleScope.launch {
      videoService.remoteUids.collectLatest { remoteUids ->
        binding.lRemoteVideo.removeAllViews()
        val isCallEnd = videoService.onCallEnd.value
        if (remoteUids.isEmpty() && !isCallEnd) {
          binding.lRemoteVideo.isVisible = false
          binding.tvStatus.isVisible = true
          binding.tvStatus.text = getString(R.string.calling)
          return@collectLatest
        }
        binding.lRemoteVideo.isVisible = true
        binding.tvStatus.isVisible = false
        remoteUids.forEach { uid ->
          val surfaceView = SurfaceView(this@MainActivity2)
          val remoteView = videoService.createRemoteVideoView(uid, surfaceView = surfaceView)
          remoteView?.id = uid
          remoteView?.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
          ).apply {
            weight = 1f
          }
          binding.lRemoteVideo.addView(remoteView)
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    videoService.leaveChannel()
  }

  private fun setView() {
    // Buat SurfaceView secara manual
    val surfaceView = SurfaceView(this).apply {
      setZOrderMediaOverlay(true)
    }
    val surface = videoService.createLocalVideoView(surfaceView = surfaceView)
    binding.lLocalVideo.addView(surface)

    binding.btnCallEnd.setOnClickListener {
      videoService.leaveChannel()
      onBackPressedDispatcher.onBackPressed()
    }
    binding.btnMuteAudio.setOnClickListener {
      videoService.toggleMute(!videoService.isMuted.value)
    }
    binding.btnMuteVideo.setOnClickListener {
      videoService.toggleVideo(!videoService.isVideoOff.value)
    }
  }


  private fun getData() {
    val bundle = intent.extras
    val appId = bundle?.getString(KEY_APP_ID)
    val userId = bundle?.getInt(KEY_USER_ID)
    val tokenCall = bundle?.getString(KEY_TOKEN_CALL)
    val channelName = bundle?.getString(KEY_CHANNEL_NAME)

    videoService.initializeAndJoinChannel(
      appContext = this,
      appId = appId.orEmpty(),
      channelName = channelName.orEmpty(),
      uid = userId ?: 0,
      token = tokenCall.orEmpty(),
      isAudioOnly = false
    )
  }
}