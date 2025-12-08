package com.prototype.neocall.util

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.provider.Settings

/**
 *  A utility object that provides device-related information and functionalities.
 *
 *  This object includes methods to retrieve device details, check for front-facing camera,
 *  and determine if developer mode is enabled.
 */
object DeviceUtil {

  private const val TAG = "DeviceUtil"

  /**
   * Retrieves the device's serial number (Android ID).
   *
   * This function uses [Settings.Secure.ANDROID_ID] to get the serial number.
   *
   * @param context The context required to access the content resolver.
   * @return The device's serial number or an empty string if not found.
   */
  @SuppressLint("HardwareIds")
  fun getSerialNumber(context: Context): String {
    return try {
      val sn = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
      if (sn.isNullOrEmpty()) {
        ""
      } else {
        sn
      }
    } catch (e: Exception) {
      ""
    }
  }


  /**
   * Retrieves the device's model.
   *
   * @return The device's model.
   */
  private fun getDeviceModel(): String {
    return Build.MODEL
  }

  /**
   * Retrieves the device's manufacturer name.
   *
   * @return The device's manufacturer name.
   */
  private fun getDeviceName(): String {
    return Build.MANUFACTURER
  }

  /**
   * Checks if the device has a front-facing camera.
   *
   * This function iterates through the available cameras and checks if any of them are front-facing.
   *
   * @param context The context required to access the camera service.
   * @return `true` if a front-facing camera is found, `false` otherwise.
   */
  fun hasFrontCamera(context: Context): Boolean {
    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    try {
      val cameraIdList = cameraManager.cameraIdList
      for (cameraId in cameraIdList) {
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
        if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
          return true // Kamera depan ditemukan
        }
      }
    } catch (e: CameraAccessException) {
      e.printStackTrace()
    }
    return false // Kamera depan tidak ditemukan
  }

}
