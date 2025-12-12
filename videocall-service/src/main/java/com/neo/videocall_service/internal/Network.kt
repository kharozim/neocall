package com.neo.videocall_service.internal

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Created by Kharozim
 * 11/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
internal object Network {

  private fun getOkhttpClient(
    context: Context,
    timeoutSecond: Long = 10L,
  ): OkHttpClient {
    val dynamicBaseUrlInterceptor = Interceptor { chain ->
      val originalRequest = chain.request()

      // Membuat request baru dengan URL yang sudah dimodifikasi
      val newRequest = originalRequest.newBuilder()
        .addHeader("Accept", "application/json")
        .build()

      chain.proceed(newRequest)
    }
    val loggingInterceptor = HttpLoggingInterceptor().apply {
      setLevel(HttpLoggingInterceptor.Level.BODY)
    }
    val chuckerInterceptor = ChuckerInterceptor(context)

    val builder = OkHttpClient.Builder()
      .addInterceptor(dynamicBaseUrlInterceptor)
      .addInterceptor(loggingInterceptor)
      .addInterceptor(chuckerInterceptor)
      .connectTimeout(timeoutSecond, TimeUnit.SECONDS)
      .callTimeout(timeoutSecond, TimeUnit.SECONDS)
      .readTimeout(timeoutSecond, TimeUnit.SECONDS)
      .build()

    return builder
  }

  fun getRetrofit(context: Context, timeoutSecond: Long = 30L): Retrofit {
    val client = getOkhttpClient(context, timeoutSecond)
    val baseUrl = "https://reqres.in/"

    val gson = GsonBuilder()
      .setStrictness(Strictness.LENIENT)
      .create()
    val converterFactory = GsonConverterFactory.create(gson)
    val retrofit = Retrofit.Builder()
      .baseUrl(baseUrl)
      .client(client)
      .addConverterFactory(converterFactory)
      .build()

    return retrofit
  }

}