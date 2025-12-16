package com.neo.neocall

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.neo.neocall.databinding.ActivitySettingBinding
import com.neo.neocall.util.SessionUtil

class SettingActivity : AppCompatActivity() {

 private val binding by lazy { ActivitySettingBinding.inflate(layoutInflater) }
 private val sharedPref by lazy { SessionUtil(this) }

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)

  setContentView(binding.root)
  // Muat data awal dan tampilkan
  loadSettingsAndDisplay()

  // Setup TextWatchers untuk menyimpan data saat input berubah
  setupInputListeners()

  // Setup listener untuk tombol
  binding.btnBack.setOnClickListener {
   onBack()
  }

  binding.btnClear.setOnClickListener {
   clearSettings()
  }
 }

 private fun loadSettingsAndDisplay() {
  // Muat data dari SharedPreferences
  val appId = sharedPref.appId
  val userId = sharedPref.userId
  val tokenCall = sharedPref.tokenCall
  val channelName = sharedPref.channelName

  // Tampilkan data di TextView (Display Fields)
  binding.textAppIdDisplay.text = "appId: \n$appId"
  binding.textTokenCallDisplay.text = "token call: \n$tokenCall"
  binding.textChannelNameDisplay.text = "channel name: \n$channelName"
  binding.textUserIdDisplay.text = "User ID: \n$userId"

  // Isi data ke EditText (Input Fields)
  binding.etAppId.setText(appId.orEmpty())
  binding.etTokenCall.setText(tokenCall.orEmpty())
  binding.etChannelName.setText(channelName.orEmpty())
  binding.etUserId.setText(userId?.toString() ?: "")
 }

 private fun setupInputListeners() {
  // Helper function untuk TextWatcher
//  fun createTextWatcher(setter: (String) -> Unit): TextWatcher {
//   return object : TextWatcher {
//    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//     setter(s.toString())
//     // Refresh tampilan setelah menyimpan data
//     loadSettingsAndDisplay()
//    }
//    override fun afterTextChanged(s: Editable?) {}
//   }
//  }

  // Setup listener untuk setiap field:
  binding.etAppId.doAfterTextChanged {
   sharedPref.appId = it?.toString()
  }

  binding.etTokenCall.doAfterTextChanged {
   sharedPref.tokenCall = it?.toString()
  }

  binding.etChannelName.doAfterTextChanged {
   sharedPref.channelName = it?.toString()
  }

  binding.etUserId.doAfterTextChanged {
   sharedPref.userId = it.toString().toIntOrNull()
  }
 }

 private fun clearSettings() {
  // Hapus data dari SharedPreferences
  sharedPref.clear()

  // Kosongkan EditText
  binding.etAppId.setText("")
  binding.etTokenCall.setText("")
  binding.etChannelName.setText("")
  binding.etUserId.setText("")

  // Muat ulang tampilan (akan menampilkan null/kosong)
  loadSettingsAndDisplay()
 }

 private fun onBack() {
  // Logika kembali, seperti menutup Activity
  finish()
 }
}