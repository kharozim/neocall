package com.neo.voicecall_service

import kotlinx.coroutines.flow.StateFlow

/**
 * Created by Kharozim
 * 10/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
interface VoiceCallService {
  companion object {
    fun build(): VoiceCallService = VoiceCallServiceImpl()
  }

  val remoteUids: StateFlow<List<Int>>
  val isMuted: StateFlow<Boolean>
  val onCallEnd: StateFlow<Boolean>

  /**
   * Menginisialisasi mesin Rtc Agora dan bergabung ke channel.
   * @param appContext Context aplikasi.
   * @param appId App ID dari Agora.
   * @param channelName Nama channel.
   * @param uid User ID unik.
   * @param token Optional, jika menggunakan token keamanan.
   */
  fun initializeAndJoinChannel(
    appContext: android.content.Context,
    appId: String,
    channelName: String,
    uid: Int,
    token: String? = null,
    isAudioOnly: Boolean = false,
  )

  /**
   * Keluar dari channel dan membersihkan sumber daya.
   */
  fun leaveChannel()

  /**
   * Mematikan/menghidupkan mikrofon.
   */
  fun toggleMute(isMuted: Boolean)
}