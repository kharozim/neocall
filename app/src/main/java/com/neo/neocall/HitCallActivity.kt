package com.neo.neocall

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.neo.neocall.databinding.ActivityHitCallBinding
import com.neo.neocall.util.showToast
import com.neo.videocall_service.RequestCallListener
import com.neo.videocall_service.VideoCallService

class HitCallActivity : AppCompatActivity() {
  private val binding by lazy { ActivityHitCallBinding.inflate(layoutInflater) }
  private val service by lazy { VideoCallService.build() }
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContentView(binding.root)
    ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
      val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
      insets
    }

    getDetail()

  }

  private fun getDetail() {
    service.requestCall(context = this, lifecycleScope, 2, object : RequestCallListener {
      override fun onLoading() {
        showToast("loading")
      }

      override fun onSuccess(nama: String) {
        showToast("success : $nama")
      }

      override fun onError(message: String, code: Int) {
        showToast("error: $message")
      }

    })
  }
}