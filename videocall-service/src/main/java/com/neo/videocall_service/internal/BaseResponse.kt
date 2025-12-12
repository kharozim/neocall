package com.neo.videocall_service.internal

/**
 * Created by Kharozim
 * 11/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
internal data class BaseResponse<T>(
  val data: T? = null,
)