package com.neo.neocall

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.neo.neocall.databinding.ActivityHomeBinding
import com.neo.neocall.util.SessionUtil

class HomeActivity : AppCompatActivity() {

  private val binding by lazy { ActivityHomeBinding.inflate(layoutInflater) }
  private val session by lazy { SessionUtil(this) }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(binding.root)

    setupClickListeners()
  }

  override fun onResume() {
    super.onResume()
    // Muat ulang (load) data dari SessionUtil jika Activity kembali dari Setting
    // dan pastikan listeners sudah siap
    // Tidak ada tampilan yang perlu diupdate, hanya logika validasi yang penting.
  }

  private fun setupClickListeners() {
    binding.btnVideoCall.setOnClickListener {
      // Logika onClick untuk Video Call
      handleVideoCallNavigation()
    }

    binding.btnVoiceCall.setOnClickListener {
      // Logika onClick untuk Voice Call
      handleVoiceCallNavigation()
    }

    binding.btnSettingCall.setOnClickListener {
      // Logika onClick untuk Setting
      handleSettingCallNavigation()
    }
  }

  private fun isSettingsValid(): Boolean {
    return !session.appId.isNullOrEmpty() &&
      !session.tokenCall.isNullOrEmpty() &&
      !session.channelName.isNullOrEmpty() &&
      (session.userId != null && session.userId != 0)
  }

  private fun showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
  }

  private fun handleVideoCallNavigation() {
    if (!isSettingsValid()) {
      showToast("Lengkapi Setting untuk melanjutkan")
      return
    }

    // Menggantikan onNavigateToVideoCall()
    val intent = MainActivity2.createIntent( // Menggunakan MainActivity2 (sesuai kode Anda)
      context = this,
      userId = session.userId ?: 0,
      appId = session.appId.orEmpty(),
      tokenCall = session.tokenCall.orEmpty(),
      channelName = session.channelName.orEmpty(),
    )
    startActivity(intent)
  }

  private fun handleVoiceCallNavigation() {
    if (!isSettingsValid()) {
      showToast("Lengkapi Setting untuk melanjutkan")
      return
    }

    // Menggantikan onNavigateToVoiceCall()
    // Asumsi VoiceCallActivity adalah Activity yang baru kita buat
    val intent = VoiceCallActivity.newIntent(this)
    startActivity(intent)
  }

  private fun handleSettingCallNavigation() {
    // Menggantikan onNavigateToSettingCall()
    // Asumsi SettingActivity adalah Activity yang baru kita buat
    val intent = Intent(this, SettingActivity::class.java)
    startActivity(intent)
  }

  companion object {
    // Fungsi statis untuk memulai Activity ini jika diperlukan
    fun createIntent(context: Context): Intent {
      return Intent(context, HomeActivity::class.java)
    }
  }
}

// Catatan: Anda perlu memastikan MainActivity2.createIntent, VoiceCallActivity.newIntent,
// dan SettingActivity.newIntent sudah didefinisikan dengan benar
// (seperti di VoiceCallActivity yang baru saja saya berikan, yaitu menggunakan Companion Object).