package com.neo.videocall_service

import android.content.Context
import android.view.SurfaceView
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

/*
 * Created by kharozim
 * 02/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
/**
 * Interface sederhana untuk operasi inti panggilan video.
 * Modul ':app' (Compose UI) hanya perlu menggunakan interface ini.
 */
interface VideoCallService {
  companion object {
    @JvmStatic
    fun build(): VideoCallService = VideoCallServiceImpl()
  }

  val remoteUids: StateFlow<List<Int>>
  val isMuted: StateFlow<Boolean>
  val isVideoOff: StateFlow<Boolean>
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

  /**
   * Mematikan/menghidupkan video (lokal).
   */
  fun toggleVideo(isEnabled: Boolean)

  /**
   * Mendapatkan tampilan (View) untuk video lokal.
   */
  fun createLocalVideoView(surfaceView: SurfaceView): View?

  /**
   * Mendapatkan tampilan (View) untuk video remote (user lain).
   * @param remoteUid UID dari user remote yang videonya akan ditampilkan.
   */
  fun createRemoteVideoView(remoteUid: Int, surfaceView: SurfaceView): View?

  fun setupRemoteVideo(remoteUid: Int, surfaceView: SurfaceView)

  fun requestCall(
    context: Context,
    scope: CoroutineScope,
    userId: Int, listener: RequestCallListener,
  )
}