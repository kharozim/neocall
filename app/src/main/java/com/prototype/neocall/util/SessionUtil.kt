package com.prototype.neocall.util

import android.content.Context

class SessionUtil(private val context: Context) {

  companion object {
    private const val TAG = "SessionUtil"
    private const val PREFERENCE_NAME = "MyAppPreferences"
    private val iv = ByteArray(16)  // Initialization Vector

    private const val KEY_FCM = "KEY_FCM"
    private const val KEY_TOKEN_CALL = "KEY_TOKEN_CALL"
    private const val KEY_APP_ID = "KEY_APP_ID"
    private const val KEY_USER_ID = "KEY_USER_ID"
    private const val KEY_CHANNEL_NAME = "KEY_CHANNEL_NAME"
  }

  private val sharedPref by lazy {
    context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
  }
  private val editor by lazy { sharedPref.edit() }


  private fun setString(key: String, value: String?) {
    if (value == null) {
      remove(key)
      return
    }
    editor.putString(key, value)
    editor.apply()
  }

  private fun getString(key: String, defaultValue: String? = null): String? {
    return sharedPref.getString(key, defaultValue)
  }

  private fun setInt(key: String, value: Int?) {
    if (value == null) {
      remove(key)
      return
    }
    editor.putInt(key, value)
    editor.apply()
  }

  private fun getInt(key: String, defaultValue: Int = 0): Int {
    return sharedPref.getInt(key, defaultValue)
  }

  private fun setBoolean(key: String, value: Boolean) {
    editor.putBoolean(key, value)
    editor.apply()
  }

  private fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
    return sharedPref.getBoolean(key, defaultValue)
  }

  private fun setFloat(key: String, value: Float) {
    editor.putFloat(key, value)
    editor.apply()
  }

  private fun getFloat(key: String, defaultValue: Float = 0f): Float {
    return sharedPref.getFloat(key, defaultValue)
  }

  private fun setLong(key: String, value: Long) {
    editor.putLong(key, value)
    editor.apply()
  }

  private fun getLong(key: String, defaultValue: Long = 0L): Long {
    return sharedPref.getLong(key, defaultValue)
  }

  fun remove(key: String) {
    editor.remove(key)
    editor.apply()
  }

  fun clear() {
    editor.clear()
    editor.apply()
  }

  var tokenCall: String?
    get() = getString(KEY_TOKEN_CALL)
    set(value) = setString(KEY_TOKEN_CALL, value)

  var appId: String?
    get() = getString(KEY_APP_ID)
    set(value) = setString(KEY_APP_ID, value)

  var userId: Int?
    get() = getInt(KEY_USER_ID)
    set(value) = setInt(KEY_USER_ID, value)

  var channelName: String?
    get() = getString(KEY_CHANNEL_NAME)
    set(value) = setString(KEY_CHANNEL_NAME, value)

}