# Dokumentasi Integrasi NeoCall SDK App to App

| Informasi | Nilai |
| --- | --- |
| Versi SDK | 1.0.3 |
| Versi dokumentasi | 1.0.0 |
| Repository | [github.com/kharozim/neocall](https://github.com/kharozim/neocall) |
| Platform | Android |
| Minimum SDK | API 24 (Android 7.0) |
| Java/JVM target | 17 |
| Package utama | `com.neo.videocall_service` |

NeoCall SDK adalah library Android yang membungkus Agora RTC untuk video call dan voice call. SDK menyediakan inisialisasi channel, tampilan video lokal/remote, status peserta, kontrol mikrofon dan kamera, serta cleanup panggilan.

## 1. Persiapan

Siapkan data berikut sebelum mengintegrasikan SDK:

- Agora App ID.
- Nama channel.
- Token RTC yang masih berlaku.
- UID pengguna.
- Aplikasi Android dengan `minSdk` minimal 24.
- JDK 17.

Token RTC sebaiknya dibuat oleh backend. Jangan menyimpan Agora App Certificate atau mekanisme pembuatan token produksi di dalam aplikasi Android.

## 2. Import SDK dari GitHub melalui JitPack

NeoCall SDK didistribusikan dari repository GitHub melalui JitPack. JitPack membangun artifact Android langsung dari Git tag.

### Tambahkan repository JitPack

Tambahkan JitPack pada `settings.gradle.kts` proyek aplikasi:

```kotlin
dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
    maven {
      url = uri("https://jitpack.io")
      content {
        includeGroupByRegex("com\\.github\\.kharozim(\\..*)?")
      }
    }
  }
}
```

JitPack sebaiknya ditempatkan setelah `google()` dan `mavenCentral()`.

### Tambahkan dependency SDK

Tambahkan dependency berikut pada `app/build.gradle.kts`:

```kotlin
dependencies {
  implementation("com.github.kharozim:neocall:1.0.3")
}
```

Lakukan **Sync Project with Gradle Files** setelah dependency ditambahkan.

Versi `1.0.3` berasal dari Git tag. Hindari versi dinamis seperti `1.+` atau `develop-SNAPSHOT` untuk build produksi agar artifact yang digunakan selalu konsisten.

### Koordinat alternatif untuk artifact multi-module

Jika JitPack menampilkan artifact per modul dan koordinat utama tidak ditemukan, gunakan:

```kotlin
dependencies {
  implementation("com.github.kharozim.neocall:videocall-service:1.0.3")
}
```

Gunakan salah satu koordinat saja. Daftar artifact yang berhasil dibangun dapat diperiksa melalui halaman lookup JitPack untuk repository `kharozim/neocall`.

## 3. Permission aplikasi

Tambahkan permission berikut ke `app/src/main/AndroidManifest.xml` milik aplikasi consumer:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

  <uses-feature
      android:name="android.hardware.camera"
      android:required="false" />

  <uses-permission android:name="android.permission.INTERNET" />
  <uses-permission android:name="android.permission.CAMERA" />
  <uses-permission android:name="android.permission.RECORD_AUDIO" />
  <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
  <uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
  <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
  <uses-permission android:name="android.permission.BLUETOOTH" />

  <application>
    <!-- Activity aplikasi -->
  </application>
</manifest>
```

`CAMERA` dan `RECORD_AUDIO` merupakan runtime permission. Minta permission tersebut sebelum menginisialisasi video call. Untuk voice call, cukup minta `RECORD_AUDIO`.

Contoh menggunakan Activity Result API:

```kotlin
private val permissionLauncher = registerForActivityResult(
  ActivityResultContracts.RequestMultiplePermissions()
) { result ->
  if (result.values.all { it }) {
    startVideoCall()
  }
}

private fun requestCallPermissions() {
  permissionLauncher.launch(
    arrayOf(
      Manifest.permission.CAMERA,
      Manifest.permission.RECORD_AUDIO,
    )
  )
}
```

## 4. Membuat instance SDK

Buat satu instance `VideoCallService` untuk satu sesi panggilan:

```kotlin
import com.neo.videocall_service.VideoCallService

private val videoCallService: VideoCallService by lazy {
  VideoCallService.build()
}
```

Jangan membuat instance baru setiap kali UI mengalami recomposition atau setiap kali status peserta berubah.

## 5. Memulai video call

Panggil `initializeAndJoinChannel()` setelah permission kamera dan mikrofon diberikan:

```kotlin
private fun startVideoCall() {
  videoCallService.initializeAndJoinChannel(
    appContext = applicationContext,
    appId = "AGORA_APP_ID",
    channelName = "room-demo",
    uid = 0,
    token = "AGORA_RTC_TOKEN",
    isAudioOnly = false,
  )
}
```

Semua peserta harus menggunakan App ID dan nama channel yang sama. Token harus sesuai dengan konfigurasi proyek Agora, channel, UID, dan masa berlaku yang digunakan. Lihat batasan UID versi `1.0.3` pada bagian **Catatan versi 1.0.x**.

## 6. Memulai voice call

Untuk panggilan audio saja, gunakan `isAudioOnly = true`:

```kotlin
private fun startVoiceCall() {
  videoCallService.initializeAndJoinChannel(
    appContext = applicationContext,
    appId = "AGORA_APP_ID",
    channelName = "room-demo",
    uid = 0,
    token = "AGORA_RTC_TOKEN",
    isAudioOnly = true,
  )
}
```

Mode ini menonaktifkan video pada RTC engine dan hanya memerlukan runtime permission mikrofon.

## 7. Menampilkan video lokal

Siapkan container pada layout, misalnya `FrameLayout`:

```xml
<FrameLayout
    android:id="@+id/localVideoContainer"
    android:layout_width="120dp"
    android:layout_height="160dp" />
```

Tambahkan `SurfaceView` lokal setelah SDK diinisialisasi:

```kotlin
private fun showLocalVideo() {
  val surfaceView = SurfaceView(this).apply {
    setZOrderMediaOverlay(true)
  }

  videoCallService.createLocalVideoView(surfaceView)?.let { localView ->
    binding.localVideoContainer.removeAllViews()
    binding.localVideoContainer.addView(localView)
  }
}
```

## 8. Mengamati peserta dan menampilkan video remote

SDK menyediakan UID peserta remote melalui `StateFlow<List<Int>>`. Amati flow sesuai lifecycle Activity:

```kotlin
lifecycleScope.launch {
  repeatOnLifecycle(Lifecycle.State.STARTED) {
    videoCallService.remoteUids.collectLatest { remoteUids ->
      binding.remoteVideoContainer.removeAllViews()

      remoteUids.forEach { remoteUid ->
        val surfaceView = SurfaceView(this@CallActivity)
        val remoteView = videoCallService.createRemoteVideoView(
          remoteUid = remoteUid,
          surfaceView = surfaceView,
        )

        remoteView?.let(binding.remoteVideoContainer::addView)
      }
    }
  }
}
```

Import yang diperlukan:

```kotlin
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
```

## 9. Kontrol panggilan

### Mute dan unmute mikrofon

```kotlin
binding.muteButton.setOnClickListener {
  val nextMutedState = !videoCallService.isMuted.value
  videoCallService.toggleMute(nextMutedState)
}
```

- `toggleMute(true)` mematikan mikrofon.
- `toggleMute(false)` mengaktifkan mikrofon.

### Mematikan dan mengaktifkan video

```kotlin
binding.videoButton.setOnClickListener {
  val nextVideoOffState = !videoCallService.isVideoOff.value
  videoCallService.toggleVideo(nextVideoOffState)
}
```

- `toggleVideo(true)` menghentikan pengiriman video lokal.
- `toggleVideo(false)` mengaktifkan kembali video lokal.

### Mengamati status kontrol

Status berikut tersedia sebagai `StateFlow`:

```kotlin
lifecycleScope.launch {
  repeatOnLifecycle(Lifecycle.State.STARTED) {
    launch {
      videoCallService.isMuted.collectLatest { isMuted ->
        binding.muteButton.isSelected = isMuted
      }
    }

    launch {
      videoCallService.isVideoOff.collectLatest { isVideoOff ->
        binding.videoButton.isSelected = isVideoOff
      }
    }

    launch {
      videoCallService.onCallEnd.collectLatest { hasEnded ->
        binding.callEndedLabel.isVisible = hasEnded
      }
    }
  }
}
```

## 10. Mengakhiri panggilan

Selalu panggil `leaveChannel()` saat pengguna menutup panggilan dan ketika layar dihancurkan:

```kotlin
binding.endCallButton.setOnClickListener {
  videoCallService.leaveChannel()
  finish()
}

override fun onDestroy() {
  videoCallService.leaveChannel()
  super.onDestroy()
}
```

Pemanggilan ini keluar dari channel, membersihkan daftar peserta, dan menghancurkan RTC engine.

## 11. Contoh penggunaan dengan Jetpack Compose

Contoh ringkas berikut menginisialisasi sesi dan membersihkannya sesuai lifecycle Composable:

```kotlin
@Composable
fun VideoCallContent(
  appId: String,
  token: String,
  channelName: String,
  uid: Int,
) {
  val context = LocalContext.current
  val service = remember { VideoCallService.build() }
  val remoteUids by service.remoteUids.collectAsState()
  val isMuted by service.isMuted.collectAsState()

  DisposableEffect(service, appId, token, channelName, uid) {
    service.initializeAndJoinChannel(
      appContext = context.applicationContext,
      appId = appId,
      channelName = channelName,
      uid = uid,
      token = token,
      isAudioOnly = false,
    )

    onDispose {
      service.leaveChannel()
    }
  }

  Column {
    Text("Peserta terhubung: ${remoteUids.size}")

    AndroidView(
      factory = { viewContext ->
        val surfaceView = SurfaceView(viewContext)
        service.createLocalVideoView(surfaceView) ?: surfaceView
      }
    )

    Button(onClick = { service.toggleMute(!isMuted) }) {
      Text(if (isMuted) "Aktifkan Mikrofon" else "Matikan Mikrofon")
    }
  }
}
```

Runtime permission harus sudah diberikan sebelum `VideoCallContent` ditampilkan.

## 12. API publik

| API | Kegunaan |
| --- | --- |
| `VideoCallService.build()` | Membuat instance service. |
| `initializeAndJoinChannel(...)` | Menginisialisasi Agora RTC dan masuk ke channel. |
| `leaveChannel()` | Keluar dari channel dan membersihkan RTC engine. |
| `toggleMute(Boolean)` | Mengubah status mute audio lokal. |
| `toggleVideo(Boolean)` | Mengubah status pengiriman video lokal. |
| `createLocalVideoView(SurfaceView)` | Menghubungkan tampilan video lokal. |
| `createRemoteVideoView(uid, SurfaceView)` | Membuat dan menghubungkan tampilan peserta remote. |
| `setupRemoteVideo(uid, SurfaceView)` | Menghubungkan `SurfaceView` remote yang sudah tersedia. |
| `remoteUids` | Daftar UID peserta remote. |
| `isMuted` | Status mute audio lokal. |
| `isVideoOff` | Status video lokal sedang dimatikan. |
| `onCallEnd` | Status panggilan berakhir setelah seluruh peserta remote keluar. |
| `requestCall(...)` | Memanggil endpoint request demo dan memberikan hasil melalui listener. |

## 13. RequestCallListener

`requestCall()` pada SDK versi saat ini menggunakan endpoint ReqRes sebagai implementasi demo. API ini bukan signaling panggilan produksi.

```kotlin
import com.neo.videocall_service.RequestCallListener

videoCallService.requestCall(
  context = this,
  scope = lifecycleScope,
  userId = 2,
  listener = object : RequestCallListener {
    override fun onLoading() {
      // Tampilkan loading
    }

    override fun onSuccess(nama: String) {
      // Request berhasil
    }

    override fun onError(message: String, code: Int) {
      // Tampilkan error
    }
  },
)
```

Untuk aplikasi produksi, signaling seperti memanggil pengguna, menerima, menolak, dan membatalkan panggilan harus dihubungkan ke backend aplikasi sendiri.

## 14. R8 dan ProGuard

SDK membawa consumer rule untuk mempertahankan class Agora. Jika build release masih melaporkan class Agora yang hilang, tambahkan aturan berikut pada `proguard-rules.pro` aplikasi:

```proguard
-keep class io.agora.** { *; }
-dontwarn io.agora.**
```

## 15. Catatan versi 1.0.x

- SDK menangani media RTC, tetapi belum menyediakan signaling panggilan produksi.
- Method `requestCall()` masih menggunakan layanan ReqRes untuk demo jaringan.
- Pada versi `1.0.3`, implementasi internal masih memanggil Agora dengan UID `0` meskipun parameter `uid` tersedia. Gunakan token yang mendukung UID `0` sampai implementasi SDK diperbarui.
- Satu instance `VideoCallService` sebaiknya hanya digunakan untuk satu sesi panggilan aktif.
- Jangan memanggil dua sesi RTC secara bersamaan dalam proses aplikasi yang sama.

## 16. Pemecahan masalah

### `Failed to resolve: com.github.kharozim:neocall`

1. Pastikan `maven { url = uri("https://jitpack.io") }` berada di `dependencyResolutionManagement.repositories`.
2. Pastikan Git tag yang digunakan tersedia, misalnya `1.0.3`.
3. Periksa hasil build repository pada JitPack.
4. Coba koordinat artifact multi-module yang dijelaskan sebelumnya.
5. Lakukan Gradle Sync ulang.

### Tidak dapat bergabung ke channel

- Pastikan App ID benar.
- Pastikan token belum kedaluwarsa.
- Pastikan token cocok dengan channel dan UID.
- Pastikan semua peserta menggunakan nama channel yang sama.
- Pastikan permission mikrofon atau kamera sudah diberikan.

### Video lokal tidak muncul

- Panggil `initializeAndJoinChannel()` sebelum memasang tampilan lokal.
- Pastikan `isAudioOnly = false`.
- Pastikan permission kamera sudah diberikan.
- Pastikan `SurfaceView` sudah ditambahkan ke layout.

### Peserta remote tidak muncul

- Amati `remoteUids` sesuai lifecycle.
- Buat satu `SurfaceView` untuk setiap UID remote.
- Pastikan peserta remote mengirim video.
- Pastikan kedua perangkat menggunakan App ID dan channel yang sama.

## Kebijakan versi dokumentasi SDK

Dokumentasi menggunakan format `MAJOR.MINOR.PATCH`:

- **MAJOR** dinaikkan jika API atau alur integrasi berubah secara tidak kompatibel.
- **MINOR** dinaikkan jika ada API, fitur, atau contoh integrasi baru.
- **PATCH** dinaikkan untuk koreksi atau penyempurnaan penjelasan.

Setiap perubahan pada `doc-sdk.md` wajib menaikkan versi dokumentasi dan menambahkan catatan riwayat. Jika Git tag SDK berubah, nilai **Versi SDK** dan dependency contoh juga harus diperbarui.

## Riwayat dokumentasi

| Versi dokumentasi | Versi SDK | Tanggal | Perubahan |
| --- | --- | --- | --- |
| 1.0.0 | 1.0.3 | 2 September 2026 | Dokumentasi awal instalasi dari GitHub/JitPack dan penggunaan NeoCall SDK. |

## Referensi

- [Repository NeoCall](https://github.com/kharozim/neocall)
- [Dokumentasi Android Library JitPack](https://docs.jitpack.io/android/)
- [Dokumentasi umum JitPack](https://docs.jitpack.io/)
