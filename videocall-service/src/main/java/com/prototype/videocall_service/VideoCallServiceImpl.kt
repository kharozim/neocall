package com.prototype.videocall_service

import android.content.Context
import android.util.Log
import android.view.SurfaceView
import android.view.View
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/*
 * Created by kharozim
 * 02/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
internal class VideoCallServiceImpl : VideoCallService {

  private var appContext: Context? = null
  private var rtcEngine: RtcEngine? = null

  override val remoteUids = MutableStateFlow<List<Int>>(emptyList())
  override val isMuted = MutableStateFlow(false)
  override val isVideoOff = MutableStateFlow(false)
  override val onCallEnd = MutableStateFlow(false)

  // Pastikan Anda menangani callbacks RtcEngineEventHandler di sini
  private val rtcEventHandler = object : IRtcEngineEventHandler() {
    override fun onUserJoined(uid: Int, elapsed: Int) {
      Log.d("TAG", "cekcall Pengguna ${uid} bergabung mutevideo ${isVideoOff.value}")
      // Logika untuk memberi tahu UI bahwa user baru bergabung
      remoteUids.update { currentList ->
        if (uid !in currentList) currentList + uid else currentList
      }

    }

    override fun onUserOffline(uid: Int, reason: Int) {
      // HAPUS UID yang keluar dari daftar
      remoteUids.update { currentList ->
        currentList.filter { it != uid }
      }
      if (remoteUids.value.isEmpty()) {
        Log.d("TAG", "cekcall semua pengguna keluar")
        onCallEnd.update { true }
        return
      }
      Log.d("TAG", "cekcall Pengguna ${uid} keluar")
    }
  }

  override fun initializeAndJoinChannel(
    appContext: Context,
    appId: String,
    channelName: String,
    uid: Int,
    token: String?,
    isAudioOnly: Boolean,
  ) {
    try {
      this.appContext = appContext
      // 1. Inisialisasi RtcEngine
      val config = RtcEngineConfig().apply {
        this.mContext = appContext
        this.mAppId = appId
        this.mEventHandler = rtcEventHandler
      }
      rtcEngine = RtcEngine.create(config)
      if (isAudioOnly) {
        rtcEngine?.disableVideo()
      } else {
        rtcEngine?.enableVideo()
      }

      // 2. Konfigurasi media (misalnya, membuat pengguna sebagai penonton atau host)
      val options = ChannelMediaOptions()
      options.clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
      options.channelProfile = Constants.CHANNEL_PROFILE_LIVE_BROADCASTING

      onCallEnd.update { false }
      remoteUids.update { emptyList() }

      // 3. Bergabung ke channel
      rtcEngine?.joinChannel(token, channelName, 0, options)
    } catch (e: Exception) {
      e.printStackTrace()
      throw RuntimeException("Error initializing RTC engine: ${e.message}")
    }
  }

  override fun leaveChannel() {
    rtcEngine?.leaveChannel()
    RtcEngine.destroy()
    remoteUids.update { emptyList() }
    rtcEngine = null
  }

  override fun toggleMute(isMuted: Boolean) {
    rtcEngine?.muteLocalAudioStream(isMuted)
    this.isMuted.update { isMuted }
  }

  override fun toggleVideo(isEnabled: Boolean) {
    rtcEngine?.muteLocalVideoStream(isEnabled)
    this.isVideoOff.update { isEnabled }
  }

  // --- View Handling ---
  override fun getLocalVideoView(): View? {
    if (appContext == null) return null
    // Buat SurfaceView secara manual
    val surfaceView = SurfaceView(appContext).apply {
      setZOrderMediaOverlay(true)
    }

    rtcEngine?.setupLocalVideo(
      // Gunakan SurfaceView yang baru dibuat di VideoCanvas
      VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0)
    )
    // Set up render mode lokal untuk mendapatkan kualitas yang lebih baik
    // rtcEngine?.setLocalRenderMode(VideoCanvas.RENDER_MODE_HIDDEN)

    return surfaceView
  }

  override fun getRemoteVideoView(remoteUid: Int): View? {
    if (appContext == null) return null
    // Buat SurfaceView secara manual
    val surfaceView = SurfaceView(appContext)

    rtcEngine?.setupRemoteVideo(
      // Gunakan SurfaceView yang baru dibuat di VideoCanvas
      VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, remoteUid)
    )
    // Set up render mode lokal untuk mendapatkan kualitas yang lebih baik
    // rtcEngine?.setLocalRenderMode(VideoCanvas.RENDER_MODE_HIDDEN)

    return surfaceView
  }

  override fun setupRemoteVideo(remoteUid: Int, surfaceView: SurfaceView) {
    rtcEngine?.setupRemoteVideo(
      VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, remoteUid)
    )
  }
}