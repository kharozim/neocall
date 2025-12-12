package com.neo.videocall_service.internal

/**
 * Created by Kharozim
 * 11/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
internal class Repo(private val api: Api) {
  suspend fun getDetailUser(id: Int, token: String): Result<UserModel> {
    try {
      val header = mapOf(
        "x-api-key" to token
      )

      val response = api.getUserDetail(header, id)
      if (response.isSuccessful) {
        val data = response.body()?.data ?: UserResponse()
        return Result.success(
          UserModel(
            avatar = data.avatar.orEmpty(),
            email = data.email.orEmpty(),
            firstName = data.firstName.orEmpty(),
            id = data.id ?: 0,
            lastName = data.lastName.orEmpty()
          )
        )
      }
      return Result.failure(Exception(response.errorBody()?.string()))
    } catch (e: Exception) {
      return Result.failure(e)
    }
  }
}