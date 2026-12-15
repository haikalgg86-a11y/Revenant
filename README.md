# Revenant

Revenant adalah pemutar musik Android gratis dan open source untuk memainkan koleksi audio lokal, mengelola playlist, membaca lirik lokal, dan memilih output DAC USB bila perangkat mendukungnya.

## Fitur

- Memutar lagu MP3, AAC (m4a), FLAC, dan WAV dari penyimpanan internal dan kartu SD.
- Pemutaran latar belakang dengan kontrol di notifikasi.
- Bypass DAC USB melalui pilihan rute output Android; dukungan bergantung pada perangkat, Android, dan DAC, dan tidak menjamin output bit-perfect.
- Playlist lokal: buat playlist, tambah lagu, hapus lagu dari playlist, dan hapus playlist.
- Tampilan lirik dari file `.lrc` dan `.txt` di sebelah lagu.
- Pencarian lagu di pustaka dan saat memilih lagu untuk playlist.
- Izin audio dan notifikasi yang dibutuhkan untuk membaca lagu dan pemutaran latar belakang.

## Batasan dan data

Lagu dibaca dari MediaStore. Playlist tersimpan di database lokal aplikasi. Daftar playlist dapat dilihat oleh siapa pun yang memakai perangkat, dan playlist hilang jika aplikasi dihapus. File lagu tidak diubah atau disalin.

Bypass DAC menggunakan rute output USB yang tersedia dari Android. Hasilnya mengikuti implementasi audio tiap perangkat dan DAC. Aplikasi belum diverifikasi pada perangkat Android fisik atau DAC tertentu, termasuk keluarga CX; jangan anggap rute USB sebagai jaminan bypass mixer atau bit-perfect.

Lirik sampingan dibuka dari jalur file yang disediakan MediaStore. Android versi baru dapat membatasi akses ke `.lrc` dan `.txt` di luar izin audio; dalam kondisi itu lirik tampil tidak tersedia.

Semua data dan pemutaran berada di perangkat. Aplikasi tidak menggunakan server, streaming, analitik, pelacakan, atau izin internet.

## Menjalankan dan membangun

Pasang JDK 17 dan Android SDK Command-line Tools, lalu siapkan SDK Platform 36. Dari PowerShell pada Windows:

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-17"
$env:ANDROID_HOME = "C:\path\to\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

Gradle Wrapper mengambil versi Gradle yang ditetapkan proyek. APK debug dibuat di `app/build/outputs/apk/debug/app-debug.apk`. Pasang ke perangkat dengan `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

Untuk APK rilis bertanda tangan, simpan keystore di luar checkout dan kredensial lokal pada `keystore.properties` di root proyek. File itu dan keystore tidak boleh masuk ke Git. Setelah menyiapkan empat properti `storeFile`, `storePassword`, `keyAlias`, dan `keyPassword`, jalankan `./gradlew.bat lintRelease assembleRelease`. APK dibuat di `app/build/outputs/apk/release/app-release.apk`. Simpan cadangan keystore dan password dengan aman; kehilangan keduanya membuat pembaruan aplikasi dengan identitas rilis yang sama tidak dapat ditandatangani.

## Screenshot

Screenshot perangkat fisik belum tersedia karena belum ada perangkat uji yang terhubung. README ini tidak memakai mockup sebagai pengganti screenshot aplikasi.

## Kontribusi

Buat perubahan kecil yang sesuai cakupan aplikasi, jalankan `gradlew.bat lintDebug` dan `gradlew.bat assembleDebug`, lalu kirim pull request dengan ringkasan perubahan dan hasil pemeriksaan. Jangan menambahkan izin atau layanan jaringan tanpa kebutuhan fitur yang disetujui.

## Lisensi

Revenant menggunakan lisensi MIT. Lihat [LICENSE](LICENSE).
