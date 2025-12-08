package com.prototype.neocall.util

import android.content.Context
import android.widget.Toast

/**
 * Created by Kharozim
 * 03/12/25 - kharozim.wrk@gmail.com
 * Copyright (c) 2025. NeoCall
 * All Rights Reserved
 */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
  Toast.makeText(this, message, duration).show()
}