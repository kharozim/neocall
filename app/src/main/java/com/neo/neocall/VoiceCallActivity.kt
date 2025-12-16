package com.neo.neocall

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.neo.neocall.databinding.ActivityVoiceCallBinding
import com.neo.neocall.util.SessionUtil
import com.neo.videocall_service.VideoCallService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val CALL_PERMISSIONS = arrayOf(Manifest.permission.RECORD_AUDIO)
private const val TAG = "VoiceCallActivity"

class VoiceCallActivity : AppCompatActivity() {

  private lateinit var binding: ActivityVoiceCallBinding
  private lateinit var videoService: VideoCallService
  private lateinit var session: SessionUtil

  // Kontrak Izin untuk menggantikan rememberLauncherForActivityResult
  private val permissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { grants ->
    if (grants.all { it.value }) {
      handlePermissionGranted()
    } else {
      handlePermissionDenied()
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    binding = ActivityVoiceCallBinding.inflate(layoutInflater)
    setContentView(binding.root)

    // Jaga layar tetap menyala (Pengganti DisposableEffect di Compose)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    session = SessionUtil(this)

    // 1. Cek Izin Mikrofon
    if (hasAllPermissions(this, CALL_PERMISSIONS)) {
      handlePermissionGranted()
    } else {
      // Tampilkan layar permintaan/penolakan izin
      showPermissionAlert(true)
      binding.btnRequestPermission.setOnClickListener {
        permissionLauncher.launch(CALL_PERMISSIONS)
      }
    }
  }

  private fun handlePermissionGranted() {
    showPermissionAlert(false)
    Log.d(TAG, "Permissions Granted. Initializing VideoCallService.")

    // 2. Inisialisasi dan Gabung Channel (Pengganti remember dan DisposableEffect)
    videoService = VideoCallService.build()
    videoService.initializeAndJoinChannel(
      appContext = applicationContext,
      appId = session.appId.orEmpty(),
      channelName = session.channelName.orEmpty(),
      uid = session.userId ?: System.currentTimeMillis().toInt(),
      token = session.tokenCall.orEmpty(),
      isAudioOnly = true,
    )

    setupListeners()
    observeVideoServiceState()
  }

  private fun handlePermissionDenied() {
    showPermissionAlert(true)
    Log.w(TAG, "Permissions Denied. Cannot start call.")
  }

  private fun showPermissionAlert(show: Boolean) {
    binding.permissionAlertContainer.visibility = if (show) View.VISIBLE else View.GONE
    binding.callDisplayContainer.visibility = if (show) View.GONE else View.VISIBLE
    binding.controlButtonsContainer.visibility = if (show) View.GONE else View.VISIBLE
  }

  private fun setupListeners() {
    // Tombol Mute
    binding.btnMute.setOnClickListener {
      val isMuted = videoService.isMuted.value
      videoService.toggleMute(!isMuted)
    }

    // Tombol Akhiri Panggilan (onClick = onBack)
    binding.btnEndCall.setOnClickListener {
      onBack()
    }
  }

  private fun observeVideoServiceState() {
    // Menggantikan collectAsState di Compose
    lifecycleScope.launch {
      repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch {
          videoService.remoteUids.collectLatest { remoteUids ->
            updateCallDisplay(remoteUids, videoService.onCallEnd.value)
          }
        }
        launch {
          videoService.onCallEnd.collectLatest { isCallEnd ->
            updateCallDisplay(videoService.remoteUids.value, isCallEnd)
            updateControlButtons(videoService.isMuted.value, isCallEnd)
          }
        }
        launch {
          videoService.isMuted.collectLatest { isMuted ->
            updateControlButtons(isMuted, videoService.onCallEnd.value)
          }
        }
      }
    }
  }

  private fun updateCallDisplay(remoteUids: List<Int>, isCallEnd: Boolean) {
    // Logika tampilan berdasarkan state remoteUids dan isCallEnd (Pengganti When di Compose)

    binding.imageRemoteUser.visibility = View.GONE
    binding.textRemoteUserId.visibility = View.GONE
    binding.textCallStatus.text = ""

    when {
      remoteUids.isEmpty() && !isCallEnd -> {
        binding.textCallStatus.text = "Calling..."
      }
      isCallEnd -> {
        binding.textCallStatus.text = "Call Ended"
      }
      else -> {
        // Asumsi hanya satu remote user untuk voice call
        val remoteUid = remoteUids.first()
        binding.textCallStatus.text = "Joined"
        binding.textRemoteUserId.text = "User $remoteUid"
        binding.imageRemoteUser.visibility = View.VISIBLE
        binding.textRemoteUserId.visibility = View.VISIBLE
      }
    }
  }

  private fun updateControlButtons(isMuted: Boolean, isCallEnd: Boolean) {
    val btnMute = binding.btnMute
    val btnEndCall = binding.btnEndCall

    // Logika Tombol Mute
    btnMute.visibility = if (isCallEnd) View.GONE else View.VISIBLE
    binding.spacePlaceholder.visibility = if (isCallEnd) View.GONE else View.VISIBLE

    if (isMuted) {
      btnMute.setImageResource(R.drawable.ic_mic_off) // Pastikan drawable ini ada
      btnMute.imageTintList = ContextCompat.getColorStateList(this,android.R.color.white)
      btnMute.setBackgroundColor(ContextCompat.getColor(this, R.color.blue_500_alpha_80)) // Pastikan color ini ada
    } else {
      btnMute.setImageResource(R.drawable.ic_mic) // Pastikan drawable ini ada
      btnMute.imageTintList = ContextCompat.getColorStateList(this,R.color.blue_500)
      btnMute.setBackgroundColor(ContextCompat.getColor(this, R.color.white_alpha_80)) // Pastikan color ini ada
    }

    // Logika Tombol Akhiri Panggilan
    if (isCallEnd) {
      btnEndCall.setImageResource(R.drawable.ic_call_out) // Mengganti CallEnd menjadi Close
    } else {
      btnEndCall.setImageResource(R.drawable.ic_call_end)
    }
  }

  private fun onBack() {
    // Panggil leaveChannel saat Activity ditutup
    videoService.leaveChannel()
    finish()
  }

  override fun onDestroy() {
    super.onDestroy()
    // Hapus flag KEEP_SCREEN_ON saat Activity dihancurkan
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    // Memastikan layanan ditinggalkan jika belum (walaupun onBack sudah memanggilnya)
    if (this::videoService.isInitialized) {
      videoService.leaveChannel()
    }
  }

  // Helper function for checking permissions
  private fun hasAllPermissions(context: Context, permissions: Array<String>): Boolean {
    return permissions.all {
      ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
  }

  // Fungsi statis untuk memulai Activity
  companion object {
    fun newIntent(context: Context): Intent {
      return Intent(context, VoiceCallActivity::class.java)
    }
  }
}