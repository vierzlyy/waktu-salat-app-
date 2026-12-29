# Waktu Salat — Android native

Kotlin, Jetpack Compose Material 3, MVVM sederhana, dan Retrofit. Aplikasi berjalan mulai dari Android 7.0 (API 24) dan tidak membutuhkan akun, backend sendiri, atau API key.

## Tahap 1 — Struktur

```text
android-salat/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   └── java/id/waktusalat/
        │       ├── MainActivity.kt            # Izin dan masuk ke Compose
        │       ├── data/
        │       │   ├── PrayerApi.kt          # Retrofit dan DTO Aladhan
        │       │   └── PrayerRepository.kt   # Parsing, cache, preferensi
        │       ├── reminder/
        │       │   └── PrayerReceiver.kt     # AlarmManager dan notifikasi
        │       └── ui/
        │           ├── PrayerViewModel.kt    # State jadwal, lokasi, countdown
        │           ├── SalatApp.kt           # Tema, Home, Kalender, Pengaturan
        │           ├── QiblaPage.kt          # Kompas magnetik dan arah kiblat
        │           └── ReadingPage.kt        # Niat dan doa luring
        └── test/java/id/waktusalat/ui/PrayerLogicTest.kt
```

Aliran data: `Compose → PrayerViewModel → PrayerRepository → cache lokal / Aladhan`. UI membaca `StateFlow` sesuai siklus hidup Activity. Untuk contoh ini, `SharedPreferences` menyimpan pilihan lokasi, tema, pengingat, dan respons terverifikasi per lokasi/bulan, tanpa pola database tambahan.

## Tahap 2 — Modul `:app`

Dependensi lengkap ada di [`app/build.gradle.kts`](app/build.gradle.kts): Compose BOM dan Material 3 untuk UI; Lifecycle Compose dan ViewModel untuk state; Retrofit dan Gson untuk JSON; Play Services Location untuk GPS; coroutines untuk jaringan/lokasi; serta desugaring agar `java.time` tersedia di API 24–25. Alarm dan sensor memakai API bawaan Android.

**Menjalankan:** buka folder `android-salat` sebagai proyek di Android Studio (bukan root web). Siapkan JDK 17, Android SDK 35, dan Gradle 8.10.2. Proyek ini belum menyertakan binary Gradle Wrapper; gunakan distribusi Gradle lokal saat impor, atau jalankan `gradle wrapper --gradle-version 8.10.2` dari folder proyek. Lakukan Gradle Sync, pilih konfigurasi `app`, lalu Run pada emulator API 24+ atau perangkat fisik. Gunakan perangkat fisik untuk menguji magnetometer; deteksi lokasi Fused Location memerlukan Google Play services. Pemilihan kota tidak bergantung pada Play services.

## Tahap 3 — Home

Home menampilkan lokasi yang bisa diganti, kedua kalender, kartu hijau tua dengan hitung mundur `JJ:MM:DD`, dan tujuh baris jadwal. Warna latar dan label menandai periode yang sedang aktif. Subuh berikutnya diambil dari jadwal besok, bukan dari jam Subuh hari ini. Imsak dan Syuruq tetap terlihat, tetapi tidak dihitung sebagai salat wajib atau ditawari pengingat azan.

Navigasi bawah membuka Kalender, Kiblat, dan Doa. Tombol Pengaturan membuka sakelar tema dan sakelar pengingat untuk masing-masing salat wajib. Saat data belum tersedia, UI menampilkan status dan opsi coba lagi, bukan jadwal contoh.

## Tahap 4 — Aladhan

Basis URL: `https://api.aladhan.com/v1/`

```text
GET calendarByCity/{year}/{month}?city=Jakarta&country=Indonesia&method=20
GET calendar/{year}/{month}?latitude=-6.175&longitude=106.827&method=20
```

`PrayerApi.kt` mendefinisikan kedua endpoint. `PrayerRepository.kt` mengambil seluruh bulan untuk dipakai bersama oleh Home dan Kalender. `method=20` memilih metode Kemenag RI di Aladhan; hasil dan tanggal Hijriah tetap dapat berbeda dari jadwal resmi lokal. Repository memvalidasi rentang tanggal, membaca zona waktu dari `meta.timezone`, dan mengubah jam lokal menjadi `Instant` untuk countdown dan alarm. Jika permintaan gagal, hanya cache untuk lokasi dan bulan yang sesuai yang ditampilkan. Koordinat dikirim ke Aladhan saat pengguna memilih deteksi lokasi; aplikasi tidak meminta akses lokasi latar belakang.

## Tahap 5 — Pengujian fitur perangkat

Jalankan `./gradlew :app:testDebugUnitTest :app:assembleDebug` setelah wrapper tersedia.

1. **Lokasi:** pilih kota WIB lalu kota WIT. Uji deteksi lokasi dengan izin tepat/perkiraan dan ketika izin ditolak.
2. **Offline:** buka Home dan Kalender dengan internet, lalu jalankan ulang dalam mode pesawat. Jadwal bulan yang pernah dimuat tetap tersedia; bulan yang belum pernah dimuat memerlukan internet.
3. **Pengingat:** pada Android 13+ beri izin notifikasi, dan pada Android 12+ aktifkan akses alarm tepat waktu jika diinginkan. Tanpa akses alarm tepat waktu, `AlarmManager` memakai fallback yang bisa terlambat. Notifikasi memakai bunyi perangkat, bukan rekaman azan. Alarm diatur ulang setelah reboot dari cache; setelah data cache habis, buka aplikasi dengan internet untuk memuat jadwal baru.
4. **Kiblat:** bandingkan arah pada perangkat fisik, putar layar, dan uji fallback pada perangkat tanpa sensor. Sudut dari utara sejati tetap terlihat bila koordinat tersedia, sekalipun panah tidak berfungsi.
5. **Tema & bacaan:** ubah tema, tutup dan buka kembali aplikasi. Cek bahwa teks Arab terbaca dari kanan ke kiri dan halaman Doa tersedia tanpa jaringan.
