package com.neo.videocall_service.internal

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.Path

/**
 * Created by Kharozim
 * 11/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
internal interface Api {
  @GET("api/users/{id}")
  suspend fun getUserDetail(
    @HeaderMap header: Map<String, String>,
    @Path("id") id: Int,
  ): Response<BaseResponse<UserResponse>>
}