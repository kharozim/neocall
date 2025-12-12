package com.neo.videocall_service

import com.neo.videocall_service.internal.UserModel

/**
 * Created by Kharozim
 * 11/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
interface RequestCallListener {
  fun onLoading()
  fun onSuccess(nama: String)
  fun onError(message: String, code: Int)
}