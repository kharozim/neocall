package com.neo.voicecall_service

import android.content.Context
import android.util.Log
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Created by Kharozim
 * 10/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
class VoiceCallServiceImpl : VoiceCallService {

  private var appContext: Context? = null
  private var rtcEngine: RtcEngine? = null

  override val remoteUids = MutableStateFlow<List<Int>>(emptyList())
  override val isMuted = MutableStateFlow(false)
  override val onCallEnd = MutableStateFlow(false)

  // Pastikan Anda menangani callbacks RtcEngineEventHandler di sini
  private val rtcEventHandler = object : IRtcEngineEventHandler() {
    override fun onUserJoined(uid: Int, elapsed: Int) {
      Log.d("TAG", "cekcall Pengguna ${uid} bergabung")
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
      val options = ChannelMediaOptions().apply {
        clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
        channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
        publishMicrophoneTrack = true
      }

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

}