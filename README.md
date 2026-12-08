# SI Pengembangan Diri DTEDI (Mobile)

Aplikasi Android berbasis **Kotlin** dan **Jetpack Compose** untuk dosen Departemen Teknik Elektro dan Informatika (DTEDI), Sekolah Vokasi, Universitas Gadjah Mada dalam mengajukan, memantau, dan mengelola dana bantuan pengembangan diri.

Aplikasi ini terhubung ke backend REST API Laravel (`PAD-Sistem-Pengembangan-Diri-DTEDI`) menggunakan autentikasi **Laravel Sanctum (Bearer Token)**.

---

## Fitur Utama

- **Autentikasi & Pemulihan Akun**
  - Login dan Registrasi akun Dosen.
  - Lupa Kata Sandi dengan verifikasi kode OTP 6 digit melalui email dan Reset Kata Sandi.
  - Auto-login menggunakan token tersimpan.
- **Dashboard & Ringkasan Dana**
  - Menampilkan total dana tahunan, dana terpakai, sisa dana, progres penggunaan, jumlah pengajuan aktif, dan ringkasan riwayat pengajuan terbaru.
- **Pengajuan Dana & Draf Lokal (Offline-Ready)**
  - Buat pengajuan baru dengan pemilihan kategori, nominal, deskripsi, dan unggah dokumen PDF (Surat Pernyataan & Dokumen Bukti) melalui *multipart upload*.
  - Simpan draf pengajuan ke penyimpanan internal (**SQLite**) agar tetap tersimpan meski aplikasi ditutup atau sedang offline, lalu lanjutkan, ubah, hapus, atau kirim ke server.
- **Riwayat, Detail, & Revisi Pengajuan**
  - Filter dan pencarian riwayat pengajuan berdasarkan kategori dan status.
  - Tampilan detail lengkap berisi nominal diajukan & disetujui, catatan revisi/penolakan, daftar lampiran, dan riwayat tahapan verifikasi.
  - Perbaikan dan pengiriman ulang untuk pengajuan berstatus **Revisi**.
- **Panduan & FAQ**
  - Informasi ketentuan umum, persyaratan dokumen per jenis pengembangan diri, mekanisme evaluasi, prosedur pengajuan, dan daftar FAQ dari API.
- **Notifikasi**
  - Notifikasi status pengajuan beserta badge jumlah belum dibaca, fitur tandai dibaca, dan navigasi langsung ke detail pengajuan.

---

## Arsitektur & Pemenuhan Kriteria

### 1. Daftar Activity (5 `ComponentActivity`)
Seluruh `Activity` terdaftar pada `app/src/main/AndroidManifest.xml`:
1. `MainActivity` — Launcher, pengecekan *auto-login*, serta alur Landing, Login, Register, OTP, dan Reset Password.
2. `HomeActivity` — Halaman utama dengan 4 tab (*Beranda*, *Pengajuan/Draf Lokal*, *Riwayat*, *Panduan & FAQ*).
3. `FormPengajuanActivity` — Form buat pengajuan baru, lanjutkan draf lokal, dan edit revisi pengajuan.
4. `DetailPengajuanActivity` — Tampilan detail pengajuan, lampiran, catatan revisi/penolakan, dan log tahapan.
5. `NotifikasiActivity` — Daftar notifikasi beserta aksi tandai sudah dibaca.

### 2. Akses Data Eksternal (REST API)
- Menggunakan **Retrofit 2**, **OkHttp 4** (+ Logging Interceptor), **Gson**, dan **Kotlin Coroutines**.
- Endpoint yang terhubung (`ApiService.kt`):
  - Auth: `POST /login`, `POST /register`, `POST /logout`, `GET /me`, `POST /forgot-password`, `POST /verify-otp`, `POST /reset-password`
  - Dashboard & Master: `GET /dashboard`, `GET /categories`, `GET /faqs`
  - Pengajuan: `GET /submissions`, `GET /submissions/{id}`, `POST /submissions` (multipart), `POST /submissions/{id}` (`_method=PUT`, multipart)
  - Notifikasi: `GET /notifications`, `POST /notifications/{id}/read`, `POST /notifications/read-all`

### 3. Penyimpanan Data Internal
- **SharedPreferences (`SessionManager.kt`)** — Menyimpan Bearer Token Sanctum dan profil dosen untuk fitur *auto-login*.
- **SQLite (`DraftDbHelper.kt`)** — Database lokal `dtedi_local.db` (tabel `draft_pengajuan`) untuk operasi CRUD draf pengajuan secara offline.

---

## Tech Stack

- **Bahasa:** Kotlin
- **UI:** Jetpack Compose (Material 3), Navigation Compose
- **Networking:** Retrofit `2.11.0`, OkHttp `4.12.0`, Gson Converter
- **Async:** Kotlin Coroutines & Lifecycle Runtime
- **Local Storage:** `SharedPreferences` & `SQLiteOpenHelper`
- **Konfigurasi SDK:** `minSdk 24`, `targetSdk 37`, Java 11

---

## Cara Menjalankan Proyek

1. **Jalankan Backend Laravel**
   Pastikan server backend Laravel berjalan dan dapat diakses dari jaringan lokal:
   ```bash
   php artisan serve --host=0.0.0.0 --port=8000
   ```

2. **Sesuaikan `BASE_URL` API**
   Buka `app/src/main/java/com/example/sipengembangandiridtedi/data/remote/ApiClient.kt`:
   - Untuk **Android Emulator**:
     ```kotlin
     const val BASE_URL = "http://10.0.2.2:8000/api/"
     ```
   - Untuk **Perangkat Android Fisik** (pastikan berada di Wi-Fi yang sama dengan laptop):
     - Buka Command Prompt (CMD) dan ketik kode ini:
     ```CMD
     ipconfig
     ```
     - Cari dan copy alamat IPv4 Address, dan ganti kode `BASE_URL` nya menjadi:
     ```kotlin
     const val BASE_URL = "http://<IPv4-Laptop>:8000/api/"
     ```

3. **Build & Run**
   - Buka folder proyek di **Android Studio**.
   - Tunggu proses **Gradle Sync** selesai.
   - Pilih Emulator atau perangkat fisik, lalu klik **Run**.

---

## Struktur Direktori Utama

```text
app/src/main/java/com/example/sipengembangandiridtedi/
├── MainActivity.kt
├── HomeActivity.kt
├── FormPengajuanActivity.kt
├── DetailPengajuanActivity.kt
├── NotifikasiActivity.kt
├── data/
│   ├── Models.kt
│   ├── local/
│   │   ├── SessionManager.kt
│   │   └── DraftDbHelper.kt
│   └── remote/
│       ├── ApiClient.kt
│       ├── ApiDtos.kt
│       └── ApiService.kt
├── navigation/
│   └── AppNavHost.kt
├── ui/
│   ├── beranda/
│   ├── pengajuan/
│   ├── riwayat/
│   ├── panduan/
│   ├── detail/
│   ├── form/
│   ├── notifikasi/
│   ├── screens/
│   ├── components/
│   └── theme/
└── util/
    ├── Format.kt
    └── Validators.kt
```

## Download APK
Unduh installer APK versi terbaru di halaman [Releases](https://github.com/marvelousAlarri/SI-PengembanganDiri-Mobile/releases/latest).
