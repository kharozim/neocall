# Dokumentasi Penggunaan NeoCall

| Informasi | Nilai |
| --- | --- |
| Versi aplikasi | 1.0.0 |
| Versi dokumentasi | 1.1.3 |
| Terakhir diperbarui | 2 September 2026 |
| Platform | Android 7.0 (API 24) atau lebih baru |

NeoCall adalah aplikasi Android untuk melakukan panggilan video dan panggilan suara menggunakan layanan Agora RTC.

## Persiapan

Sebelum menggunakan aplikasi, siapkan:

- Perangkat Android 7.0 atau lebih baru.
- Koneksi internet yang stabil.
- Agora App ID.
- Token panggilan Agora yang masih berlaku.
- Nama channel Agora.
- User ID berupa angka selain `0`.

App ID, token, nama channel, dan User ID biasanya diberikan oleh administrator atau dihasilkan oleh backend aplikasi. Jangan membagikan App ID dan token panggilan kepada pihak yang tidak berkepentingan.

## Pengaturan awal

1. Buka aplikasi **NeoCall**.
2. Pada halaman utama, pilih **Pengaturan Panggilan**.
3. Isi seluruh kolom berikut:
   - **App ID**: App ID dari proyek Agora.
   - **Token Call**: token untuk masuk ke channel Agora.
   - **Channel Name**: nama ruang panggilan yang akan digunakan.
   - **User ID**: identitas pengguna berupa angka selain `0`.
4. Tekan **Simpan**. Ringkasan di atas form akan menampilkan data yang berhasil disimpan.
5. Tekan ikon **Kembali** di kiri atas untuk kembali ke halaman utama.

Perubahan pada form belum digunakan oleh aplikasi sampai tombol **Simpan** ditekan. App ID dan Token Call ditampilkan dalam beberapa baris agar seluruh nilainya dapat diperiksa.

### Mengosongkan form

1. Buka **Pengaturan Panggilan**.
2. Tekan tombol **Kosongkan Form**.
3. Seluruh isi form akan dikosongkan, tetapi ringkasan dan data setting yang sudah tersimpan tidak berubah.

Data tersimpan hanya berubah ketika tombol **Simpan Pengaturan** ditekan. Jika form kosong disimpan, data setting yang tersimpan akan ikut dikosongkan.

## Melakukan video call

1. Pastikan pengaturan awal sudah lengkap.
2. Pada halaman utama, pilih kartu **Video Call**.
3. Saat diminta, izinkan akses **kamera** dan **mikrofon**.
4. Tunggu peserta lain masuk ke channel yang sama. Selama belum ada peserta lain, aplikasi menampilkan status panggilan atau menunggu partisipan.
5. Gunakan kontrol di bagian bawah layar:
   - Ikon **mikrofon** untuk mute atau unmute suara.
   - Ikon **telepon merah** untuk mengakhiri panggilan.
   - Ikon **kamera** untuk mematikan atau mengaktifkan video.

Peserta lain harus menggunakan App ID dan nama channel yang sama serta token yang sesuai agar dapat bergabung.

## Melakukan voice call

1. Pastikan pengaturan awal sudah lengkap.
2. Pada halaman utama, pilih kartu **Voice Call**.
3. Saat diminta, izinkan akses **mikrofon**.
4. Tunggu peserta lain masuk ke channel yang sama.
5. Gunakan ikon **mikrofon** untuk mute atau unmute.
6. Tekan ikon **telepon merah** untuk mengakhiri panggilan dan kembali ke halaman sebelumnya.

Mode voice call hanya menggunakan audio dan tidak mengaktifkan kamera.

## Izin yang digunakan

NeoCall memerlukan izin berikut:

| Izin | Kegunaan |
| --- | --- |
| Kamera | Menampilkan dan mengirim video saat video call. |
| Mikrofon | Mengirim suara saat video call dan voice call. |
| Internet dan status jaringan | Menghubungkan perangkat ke layanan panggilan. |
| Pengaturan audio | Mengatur audio selama panggilan berlangsung. |

Jika izin kamera atau mikrofon ditolak, layar panggilan akan menampilkan tombol **Beri Izin**. Tekan tombol tersebut untuk meminta izin kembali. Jika permintaan tidak muncul, aktifkan izin secara manual melalui **Pengaturan Android > Aplikasi > NeoCall > Izin**.

## Pemecahan masalah

### Pesan “Lengkapi Setting untuk melanjutkan”

Salah satu data App ID, Token Call, Channel Name, atau User ID belum terisi. Buka **Pengaturan Panggilan** dan lengkapi seluruh kolom. User ID harus berupa angka selain `0`.

### Panggilan terus menunggu peserta

- Pastikan peserta lain sudah masuk ke nama channel yang sama.
- Pastikan App ID dan token benar.
- Pastikan token belum kedaluwarsa.
- Periksa koneksi internet kedua perangkat.

### Kamera atau mikrofon tidak berfungsi

- Pastikan izin kamera dan mikrofon sudah diberikan.
- Pastikan kamera atau mikrofon tidak sedang digunakan aplikasi lain.
- Keluar dari panggilan, lalu masuk kembali.
- Jika masih bermasalah, tutup dan buka kembali aplikasi.

### Tidak dapat masuk ke channel

- Periksa kembali App ID, token, dan nama channel agar tidak memiliki spasi tambahan.
- Gunakan token yang sesuai dengan proyek dan channel Agora.
- Minta token baru kepada administrator jika token sudah kedaluwarsa.

## Kebijakan versi dokumentasi

Dokumentasi menggunakan format versi `MAJOR.MINOR.PATCH`:

- **MAJOR** dinaikkan jika alur utama penggunaan berubah atau terdapat perubahan yang tidak kompatibel dengan panduan lama.
- **MINOR** dinaikkan jika ada fitur atau bagian dokumentasi baru.
- **PATCH** dinaikkan untuk koreksi, perbaikan penjelasan, atau perubahan kecil.

Setiap perubahan isi pada file ini wajib menaikkan **Versi dokumentasi** dan menambahkan catatan pada bagian **Riwayat dokumentasi**. Versi aplikasi dan versi dokumentasi dikelola secara terpisah. Jika versi aplikasi berubah, perbarui nilai **Versi aplikasi** dan sesuaikan dokumentasinya.

## Riwayat dokumentasi

| Versi dokumentasi | Versi aplikasi | Tanggal | Perubahan |
| --- | --- | --- | --- |
| 1.1.3 | 1.0.0 | 2 September 2026 | Mengubah aksi Kosongkan Form agar tidak langsung menghapus data setting tersimpan. |
| 1.1.2 | 1.0.0 | 2 September 2026 | Menyesuaikan navigasi halaman Pengaturan Panggilan dengan desain baru. |
| 1.1.1 | 1.0.0 | 2 September 2026 | Menyesuaikan nama kartu panggilan dan tombol pengaturan pada tampilan utama baru. |
| 1.1.0 | 1.0.0 | 2 September 2026 | Menambahkan tombol Simpan, ringkasan setting, penghapusan data, dan tampilan multiline. |
| 1.0.0 | 1.0.0 | 2 September 2026 | Dokumentasi awal penggunaan NeoCall. |
